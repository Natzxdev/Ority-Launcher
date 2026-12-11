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

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Native extraction cache, skeleton. NOT wired into the launch flow on purpose:
 * in this launcher the game's native libraries are not extracted by the launcher. They ship inside the APK
 * (`PathManager.DIR_NATIVE_LIB`) and LWJGL itself unpacks the rest at runtime into a cache folder it
 * already reuses between launches. Use this class if a version ever needs jar -> .so extraction by the launcher.
 *
 * Rules it follows:
 *  - works only inside [targetDir]; refuses to touch anything named `saves` or `mods` (and their contents)
 *  - the cache is trusted only when the folder is not empty AND [MARKER] exists AND it names the same version
 *  - extraction goes to a temporary folder first and is renamed into place only after it fully succeeded,
 *    so a crash in the middle never leaves a half-filled folder that looks valid
 *  - any failure deletes the folder and extracts again from scratch; errors never reach the user
 *  - everything runs on [Dispatchers.IO]
 */
object OrityNativesCache {
    const val MARKER = ".extraction_success"

    /**
     * @param extract fills the given (empty) folder with the extracted natives.
     * @return true when [targetDir] holds valid natives afterwards.
     */
    suspend fun checkAndExtractNatives(
        versionName: String,
        targetDir: File,
        extract: suspend (File) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isSafeTarget(targetDir)) return@withContext false
        OrityCacheStatus.begin()
        try {
            if (isValid(versionName, targetDir)) return@withContext true
            extractFresh(versionName, targetDir, extract)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            //last resort: clean and try once more, never surface the error
            try {
                extractFresh(versionName, targetDir, extract)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                false
            }
        } finally {
            OrityCacheStatus.end()
        }
    }

    /** Call when the game failed to start: the next launch extracts again. */
    fun invalidate(targetDir: File) {
        if (isSafeTarget(targetDir)) runCatching { targetDir.deleteRecursively() }
    }

    private fun isValid(versionName: String, dir: File): Boolean = runCatching {
        dir.isDirectory &&
            !dir.list().isNullOrEmpty() &&
            File(dir, MARKER).let { it.isFile && it.readText().trim() == versionName }
    }.getOrDefault(false)

    private suspend fun extractFresh(versionName: String, targetDir: File, extract: suspend (File) -> Unit): Boolean {
        val temp = File(targetDir.parentFile, targetDir.name + ".tmp")
        temp.deleteRecursively()
        targetDir.deleteRecursively()
        temp.mkdirs()
        extract(temp)
        if (temp.list().isNullOrEmpty()) {
            temp.deleteRecursively()
            return false
        }
        File(temp, MARKER).writeText(versionName)
        if (!temp.renameTo(targetDir)) {
            temp.deleteRecursively()
            return false
        }
        return true
    }

    /** Never operate on (or inside) a saves or mods folder. */
    private fun isSafeTarget(dir: File): Boolean = runCatching {
        val parts = dir.canonicalFile.invariantSeparatorsPath.split("/")
        parts.none { it.equals("saves", true) || it.equals("mods", true) }
    }.getOrDefault(false)
}
