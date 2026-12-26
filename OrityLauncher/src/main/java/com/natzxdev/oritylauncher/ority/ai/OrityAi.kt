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

import com.natzxdev.oritylauncher.BuildKeys
import com.natzxdev.oritylauncher.game.crash_analysis.CrashContext
import com.natzxdev.oritylauncher.path.GLOBAL_CLIENT
import com.natzxdev.oritylauncher.setting.AllSettings
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.File
import java.security.MessageDigest
import java.util.UUID

/** Where the Ority AI proxy lives. The real API keys are secrets of this worker, not part of the app. */
object OrityAiConfig {
    //filled in at build time (see buildKeys in build.gradle.kts), empty in builds without the secrets
    val PROXY_URL: String get() = BuildKeys.CRASH_AI_URL
    //Light gate against casual abuse of the proxy; it is not a secret.
    val APP_TOKEN: String get() = BuildKeys.AI_APP_TOKEN

    /** Own-key mode, in this order. */
    val DIRECT_PROVIDERS = listOf(
        Direct("gemini", "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions", "gemini-3.5-flash-lite", { AllSettings.aiGeminiKey.getValue() }),
        Direct("groq", "https://api.groq.com/openai/v1/chat/completions", "openai/gpt-oss-120b", { AllSettings.aiGroqKey.getValue() }),
        Direct("coarena", "https://coarena.ai/api/v1/chat/completions", "", { AllSettings.aiCoarenaKey.getValue() }, discoverUrl = "https://coarena.ai/api/v1/models"),
        Direct("freemodel", "https://freemodel.in/v1/chat/completions", "glm-5-3-flash", { AllSettings.aiFreemodelKey.getValue() })
    )

    /** [discoverUrl]: when set, the models are picked from that list (cheap and accurate first) instead of [model]. */
    class Direct(
        val name: String,
        val url: String,
        val model: String,
        val key: () -> String,
        val backup: String? = null,
        val discoverUrl: String? = null
    )
}

enum class AiActionType { INSTALL_MOD, REMOVE_MOD, OPEN_RENDERER, OPEN_GAME_SETTINGS, OPEN_JAVA, DISABLE_EXPERIMENTAL, RESTART }

data class AiAction(
    val type: AiActionType,
    val modId: String? = null,
    val name: String? = null,
    val minVersion: String? = null
)

data class AiCrashResult(
    val title: String,
    val cause: String,
    val fix: String,
    val confidence: Int,
    val actions: List<AiAction>,
    val provider: String,
    val gameVersion: String? = null,
    val loader: String? = null
)

/**
 * AI crash analysis. Only a short, trimmed digest of the crash is sent (about 1k tokens):
 * environment, the root-cause stack, suspicious lines and a compact mod list.
 */
object OrityAiAnalyzer {
    private const val MAX_USER_CHARS = 4500
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val SYSTEM = """
You analyze Minecraft Java crashes on Android (Ority Launcher). Reply with ONE JSON object only:
{"title":str,"cause":str,"fix":str,"confidence":0-100,"actions":[{"type":"install_mod","modId":str,"name":str,"minVersion":str},{"type":"remove_mod","modId":str},{"type":"open_renderer"},{"type":"open_game_settings"},{"type":"open_java"},{"type":"disable_experimental"},{"type":"restart"}]}
Rules: be specific and accurate, use exact mod ids from the data, never invent mods the log does not imply. Max 3 actions, only the ones that really fix it: missing/wrong dependency -> install_mod (modId = Modrinth slug or mod id, minVersion if the log states one); a mod that crashes or conflicts -> remove_mod; graphics/GL/EGL/shader/driver errors -> open_renderer; out of memory -> open_game_settings; wrong Java -> open_java. If unsure, lower confidence and give no mod actions. cause max 2 sentences, fix max 2 sentences. Write title, cause and fix in this language: %LANG%.
""".trim()

