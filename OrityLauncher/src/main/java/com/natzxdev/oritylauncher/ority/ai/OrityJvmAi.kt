/*
 * Ority Launcher
 * Copyright (C) 2026 Natzxdev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.natzxdev.oritylauncher.ority.ai

import android.content.Context
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.Build
import com.natzxdev.oritylauncher.BuildKeys
import com.natzxdev.oritylauncher.game.addons.modloader.ModLoader
import com.natzxdev.oritylauncher.game.multirt.RuntimesManager
import com.natzxdev.oritylauncher.game.path.getVersionsHome
import com.natzxdev.oritylauncher.game.renderer.Renderers
import com.natzxdev.oritylauncher.game.version.installed.Version
import com.natzxdev.oritylauncher.game.versioninfo.models.GameManifest
import com.natzxdev.oritylauncher.path.createOkHttpClientBuilder
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.utils.GSON
import com.natzxdev.oritylauncher.utils.device.Architecture
import com.natzxdev.oritylauncher.utils.platform.getMaxMemoryForSettings
import com.natzxdev.oritylauncher.utils.platform.getTotalMemory
import com.natzxdev.oritylauncher.utils.string.isBiggerTo
import com.natzxdev.oritylauncher.utils.string.splitPreservingQuotes
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

/** Where the "AI Auto Custom JVM" worker lives. The address is filled in at build time (JVM_AI_URL). */
object OrityJvmAiConfig {
    val URL: String get() = BuildKeys.JVM_AI_URL
    const val COOLDOWN_MS = 90L * 60L * 60L * 1000L
}

/** What the user wants from the arguments; [heapPercent] is applied to the largest safe heap. */
enum class JvmAiMode(val id: String, val heapPercent: Int) {
    SAVER("saver", 60),
    BALANCED("balanced", 75),
    PERFORMANCE("performance", 90)
}

sealed interface JvmAiOutcome {
    data class Success(val plan: OrityJvmWhitelist.Plan) : JvmAiOutcome
    data class Cooldown(val remainingMs: Long) : JvmAiOutcome
    data object Busy : JvmAiOutcome
    data object TooManyTries : JvmAiOutcome
    data object InvalidAnswer : JvmAiOutcome
    data object NotAvailable : JvmAiOutcome
    data class Failed(val reason: String) : JvmAiOutcome
}

/**
 * "AI Auto Custom JVM": sends only hardware / runtime specs (no identity, paths or accounts) and keeps
 * only the options [OrityJvmWhitelist] accepts. The server decides the 90 hour quota.
 */
object OrityJvmAi {
    //the shared client gives up after 30 seconds, an AI answer can take longer
    private val client by lazy {
        HttpClient(OkHttp) {
            expectSuccess = false
            engine {
                preconfigured = createOkHttpClientBuilder { builder ->
                    builder.callTimeout(75, TimeUnit.SECONDS).readTimeout(75, TimeUnit.SECONDS)
                }.build()
            }
        }
    }
    private val gcCache = java.util.concurrent.ConcurrentHashMap<String, Set<String>>()

    /** Time left until the next generation according to this device (the server has the last word). */
    fun localRemainingMs(): Long =
        (AllSettings.aiJvmNextAt.getValue() - System.currentTimeMillis()).coerceIn(0L, OrityJvmAiConfig.COOLDOWN_MS)

    /** The preview was applied or dismissed: the next press is a new request. */
    fun finishRequest() {
        AllSettings.aiJvmRequestId.save("")
    }

    /** Short code of this install, only used to mark a test device on the server. */
    fun deviceCode(): String = installHash().take(12)

    suspend fun generate(context: Context, version: Version, mode: JvmAiMode): JvmAiOutcome = withContext(Dispatchers.IO) {
        if (OrityJvmAiConfig.URL.isBlank()) return@withContext JvmAiOutcome.NotAvailable
        try {
            request(context, version, mode)
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            JvmAiOutcome.Failed("timeout")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            JvmAiOutcome.Failed(e.javaClass.simpleName)
        }
    }

