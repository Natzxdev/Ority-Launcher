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

import com.natzxdev.oritylauncher.game.download.assets.platform.modrinth.MODRINTH_API
import com.natzxdev.oritylauncher.utils.network.downloadFileSuspend
import com.natzxdev.oritylauncher.utils.network.httpGetJson
import io.ktor.http.Parameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.IOException

/**
 * Mengunduh mod yang hilang/salah versi dari Modrinth ke folder mods.
 * Jar lama dengan id mod yang sama dipindahkan ke mods_backup (tidak dihapus) dan dipulihkan jika gagal.
 */
object ModAutoInstaller {
    sealed interface Result {
        data class Success(val fileName: String, val backedUp: Boolean) : Result
        data object NotFound : Result
        data class Failed(val message: String) : Result
    }

    suspend fun install(mod: SuggestedMod, gameHome: String): Result = withContext(Dispatchers.IO) {
        val gameVersion = mod.gameVersion
        val loader = mod.loader
        if (gameVersion == null || loader == null || gameHome.isEmpty()) return@withContext Result.NotFound

        try {
            val (slug, versions) = findVersions(mod, loader, gameVersion) ?: return@withContext Result.NotFound
            val chosen = pickVersion(versions, mod.constraint, gameVersion) ?: return@withContext Result.NotFound
            val file = primaryFile(chosen) ?: return@withContext Result.NotFound

            val fileName = File(file.getValue("filename").jsonPrimitive.content).name
            if (!fileName.endsWith(".jar", ignoreCase = true)) return@withContext Result.NotFound
            val url = file.getValue("url").jsonPrimitive.content
            val sha1 = file["hashes"]?.jsonObject?.get("sha1")?.jsonPrimitive?.contentOrNull

            val modsDir = File(gameHome, "mods").also { it.mkdirs() }
            val target = File(modsDir, fileName)
            val temp = File(modsDir, "$fileName.part")
            temp.delete()

            try {
                downloadFileSuspend(url = url, outputFile = temp, sha1 = sha1)
            } catch (e: Exception) {
                temp.delete()
                throw e
            }

            // Unduhan sukses: baru pindahkan versi lama ke backup lalu pasang file baru.
            val ids = setOf(mod.modId, mod.slug, slug)
            val old = (ModScanner.findJarsForMod(gameHome, ids) + target).filter { it.isFile }.distinct()
            val moved = backup(old, File(gameHome, "mods_backup"))
            try {
                if (!temp.renameTo(target)) throw IOException("Cannot move downloaded file into mods folder")
            } catch (e: Exception) {
                temp.delete()
                restore(moved)
                throw e
            }
            Result.Success(fileName, moved.isNotEmpty())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failed(e.message ?: e.javaClass.simpleName)
        }
    }

    private suspend fun findVersions(mod: SuggestedMod, loader: String, gameVersion: String): Pair<String, JsonArray>? {
        val loaders = if (loader == "quilt") listOf("quilt", "fabric") else listOf(loader)
        fetchVersions(mod.slug, loaders, gameVersion)?.let { return mod.slug to it }

        val altSlug = searchSlug(mod) ?: return null
        if (altSlug.equals(mod.slug, ignoreCase = true)) return null
        return fetchVersions(altSlug, loaders, gameVersion)?.let { altSlug to it }
    }

    private suspend fun fetchVersions(slug: String, loaders: List<String>, gameVersion: String): JsonArray? {
        return try {
            val loadersJson = loaders.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }
            val result = httpGetJson<JsonArray>(
                url = "$MODRINTH_API/project/$slug/version",
                parameters = Parameters.build {
                    append("loaders", loadersJson)
                    append("game_versions", "[\"$gameVersion\"]")
                }
            )
            result.takeIf { it.isNotEmpty() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null // 404 / jaringan: coba jalur berikutnya
        }
    }

