/*
 * Ority Launcher
 * Copyright (C) 2026 NatzxDev
 *
 * Ority Launcher is an unofficial modification of Zalith Launcher 2 Plus,
 * which is itself derived from Zalith Launcher 2 (Copyright (C) 2025 MovTery
 * and contributors).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */


package com.natzxdev.oritylauncher.ority

import com.natzxdev.oritylauncher.game.versioninfo.models.GameManifest
import com.natzxdev.oritylauncher.path.PathManager
import java.io.File
import java.security.MessageDigest

/**
 * Remembers the classpath string of a game version between launches.
 *
 * Cache entry = signature line + classpath line, stored in the launcher cache dir.
 * The signature changes whenever the version's library list or client jar changes,
 * and a hit is only trusted when the first and last jar still exist. Everything is
 * wrapped so that any failure simply means "no cache" and the normal path runs.
 * This runs on the game launch worker thread, never on the UI thread.
 */
object OrityClasspathCache {
    private val dir: File get() = File(PathManager.DIR_CACHE, "ority_classpath")

    private fun fileFor(versionName: String): File {
        val safe = MessageDigest.getInstance("SHA-256")
            .digest(versionName.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .take(24)
        return File(dir, "$safe.txt")
    }

    fun signature(manifest: GameManifest, clientJar: File): String = runCatching {
        val libs = manifest.libraries.joinToString("|") { it.name.orEmpty() }
        val raw = "$libs#${clientJar.absolutePath}#${clientJar.length()}#${clientJar.lastModified()}"
        MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }.getOrDefault("")

    fun read(versionName: String, signature: String): String? = runCatching {
        if (signature.isEmpty()) return null
        val file = fileFor(versionName)
        if (!file.isFile) return null
        val lines = file.readLines()
        if (lines.size < 2 || lines[0] != signature) return null
        val classpath = lines[1]
        if (classpath.isEmpty()) return null
        val jars = classpath.split(":")
        if (!File(jars.first()).exists() || !File(jars.last()).exists()) return null
        classpath
    }.getOrNull()

    fun write(versionName: String, signature: String, classpath: String) {
        runCatching {
            if (signature.isEmpty() || classpath.isEmpty()) return
            dir.mkdirs()
            val target = fileFor(versionName)
            val tmp = File(dir, target.name + ".tmp")
            tmp.writeText(signature + "\n" + classpath + "\n")
            if (!tmp.renameTo(target)) tmp.delete()
        }
    }
}