    private suspend fun request(context: Context, version: Version, mode: JvmAiMode): JvmAiOutcome {
        val runtimeName = resolveRuntime(version)
        val javaVersion = RuntimesManager.loadRuntime(runtimeName).javaVersion.takeIf { it > 0 } ?: 8
        val totalMb = (getTotalMemory(context) / (1024L * 1024L)).toInt()
        val cores = Runtime.getRuntime().availableProcessors()
        //leave Android at least 1.5 GB (or 40% of the RAM) to live in
        val spare = totalMb - maxOf(1536, totalMb * 2 / 5)
        var maxHeap = minOf(getMaxMemoryForSettings(context), maxOf(512, spare))
        if (Architecture.is32BitsDevice) maxHeap = minOf(maxHeap, 1024)
        maxHeap = maxOf(minOf(512, maxHeap), maxHeap * mode.heapPercent / 100)
        val limits = OrityJvmWhitelist.Limits(
            javaVersion = javaVersion,
            cores = cores,
            minHeapMb = minOf(512, maxHeap),
            maxHeapMb = maxHeap,
            gcs = supportedGcs(runtimeName, javaVersion)
        )
        val info = version.getVersionInfo()
        val rendererId = version.getRenderer()
        val renderer = Renderers.getRenderers().find { it.getUniqueIdentifier() == rendererId }?.getRendererName()
        val chipset = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}"
        } else Build.HARDWARE

        val requestId = AllSettings.aiJvmRequestId.getValue()
            .ifBlank { UUID.randomUUID().toString().also { AllSettings.aiJvmRequestId.save(it) } }
        val body = buildJsonObject {
            put("install", installHash())
            put("requestId", requestId)
            put("mode", mode.id)
            put("ramMb", totalMb)
            put("maxHeapMb", maxHeap)
            put("cores", cores)
            put("chipset", chipset.take(64))
            put("gpu", gpuName().take(96))
            put("android", Build.VERSION.SDK_INT)
            put("renderer", (renderer ?: "auto").take(64))
            put("java", javaVersion)
            put("minecraft", (info?.minecraftVersion ?: "").take(32))
            put("loader", (info?.loaderInfo?.loader?.displayName ?: "vanilla").take(32))
            put("gcs", buildJsonArray { limits.gcs.forEach { add(it) } })
            put("lang", Locale.getDefault().language.take(8))
        }.toString()

        return withTimeout(75_000) {
            val resp = client.post(OrityJvmAiConfig.URL) {
                contentType(ContentType.Application.Json)
                header("x-ority-token", OrityAiConfig.APP_TOKEN)
                setBody(body)
            }
            val text = resp.bodyAsText()
            val obj = runCatching { Json.parseToJsonElement(text).jsonObject }.getOrNull()
            val error = (obj?.get("error") as? JsonPrimitive)?.contentOrNull
            val retryMs = ((obj?.get("retryAfterSec") as? JsonPrimitive)?.longOrNull ?: 0L) * 1000L
            if (!resp.status.isSuccess()) {
                when (error) {
                    "cooldown" -> {
                        saveNextAt(retryMs)
                        finishRequest()
                        JvmAiOutcome.Cooldown(retryMs.coerceAtLeast(1L))
                    }
                    "busy" -> JvmAiOutcome.Busy
                    "too_many" -> JvmAiOutcome.TooManyTries
                    "invalid" -> {
                        finishRequest()
                        JvmAiOutcome.InvalidAnswer
                    }
                    else -> JvmAiOutcome.Failed(describeProxyError(resp.status.value, obj))
                }
            } else {
                val args = (obj?.get("args") as? JsonArray).orEmpty().mapNotNull { element ->
                    val item = element as? JsonObject ?: return@mapNotNull null
                    val flag = (item["flag"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
                    val reason = (item["reason"] as? JsonPrimitive)?.contentOrNull.orEmpty().take(160)
                    OrityJvmWhitelist.Arg(flag, reason)
                }
                val plan = OrityJvmWhitelist.sanitize(args, limits)
                if (plan.isValid) {
                    saveNextAt(retryMs.takeIf { it > 0 } ?: OrityJvmAiConfig.COOLDOWN_MS)
                    JvmAiOutcome.Success(plan)
                } else {
                    finishRequest()
                    JvmAiOutcome.InvalidAnswer
                }
            }
        }
    }

    private fun describeProxyError(status: Int, body: JsonObject?): String {
        val detail = (body?.get("detail") as? JsonPrimitive)?.contentOrNull
            ?: (body?.get("error") as? JsonPrimitive)?.contentOrNull
        return "HTTP $status" + (detail?.let { " " + it.take(120) } ?: "")
    }

    private fun saveNextAt(remainingMs: Long) {
        AllSettings.aiJvmNextAt.save(System.currentTimeMillis() + remainingMs.coerceIn(0L, OrityJvmAiConfig.COOLDOWN_MS))
    }

    /** Hash of a random id created once on this device; holds nothing personal. */
    private fun installHash(): String {
        var id = AllSettings.aiJvmInstallId.getValue()
        if (id.isBlank()) {
            id = UUID.randomUUID().toString()
            AllSettings.aiJvmInstallId.save(id)
        }
        return MessageDigest.getInstance("SHA-256").digest(id.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    /** The same choice GameLauncher makes when the game starts. */
    private fun resolveRuntime(version: Version): String {
        version.getJavaRuntime().takeIf { it.isNotEmpty() }?.let { return it }
        val global = AllSettings.javaRuntime.getValue()
        if (!AllSettings.autoPickJavaRuntime.getValue()) return global
        val loader = version.getVersionInfo()?.loaderInfo
        val target = when (loader?.loader) {
            ModLoader.BABRIC -> 17
            ModLoader.CLEANROOM -> if (loader.version.isBiggerTo("0.4.4-alpha")) 25 else 21
            else -> manifestJava(version) ?: 8
        }
        val picked = RuntimesManager.loadRuntime(global)
        return if (picked.javaVersion == 0 || picked.javaVersion < target) {
            RuntimesManager.getNearestJreName(target) ?: global
        } else global
    }

    private fun manifestJava(version: Version): Int? = runCatching {
        fun read(file: File) = GSON.fromJson(file.readText(), GameManifest::class.java)
        val own = read(File(version.getVersionPath(), "${version.getVersionName()}.json"))
        own.javaVersion?.majorVersion?.takeIf { it > 0 }
            ?: own.inheritsFrom?.let { parent ->
                read(File(getVersionsHome(), "$parent/$parent.json")).javaVersion?.majorVersion?.takeIf { it > 0 }
            }
    }.getOrNull()

    /**
     * G1 is in every build. ZGC and Shenandoah only count when this runtime's libjvm carries options
     * that exist solely in builds that include them.
     */
    private fun supportedGcs(runtimeName: String, javaVersion: Int): Set<String> = gcCache.getOrPut(runtimeName) {
        val found = linkedSetOf(OrityJvmWhitelist.G1)
        if (javaVersion >= 17 && !Architecture.is32BitsDevice) {
            runCatching {
                val jvm = RuntimesManager.getRuntimeHome(runtimeName).walkTopDown().first { it.name == "libjvm.so" }
                if (contains(jvm, "ZCollectionInterval")) found += OrityJvmWhitelist.ZGC
                if (contains(jvm, "ShenandoahGCHeuristics")) found += OrityJvmWhitelist.SHENANDOAH
            }
        }
        found
    }

    private fun contains(file: File, marker: String): Boolean {
        val needle = marker.toByteArray()
        val buffer = ByteArray(64 * 1024)
        var matched = 0
        file.inputStream().use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read < 0) return false
                for (i in 0 until read) {
                    //the marker's first letter does not repeat inside it, so restarting is enough
                    matched = when (buffer[i]) {
                        needle[matched] -> matched + 1
                        needle[0] -> 1
                        else -> 0
                    }
                    if (matched == needle.size) return true
                }
            }
        }
    }

    /**
     * Drops locked AI options the runtime of this launch cannot take (the Java runtime may have been
     * changed after they were generated). Heap options are handled by the launcher itself.
     */
    fun forRuntime(args: String, runtimeName: String, javaVersion: Int): String = try {
        val cores = Runtime.getRuntime().availableProcessors()
        val gcs = if ("UseZGC" in args || "UseShenandoahGC" in args) {
            supportedGcs(runtimeName, javaVersion)
        } else setOf(OrityJvmWhitelist.G1)
        val limits = OrityJvmWhitelist.Limits(javaVersion, cores, 512, 512, gcs)
        OrityJvmWhitelist.sanitize(args.splitPreservingQuotes().map { OrityJvmWhitelist.Arg(it, "") }, limits).argsLine()
    } catch (_: Exception) {
        args
    }

    private fun gpuName(): String = try {
        val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        check(EGL14.eglInitialize(display, version, 0, version, 1))
        val configs = arrayOfNulls<EGLConfig>(1)
        val count = IntArray(1)
        val attributes = intArrayOf(
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
            EGL14.EGL_NONE
        )
        check(EGL14.eglChooseConfig(display, attributes, 0, configs, 0, 1, count, 0) && count[0] > 0)
        val context = EGL14.eglCreateContext(
            display, configs[0], EGL14.EGL_NO_CONTEXT,
            intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0
        )
        val surface = EGL14.eglCreatePbufferSurface(
            display, configs[0], intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE), 0
        )
        try {
            check(EGL14.eglMakeCurrent(display, surface, surface, context))
            GLES20.glGetString(GLES20.GL_RENDERER) ?: "unknown"
        } finally {
            //the display is shared with the UI renderer, so only release what was made here
            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            EGL14.eglDestroySurface(display, surface)
            EGL14.eglDestroyContext(display, context)
        }
    } catch (_: Throwable) {
        "unknown"
    }
}