    private suspend fun searchSlug(mod: SuggestedMod): String? {
        return try {
            val result = httpGetJson<JsonObject>(
                url = "$MODRINTH_API/search",
                parameters = Parameters.build {
                    append("query", mod.displayName.ifEmpty { mod.slug })
                    append("facets", "[[\"project_type:mod\"]]")
                    append("limit", "5")
                }
            )
            result["hits"]?.jsonArray?.map { it.jsonObject }?.firstOrNull { hit ->
                val s = hit["slug"]?.jsonPrimitive?.contentOrNull
                val t = hit["title"]?.jsonPrimitive?.contentOrNull
                s.equals(mod.slug, ignoreCase = true) || t.equals(mod.displayName, ignoreCase = true)
            }?.get("slug")?.jsonPrimitive?.contentOrNull
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun primaryFile(version: JsonObject): JsonObject? {
        val files = version["files"]?.jsonArray?.map { it.jsonObject } ?: return null
        return files.firstOrNull { it["primary"]?.jsonPrimitive?.booleanOrNull == true } ?: files.firstOrNull()
    }

    private fun pickVersion(versions: JsonArray, constraintText: String?, gameVersion: String): JsonObject? {
        val constraint = VersionConstraint.parse(constraintText)
        val candidates = versions.map { it.jsonObject }.filter { v ->
            val number = v["version_number"]?.jsonPrimitive?.contentOrNull
            constraint == null || number == null || constraint.accepts(extractVersion(number, gameVersion))
        }
        return candidates.firstOrNull { it["version_type"]?.jsonPrimitive?.contentOrNull == "release" }
            ?: candidates.firstOrNull()
    }

    /** Versi mod dari version_number Modrinth; token yang sama dengan versi Minecraft diabaikan. */
    private fun extractVersion(versionNumber: String, gameVersion: String): String? =
        Regex("""\d+(?:\.\d+)+""").findAll(versionNumber).map { it.value }.firstOrNull { it != gameVersion }

    private fun backup(files: List<File>, dir: File): List<Pair<File, File>> {
        if (files.isEmpty()) return emptyList()
        dir.mkdirs()
        val moved = mutableListOf<Pair<File, File>>()
        for (f in files) {
            var dest = File(dir, f.name)
            if (dest.exists()) dest = File(dir, "${System.currentTimeMillis()}_${f.name}")
            if (f.renameTo(dest)) {
                moved += f to dest
            } else {
                f.copyTo(dest, overwrite = true)
                if (!f.delete()) { dest.delete(); throw IOException("Cannot back up ${f.name}") }
                moved += f to dest
            }
        }
        return moved
    }

    private fun restore(moved: List<Pair<File, File>>) {
        moved.forEach { (original, backup) ->
            runCatching { if (!backup.renameTo(original)) backup.copyTo(original, overwrite = true) }
        }
    }
}

/** Batas versi dari log mod loader: "0.5.8 or later", "[1.0,2.0)", ">=1.0 <2.0", dll. */
internal class VersionConstraint private constructor(
    private val min: List<Int>?, private val minInclusive: Boolean,
    private val max: List<Int>?, private val maxInclusive: Boolean
) {
    /** [version] null = tidak bisa dibaca → tidak disingkirkan. */
    fun accepts(version: String?): Boolean {
        val v = toNumbers(version) ?: return true
        min?.let { val c = compare(v, it); if (c < 0 || (c == 0 && !minInclusive)) return false }
        max?.let { val c = compare(v, it); if (c > 0 || (c == 0 && !maxInclusive)) return false }
        return true
    }

    companion object {
        private val MAVEN = Regex("""^([\[(])\s*([^,\])]*)\s*(?:,\s*([^,\])]*)\s*)?([\])])$""")
        private val OR_LATER = Regex("""^(\S+)\s+or\s+later$""", RegexOption.IGNORE_CASE)
        private val OR_EARLIER = Regex("""^(\S+)\s+or\s+earlier$""", RegexOption.IGNORE_CASE)
        private val COMPARATOR = Regex("""(>=|<=|>|<|=)\s*([0-9][\w.\-+]*)""")

        fun parse(text: String?): VersionConstraint? {
            val t = text?.trim()?.takeIf { it.isNotEmpty() && it != "*" } ?: return null
            MAVEN.find(t)?.let { m ->
                val lo = toNumbers(m.groupValues[2])
                val hasComma = t.contains(',')
                val hi = if (hasComma) toNumbers(m.groupValues[3]) else lo
                return VersionConstraint(lo, m.groupValues[1] == "[", hi, if (hasComma) m.groupValues[4] == "]" else true)
            }
            OR_LATER.find(t)?.let { return VersionConstraint(toNumbers(it.groupValues[1]), true, null, true) }
            OR_EARLIER.find(t)?.let { return VersionConstraint(null, true, toNumbers(it.groupValues[1]), true) }

            var min: List<Int>? = null; var minInc = true
            var max: List<Int>? = null; var maxInc = true
            var any = false
            for (m in COMPARATOR.findAll(t)) {
                val v = toNumbers(m.groupValues[2]) ?: continue
                any = true
                when (m.groupValues[1]) {
                    ">=" -> { min = v; minInc = true }
                    ">" -> { min = v; minInc = false }
                    "<=" -> { max = v; maxInc = true }
                    "<" -> { max = v; maxInc = false }
                    "=" -> { min = v; minInc = true; max = v; maxInc = true }
                }
            }
            return if (any) VersionConstraint(min, minInc, max, maxInc) else null
        }

        private fun toNumbers(s: String?): List<Int>? {
            val nums = Regex("""\d+""").findAll(s ?: "").mapNotNull { it.value.toIntOrNull() }.toList()
            return nums.takeIf { it.isNotEmpty() }
        }

        private fun compare(a: List<Int>, b: List<Int>): Int {
            for (i in 0 until maxOf(a.size, b.size)) {
                val c = (a.getOrElse(i) { 0 }).compareTo(b.getOrElse(i) { 0 })
                if (c != 0) return c
            }
            return 0
        }
    }
}