    /** Minecraft version and mod loader as read from the log (used to pick the right mod build). */
    fun detectEnv(ctx: CrashContext): Pair<String?, String?> {
        val mc = Regex("""(?:Minecraft Version:|Loading Minecraft|--version\s)\s*(\d+\.\d+(?:\.\d+)?)""")
            .find(ctx.logContent)?.groupValues?.get(1)
        val log = ctx.logContent
        val loader = when {
            log.contains("Fabric Loader", true) || log.contains("fabricloader", true) -> "fabric"
            log.contains("quilt", true) -> "quilt"
            log.contains("neoforge", true) -> "neoforge"
            log.contains("forge", true) -> "forge"
            else -> null
        }
        return mc to loader
    }

    /** Compact digest of the crash. Deliberately small to save tokens. */
    fun buildDigest(ctx: CrashContext): String {
        val lines = ctx.logContent.lineSequence().toList()
        val sb = StringBuilder()

        val (mc, loader) = detectEnv(ctx)
        sb.append("ENV mc=").append(mc ?: "?").append(" loader=").append(loader ?: "vanilla/unknown")
            .append(" java=").append(ctx.javaVersion).append(" ram=").append(ctx.allocatedRamMb).append("MB")
            .append(" renderer=").append(ctx.renderer.ifBlank { "default" })
            .append(" exit=").append(ctx.exitCode).append(if (ctx.isSignal) "(signal)" else "").append('\n')

        //Root cause = the deepest "Caused by" plus a few frames; falls back to the first exception line.
        val causeIdx = lines.indexOfLast { it.trimStart().startsWith("Caused by:") }
        val excIdx = if (causeIdx >= 0) causeIdx else lines.indexOfFirst {
            Regex("""^\s*(java|net|org|com|jdk)\.[\w.$]+(Exception|Error)""").containsMatchIn(it) || it.contains("Exception in thread")
        }
        if (excIdx >= 0) {
            sb.append("ROOT\n")
            for (i in excIdx until minOf(lines.size, excIdx + 9)) sb.append(lines[i].trim().take(200)).append('\n')
        }

        //Suspicious lines (dependency / mixin / graphics problems), unique, capped
        val keys = Regex("""requires|missing|depends|incompatible|mixin|could not find|unsatisfied|not (?:found|supported)|failed to|OpenGL|EGL|GLFW|OutOfMemory|UnsupportedClassVersion|NoSuchMethod|NoClassDefFound|ClassNotFound""", RegexOption.IGNORE_CASE)
        val hits = LinkedHashSet<String>()
        for (l in lines) {
            if (hits.size >= 12) break
            if (keys.containsMatchIn(l) && !l.trimStart().startsWith("at ")) hits += l.trim().take(180)
        }
        if (hits.isNotEmpty()) sb.append("LINES\n").append(hits.joinToString("\n")).append('\n')

        sb.append("TAIL\n")
        lines.takeLast(15).forEach { sb.append(it.trim().take(140)).append('\n') }

        //Mods: whole list when small, otherwise only the ones named in the digest
        val mods = ctx.mods
        if (mods.isNotEmpty()) {
            val text = sb.toString().lowercase()
            val picked = if (mods.size <= 40) mods else mods.filter { text.contains(it.id.lowercase()) || text.contains(it.name.lowercase()) }
            sb.append("MODS(").append(mods.size).append(") ")
                .append(picked.joinToString(",") { it.id + "@" + it.version.take(14) }.take(1400))
        }
        return sb.toString().take(MAX_USER_CHARS)
    }

