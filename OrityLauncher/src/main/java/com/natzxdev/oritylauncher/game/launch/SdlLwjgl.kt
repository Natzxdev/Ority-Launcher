/*
 * Ority Launcher
 * Copyright (C) 2026 Natzxdev
 * Based on Zalith Launcher 2, Copyright (C) 2025-2026 MovTery and contributors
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

package com.natzxdev.oritylauncher.game.launch

import android.content.Context
import com.natzxdev.oritylauncher.BuildConfig
import com.natzxdev.oritylauncher.game.versioninfo.models.GameManifest
import com.natzxdev.oritylauncher.path.PathManager
import com.natzxdev.oritylauncher.utils.device.Architecture
import java.io.File

/**
 * Minecraft 26.3+ renders through SDL3 and needs LWJGL 3.4.1.
 * Only those versions use this; everything older keeps the normal LWJGL component.
 */
object SdlLwjgl {
    private const val ASSET_JARS = "lwjgl341"
    private const val ASSET_NATIVES = "app_runtime/lwjgl/3.4.1/natives"

    private val root: File get() = File(PathManager.DIR_COMPONENTS, "lwjgl341")
    private val nativesDir: File get() = File(root, "natives")

    fun isRequired(manifest: GameManifest): Boolean =
        manifest.libraries.any { it.name?.startsWith("org.lwjgl:lwjgl-sdl:") == true }

    /** Unpacks the jars and natives once per app install/update, returns the natives directory */
    fun unpack(context: Context): String {
        val stamp = "${BuildConfig.VERSION_CODE}-" +
            context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        val stampFile = File(root, "stamp")

        if (!stampFile.isFile || stampFile.readText() != stamp) {
            root.deleteRecursively()
            val abi = when (Architecture.getDeviceArchitecture()) {
                Architecture.ARCH_ARM64 -> "arm64-v8a"
                Architecture.ARCH_ARM -> "armeabi-v7a"
                Architecture.ARCH_X86_64 -> "x86_64"
                else -> "x86"
            }
            copyAssets(context, ASSET_JARS, root)
            copyAssets(context, "$ASSET_NATIVES/$abi", nativesDir)
            stampFile.writeText(stamp)
        }
        return nativesDir.absolutePath
    }

    /** lwjgl.jar first, then the merged modules, then the rest */
    fun classPath(): String = root.listFiles { file -> file.name.endsWith(".jar") }
        ?.sortedBy { file ->
            when (file.name) {
                "lwjgl.jar" -> 0
                "lwjgl-3.4.1-merged-modules.jar" -> 1
                else -> 2
            }
        }
        ?.joinToString(":") { it.absolutePath }
        ?: ""

    private fun copyAssets(context: Context, from: String, to: File) {
        val names = context.assets.list(from).orEmpty()
        check(names.isNotEmpty()) { "Missing LWJGL assets: $from" }
        to.mkdirs()
        names.forEach { name ->
            context.assets.open("$from/$name").use { input ->
                File(to, name).outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}
