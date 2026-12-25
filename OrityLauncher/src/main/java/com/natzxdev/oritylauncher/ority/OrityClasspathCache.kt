/*
 * Ority Launcher
 * Copyright (C) 2026 Natzxdev and Ority Team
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

package com.natzxdev.oritylauncher.ority

import com.natzxdev.oritylauncher.game.versioninfo.models.GameManifest
import com.natzxdev.oritylauncher.path.PathManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.security.MessageDigest
import java.util.Random
import java.util.concurrent.ConcurrentHashMap

/**
 * Small "Checking cache..." signal for the UI. It is true only while a cache check/extraction runs;
 * the UI should show it only after a short delay (about 1 second), so quick checks never flash.
 */
object OrityCacheStatus {
    private val _checking = MutableStateFlow(false)
    val checking: StateFlow<Boolean> = _checking.asStateFlow()

    internal fun begin() { _checking.value = true }
    internal fun end() { _checking.value = false }
}

/**
 * Remembers the classpath string of a game version between launches.
 *
 * Cache entry = signature line + classpath line, stored in the launcher cache dir (never in the game
 * folder, so saves/ and mods/ are never touched).
 *
 * The signature changes whenever the version name, the version's library list, the client jar or the
 * libraries folder (last-modified) changes. A hit is only trusted when the first jar, the last jar and
 * three random jars of the list still exist. Any anomaly or exception deletes the cache entry and the
 * caller falls back to the normal scan, which then writes a fresh entry. No error is ever shown.
 *
 * It runs on the game launch worker thread, never on the UI thread.
 */
object OrityClasspathCache {
    private val dir: File get() = File(PathManager.DIR_CACHE, "ority_classpath")
    private const val RANDOM_CHECKS = 3

    /** RAM only (no file): signature + classpath of versions already resolved in this session. */
    private class MemEntry(val signature: String, val classpath: String)
    private val memory = ConcurrentHashMap<String, MemEntry>()

    private fun fileFor(versionName: String): File {
        val safe = MessageDigest.getInstance("SHA-256")
            .digest(versionName.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .take(24)
        return File(dir, "$safe.txt")
    }

    fun signature(
        versionName: String,
        manifest: GameManifest,
        clientJar: File,
        librariesDir: File
    ): String = runCatching {
        val libs = manifest.libraries.joinToString("|") { it.name.orEmpty() }
        val raw = "$versionName#$libs#${clientJar.absolutePath}#${clientJar.length()}#${clientJar.lastModified()}" +
            "#${librariesDir.absolutePath}#${librariesDir.lastModified()}"
        MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }.getOrDefault("")

    /**
     * The cached classpath, or null when there is no cache or it is no longer trustworthy.
     *
     * @param trustCache when true (Experimental Mode) a matching signature is enough and the jars are not
     * spot-checked on disk. If a jar is really gone the game fails to start, the crash screen offers to turn
     * the mode off, and [invalidate] drops the entry.
     */
    fun read(versionName: String, signature: String, trustCache: Boolean = false): String? {
        if (signature.isEmpty()) return null
        //Session cache first: same signature (version json, client jar, libraries folder unchanged) and the
        //jars still exist. Anything else drops the RAM entry and falls through to the file cache / full scan.
        try {
            memory[versionName]?.let { entry ->
                if (entry.signature == signature && allExist(entry.classpath.split(":"))) return entry.classpath
                memory.remove(versionName)
            }
        } catch (_: Throwable) {
            memory.remove(versionName)
        }
        val file = fileFor(versionName)
        OrityCacheStatus.begin()
        return try {
            if (!file.isFile) return null
            val lines = file.readLines()
            val valid = lines.size >= 2 && lines[0] == signature && lines[1].isNotEmpty() &&
                (trustCache || allExist(lines[1].split(":")))
            if (valid) {
                runCatching { memory[versionName] = MemEntry(signature, lines[1]) }
                lines[1]
            } else {
                file.delete() //stale or damaged: drop it, the normal scan writes a fresh one
                null
            }
        } catch (_: Throwable) {
            runCatching { file.delete() }
            null
        } finally {
            OrityCacheStatus.end()
        }
    }

    fun write(versionName: String, signature: String, classpath: String) {
        runCatching {
            if (signature.isEmpty() || classpath.isEmpty()) return
            memory[versionName] = MemEntry(signature, classpath)
            dir.mkdirs()
            val target = fileFor(versionName)
            val tmp = File(dir, target.name + ".tmp")
            tmp.writeText(signature + "\n" + classpath + "\n")
            if (!tmp.renameTo(target)) tmp.delete()
        }
    }

    /** Forget the cache of a version (for example after a failed launch). */
    fun invalidate(versionName: String) {
        runCatching { memory.remove(versionName) }
        runCatching { fileFor(versionName).delete() }
    }

    /** First, last and a few random jars must still exist. */
    private fun allExist(jars: List<String>): Boolean {
        if (jars.isEmpty()) return false
        if (!File(jars.first()).exists() || !File(jars.last()).exists()) return false
        val random = Random()
        repeat(minOf(RANDOM_CHECKS, jars.size)) {
            if (!File(jars[random.nextInt(jars.size)]).exists()) return false
        }
        return true
    }
}
