/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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

package com.natzxdev.oritylauncher.game.crash_analysis

import com.natzxdev.oritylauncher.R

/**
 * Parser pola crash terstruktur: dependensi mod hilang / versi salah (Fabric, Quilt, Forge, NeoForge),
 * error renderer/GPU, kehabisan memori, dan versi Java. Hanya membaca log; tidak mengubah apa pun.
 */
object CrashPatternParser {
    private data class GameEnv(val gameVersion: String?, val loader: String?)

    private val FABRIC_LOAD = Regex("""Loading Minecraft (\S+) with (Fabric|Quilt) Loader""")
    private val MC_VERSION = Regex("""(?:fml\.mcVersion|Minecraft Version|MC version)[,:\s]+(\d+\.\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val MC_VERSION_FALLBACK = Regex("""\bMinecraft (1\.\d+(?:\.\d+)?)\b""")

    private val FABRIC_UNMET = Regex(
        """Mod '(.+?)' \(([^)]+)\)(?: (\S+))? requires (.+?) of mod '(.+?)' \(([^)]+)\), (?:which is missing|but only the wrong version is present: (\S+?))!"""
    )
    private val FORGE_DEP = Regex(
        """Mod ID: '([^']+)', Requested by: '([^']+)', Expected range: '([^']*)', Actual version: '([^']*)'"""
    )

    private val NON_DOWNLOADABLE = setOf(
        "minecraft", "fabricloader", "fabric-loader", "quilt_loader", "quilt-loader",
        "forge", "neoforge", "fml", "javafml", "mixinextras"
    )
    private val SLUG_ALIASES = mapOf(
        "fabric" to "fabric-api",
        "fabric-api-base" to "fabric-api",
        "kotlinforforge" to "kotlin-for-forge",
        "cloth_config" to "cloth-config",
        "geckolib3" to "geckolib",
        "fabric-language-kotlin" to "fabric-language-kotlin"
    )
    private val FABRIC_API_MODULE = Regex("""fabric-.+-v\d+""")

    private val RENDERER_PATTERNS = listOf(
        Regex("""GLFW error \d+[^\n]*"""),
        Regex("""EGL_(?:BAD_\w+|NOT_INITIALIZED)"""),
        Regex("""eglInitialize failed[^\n]*"""),
        Regex("""VK_ERROR_\w+"""),
        Regex("""UnsatisfiedLinkError[^\n]*(?:lwjgl|libGL|libEGL|libvulkan|OSMesa|ltw|gl4es)[^\n]*""", RegexOption.IGNORE_CASE),
        Regex("""Could not initialize class org\.lwjgl[^\n]*"""),
        Regex("""Pixel format not accelerated"""),
        Regex("""No OpenGL context found[^\n]*"""),
        Regex("""failed to (?:compile|link) (?:shader|program)[^\n]*""", RegexOption.IGNORE_CASE)
    )
    private val OOM_PATTERNS = listOf(
        Regex("""OutOfMemoryError: (?:Java heap space|GC overhead limit exceeded|Metaspace)"""),
        Regex("""Could not reserve enough space for object heap""")
    )
    private val CLASS_VERSION = Regex("""class file version (\d+)\.\d+""")
    private val REQUIRES_JAVA = Regex("""requires (?:java|Java) (?:version )?(\d+)""")

    fun parse(ctx: CrashContext): List<CrashReport> {
        val log = ctx.logContent
        if (log.isBlank()) return emptyList()
        val env = detectEnv(log)
        val reports = mutableListOf<CrashReport>()

        reports += parseFabricDependencies(log, env, ctx)
        reports += parseForgeDependencies(log, env)
        parseJava(log, ctx)?.let { reports += it }
        parseMemory(log, ctx)?.let { reports += it }
        parseRenderer(log, ctx)?.let { reports += it }
        if (reports.isEmpty()) parseGenericResolution(log)?.let { reports += it }

        return reports.distinctBy { it.reason }
    }

    private fun detectEnv(log: String): GameEnv {
        FABRIC_LOAD.find(log)?.let {
            return GameEnv(it.groupValues[1], it.groupValues[2].lowercase())
        }
        val version = MC_VERSION.find(log)?.groupValues?.get(1)
            ?: MC_VERSION_FALLBACK.find(log)?.groupValues?.get(1)
        val lower = log.lowercase()
        val loader = when {
            "neoforge" in lower -> "neoforge"
            "minecraftforge" in lower || "net.minecraftforge" in lower || "fml" in lower -> "forge"
            "fabricloader" in lower || "net.fabricmc" in lower -> "fabric"
            "quilt" in lower -> "quilt"
            else -> null
        }
        return GameEnv(version, loader)
    }

    private fun toSlug(modId: String): String {
        val id = modId.lowercase()
        SLUG_ALIASES[id]?.let { return it }
        if (FABRIC_API_MODULE.matches(id)) return "fabric-api"
        return id.replace('_', '-')
    }

    private fun constraintFromFabric(text: String): String? {
        val t = text.trim()
        if (t.equals("any version", ignoreCase = true)) return null
        return t.removePrefix("version ").trim().ifEmpty { null }
    }

    private fun buildMissingOrWrong(
        requester: String,
        depId: String,
        depName: String,
        constraint: String?,
        installed: String?,
        env: GameEnv
    ): CrashReport {
        val mod = SuggestedMod(
            modId = depId,
            slug = toSlug(depId),
            displayName = depName,
            gameVersion = env.gameVersion,
            loader = env.loader,
            constraint = constraint
        )
        val required = constraint ?: "*"
        return if (installed == null) {
            CrashReport(
                reason = CrashReason.MissingDependency(requester, mod),
                titleRes = R.string.crash_report_missing_title,
                descriptionRes = R.string.crash_report_missing_desc,
                descriptionArgs = listOf(requester, depName, required),
                suggestionRes = R.string.crash_report_missing_suggestion,
                suggestionArgs = listOf(depName),
                modBadge = depName,
                actionMod = mod
            )
        } else {
            CrashReport(
                reason = CrashReason.WrongVersion(requester, mod, installed),
                titleRes = R.string.crash_report_wrong_title,
                descriptionRes = R.string.crash_report_wrong_desc,
                descriptionArgs = listOf(requester, depName, required, installed),
                suggestionRes = R.string.crash_report_wrong_suggestion,
                suggestionArgs = listOf(depName),
                modBadge = depName,
                actionMod = mod
            )
        }
    }

    private fun parseFabricDependencies(log: String, env: GameEnv, ctx: CrashContext): List<CrashReport> {
        val out = mutableListOf<CrashReport>()
        for (m in FABRIC_UNMET.findAll(log)) {
            val requester = m.groupValues[1]
            val depId = m.groupValues[6]
            val depName = m.groupValues[5]
            val constraint = constraintFromFabric(m.groupValues[4])
            val installed = m.groupValues[7].ifEmpty { null }

            when (depId.lowercase()) {
                "java" -> {
                    val required = Regex("""\d+""").find(constraint ?: "")?.value?.toIntOrNull()
                    out += javaReport(required, ctx)
                }
                in NON_DOWNLOADABLE -> out += resolutionReport(m.value.trim())
                else -> out += buildMissingOrWrong(requester, depId, depName, constraint, installed, env)
            }
        }
        return out
    }

    private fun parseForgeDependencies(log: String, env: GameEnv): List<CrashReport> {
        val out = mutableListOf<CrashReport>()
        for (m in FORGE_DEP.findAll(log)) {
            val depId = m.groupValues[1]
            val requester = m.groupValues[2]
            val range = m.groupValues[3].ifEmpty { null }
            val actual = m.groupValues[4]
            if (depId.lowercase() in NON_DOWNLOADABLE) {
                out += resolutionReport(m.value.trim())
                continue
            }
            val missing = actual.contains("MISSING", ignoreCase = true)
            out += buildMissingOrWrong(
                requester = requester,
                depId = depId,
                depName = depId,
                constraint = range,
                installed = if (missing) null else actual,
                env = env
            )
        }
        return out
    }

    private fun javaReport(required: Int?, ctx: CrashContext) = CrashReport(
        reason = CrashReason.JavaVersion(required, ctx.javaVersion),
        titleRes = R.string.crash_report_java_title,
        descriptionRes = R.string.crash_report_java_desc,
        descriptionArgs = listOf(required?.toString() ?: "?", ctx.javaVersion.ifEmpty { "?" }),
        suggestionRes = R.string.crash_report_java_suggestion,
        suggestionArgs = listOf(required?.toString() ?: "?")
    )

    private fun parseJava(log: String, ctx: CrashContext): CrashReport? {
        if (log.contains("UnsupportedClassVersionError")) {
            val major = CLASS_VERSION.find(log)?.groupValues?.get(1)?.toIntOrNull()
            // class file version N => Java (N - 44), mis. 65 => Java 21
            return javaReport(major?.minus(44)?.takeIf { it > 0 }, ctx)
        }
        REQUIRES_JAVA.find(log)?.groupValues?.get(1)?.toIntOrNull()?.let { return javaReport(it, ctx) }
        return null
    }

    private fun parseMemory(log: String, ctx: CrashContext): CrashReport? {
        if (OOM_PATTERNS.none { it.containsMatchIn(log) }) return null
        return CrashReport(
            reason = CrashReason.OutOfMemory(ctx.allocatedRamMb),
            titleRes = R.string.crash_report_oom_title,
            descriptionRes = R.string.crash_report_oom_desc,
            descriptionArgs = listOf(ctx.allocatedRamMb),
            suggestionRes = R.string.crash_report_oom_suggestion
        )
    }

    private fun parseRenderer(log: String, ctx: CrashContext): CrashReport? {
        val hit = RENDERER_PATTERNS.firstNotNullOfOrNull { it.find(log) } ?: return null
        val renderer = ctx.renderer.ifEmpty { "?" }
        return CrashReport(
            reason = CrashReason.RendererError(renderer, hit.value.trim().take(160)),
            titleRes = R.string.crash_report_renderer_title,
            descriptionRes = R.string.crash_report_renderer_desc,
            descriptionArgs = listOf(renderer),
            suggestionRes = R.string.crash_report_renderer_suggestion
        )
    }

    private fun resolutionReport(detail: String) = CrashReport(
        reason = CrashReason.ModResolution(detail),
        titleRes = R.string.crash_report_resolution_title,
        descriptionRes = R.string.crash_report_resolution_desc,
        descriptionArgs = listOf(detail.take(200)),
        suggestionRes = R.string.crash_report_resolution_suggestion
    )

    private fun parseGenericResolution(log: String): CrashReport? {
        val markers = listOf(
            "ModResolutionException", "Incompatible mod set", "Some of your mods are incompatible",
            "ModLoadingException", "Mod resolution failed"
        )
        val line = log.lineSequence().firstOrNull { l -> markers.any { l.contains(it) } } ?: return null
        return resolutionReport(line.trim())
    }
}