    /** Runs the analysis; results are cached per digest so asking twice costs nothing. */
    suspend fun analyze(ctx: CrashContext, cacheDir: File, languageTag: String): Result<AiCrashResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val digest = buildDigest(ctx)
                val system = SYSTEM.replace("%LANG%", languageTag)
                val cache = File(cacheDir, "ai_crash").also { it.mkdirs() }
                val file = File(cache, sha1(digest + languageTag) + ".json")
                val (mcVer, loaderName) = detectEnv(ctx)
                if (file.isFile) {
                    parse(file.readText(), "cache")?.let {
                        return@runCatching it.copy(gameVersion = mcVer, loader = loaderName)
                    }
                }
                val (provider, text) = request(system, digest)
                val result = (parse(text, provider) ?: error("bad answer"))
                    .copy(gameVersion = mcVer, loader = loaderName)
                file.writeText(text)
                //keep the cache small
                cache.listFiles()?.sortedByDescending { it.lastModified() }?.drop(20)?.forEach { it.delete() }
                result
            }
        }

    private suspend fun request(system: String, user: String): Pair<String, String> {
        val own = AllSettings.aiUseOwnKeys.getValue()
        val errors = mutableListOf<String>()
        if (!own) {
            try { return callProxy(system, user) } catch (e: Exception) { errors += "proxy:" + (e.message ?: e.javaClass.simpleName) }
        }
        for (p in OrityAiConfig.DIRECT_PROVIDERS) {
            val key = p.key().trim()
            if (key.isEmpty()) continue
            //main model first, then its backup, then the next provider
            val models = if (p.discoverUrl != null) OrityModelPicker.pick(p.discoverUrl, key) else listOfNotNull(p.model, p.backup)
            for (m in models.ifEmpty { listOf(p.model) }.filter { it.isNotBlank() }) {
                try { return p.name to callOpenAi(p.url, key, m, system, user) }
                catch (e: Exception) { errors += p.name + "/" + m + ":" + (e.message ?: "error") }
            }
        }
        if (own && errors.isEmpty()) {
            //own keys mode but no key typed: fall back to the proxy rather than failing
            try { return callProxy(system, user) } catch (e: Exception) { errors += "proxy:" + e.message }
        }
        error(errors.joinToString("; ").ifEmpty { "no provider" }.take(500))
    }

    private fun deviceId(): String {
        var id = AllSettings.aiDeviceId.getValue()
        if (id.isBlank()) { id = UUID.randomUUID().toString(); AllSettings.aiDeviceId.save(id) }
        return id
    }

    private suspend fun callProxy(system: String, user: String): Pair<String, String> = withTimeout(30_000) {
        check(OrityAiConfig.PROXY_URL.isNotBlank()) { "AI server is not configured in this build" }
        val body = buildJsonObject { put("system", system); put("user", user) }.toString()
        val resp = GLOBAL_CLIENT.post(OrityAiConfig.PROXY_URL) {
            //The shared client throws on non-2xx; read the status and body ourselves so the real reason is shown
            expectSuccess = false
            contentType(ContentType.Application.Json)
            header("x-ority-token", OrityAiConfig.APP_TOKEN)
            header("x-ority-device", deviceId())
            setBody(body)
        }
        val text = resp.bodyAsText()
        if (!resp.status.isSuccess()) error(describeProxyError(resp.status.value, text))
        val obj = json.parseToJsonElement(text).jsonObject
        (obj["provider"]?.jsonPrimitive?.contentOrNull ?: "proxy") to
            (obj["text"]?.jsonPrimitive?.contentOrNull ?: error("empty"))
    }

    /** Turns the worker's `{"error":..,"detail":["gemini:403 ..","groq:401 .."]}` into one short line. */
    private fun describeProxyError(status: Int, body: String): String {
        val detail = runCatching {
            val o = json.parseToJsonElement(body).jsonObject
            val d = o["detail"]?.jsonArray?.joinToString(" | ") { it.jsonPrimitive.content.take(120) }
            d ?: o["error"]?.jsonPrimitive?.contentOrNull
        }.getOrNull()
        return "HTTP $status " + (detail ?: body.take(200))
    }

    private suspend fun callOpenAi(url: String, key: String, model: String, system: String, user: String): String =
        withTimeout(30_000) {
            val body = buildJsonObject {
                put("model", model)
                put("temperature", 0.1)
                put("max_tokens", 4000)
                put("response_format", buildJsonObject { put("type", "json_object") })
                put("messages", buildJsonArray {
                    add(buildJsonObject { put("role", "system"); put("content", system) })
                    add(buildJsonObject { put("role", "user"); put("content", user) })
                })
            }.toString()
            val resp = GLOBAL_CLIENT.post(url) {
                expectSuccess = false
                contentType(ContentType.Application.Json)
                header("authorization", "Bearer $key")
                setBody(body)
            }
            val text = resp.bodyAsText()
            if (!resp.status.isSuccess()) error("HTTP " + resp.status.value + " " + text.take(160))
            json.parseToJsonElement(text).jsonObject["choices"]?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.contentOrNull
                ?: error("empty")
        }

    internal fun parse(raw: String, provider: String): AiCrashResult? = try {
        val clean = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val o = json.parseToJsonElement(clean).jsonObject
        fun str(k: String) = (o[k] as? JsonPrimitive)?.contentOrNull?.takeIf { it != "null" }.orEmpty().trim()
        val actions = (o["actions"] as? JsonArray).orEmpty().mapNotNull { el ->
            val a = el as? JsonObject ?: return@mapNotNull null
            fun s(k: String) = (a[k] as? JsonPrimitive)?.contentOrNull?.takeIf { it != "null" && it.isNotBlank() }?.trim()
            val type = when (s("type")?.lowercase()) {
                "install_mod" -> AiActionType.INSTALL_MOD
                "remove_mod" -> AiActionType.REMOVE_MOD
                "open_renderer" -> AiActionType.OPEN_RENDERER
                "open_game_settings" -> AiActionType.OPEN_GAME_SETTINGS
                "open_java" -> AiActionType.OPEN_JAVA
                "disable_experimental" -> AiActionType.DISABLE_EXPERIMENTAL
                "restart" -> AiActionType.RESTART
                else -> return@mapNotNull null
            }
            val modId = s("modId")?.take(64)
            if ((type == AiActionType.INSTALL_MOD || type == AiActionType.REMOVE_MOD) && modId == null) return@mapNotNull null
            AiAction(type, modId, s("name")?.take(64) ?: modId, s("minVersion")?.take(32))
        }.distinctBy { it.type to it.modId }.take(3)
        val cause = str("cause")
        if (cause.isEmpty()) null
        else AiCrashResult(
            title = str("title").ifEmpty { cause.take(60) },
            cause = cause,
            fix = str("fix"),
            confidence = ((o["confidence"] as? JsonPrimitive)?.intOrNull ?: 50).coerceIn(0, 100),
            actions = actions,
            provider = provider
        )
    } catch (_: Exception) { null }

    private fun sha1(s: String): String =
        MessageDigest.getInstance("SHA-1").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
}

/**
 * Picks cheap but accurate chat models from an OpenAI style `/models` list: small "mini / flash / lite" style
 * models of well known families first, never reasoning or "pro" models (they burn tokens). Returns the main
 * model and one backup, or nothing if the list cannot be read.
 */
internal object OrityModelPicker {
    private val cache = java.util.concurrent.ConcurrentHashMap<String, List<String>>()

    private val SKIP = Regex("embed|image|tts|whisper|audio|moderation|rerank|dall|video|speech|think|reason|\\br1\\b|\\bo[134]\\b|-pro\\b|opus|ultra|max")
    private val PREFERRED = listOf(
        Regex("gpt-5(\\.\\d+)?-(mini|nano)|gpt-4\\.1-mini|gpt-4o-mini"),
        Regex("gemini.*flash"),
        Regex("deepseek.*(chat|v3|v4)"),
        Regex("qwen.*(flash|plus|turbo)"),
        Regex("glm.*(flash|air)"),
        Regex("llama.*(70b|3\\.3)"),
        Regex("mini|flash|lite|small|haiku")
    )

    suspend fun pick(modelsUrl: String, key: String): List<String> {
        cache[modelsUrl]?.let { return it }
        return try {
            val text = withTimeout(10_000) {
                val resp = GLOBAL_CLIENT.get(modelsUrl) {
                    expectSuccess = false
                    header("authorization", "Bearer $key")
                }
                if (!resp.status.isSuccess()) error("HTTP " + resp.status.value)
                resp.bodyAsText()
            }
            val ids = Json.parseToJsonElement(text).jsonObject["data"]?.jsonArray
                ?.mapNotNull { it.jsonObject["id"]?.jsonPrimitive?.contentOrNull }
                ?.filter { !SKIP.containsMatchIn(it.lowercase()) }
                .orEmpty()
            val chosen = LinkedHashSet<String>()
            for (re in PREFERRED) {
                ids.firstOrNull { re.containsMatchIn(it.lowercase()) && it !in chosen }?.let { chosen += it }
                if (chosen.size >= 2) break
            }
            chosen.toList().also { if (it.isNotEmpty()) cache[modelsUrl] = it }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
