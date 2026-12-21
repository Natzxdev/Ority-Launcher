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

package com.natzxdev.oritylauncher.game.renderer.renderers

import android.os.Build
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.context.GlobalContext
import com.natzxdev.oritylauncher.game.renderer.RendererInterface
import com.natzxdev.oritylauncher.utils.logging.Logger
import com.natzxdev.oritylauncher.utils.settings.MobileGluesConfig

private const val TAG = "OrityAutoRenderer"

/**
 * "Auto" renderer. It is a real entry of the renderer list, but when the game starts it is replaced
 * by the renderer that fits this phone and Minecraft version best:
 *  - MobileGlues (GL on top of OpenGL ES) for Minecraft 1.17+ on Android 8+, with a safe, low-bug profile;
 *  - NGGL4ES as the fallback for old versions and old phones.
 * Everything is fail-silent: if anything goes wrong the launcher simply keeps the classic renderer.
 */
object OrityAutoRenderer : RendererInterface {
    const val ID = "ority-auto"

    override fun getRendererId(): String = "auto"
    override fun getUniqueIdentifier(): String = ID
    override fun getRendererName(): String = runCatching { GlobalContext.getString(R.string.ority_renderer_auto) }.getOrDefault("Auto")
    override fun getRendererSummary(): String? =
        runCatching { GlobalContext.getString(R.string.ority_renderer_auto_summary) }.getOrNull()

    //The members below only matter if this object is used directly; at launch the resolved renderer is used.
    private val fallback: RendererInterface get() = NGGL4ESRenderer
    override fun getRendererEnv() = fallback.getRendererEnv()
    override fun getDlopenLibrary() = fallback.getDlopenLibrary()
    override fun getRendererLibrary() = fallback.getRendererLibrary()
    override fun getRendererEGL() = fallback.getRendererEGL()

    /** Picks the renderer for [minecraftVersion] from the loaded [renderers]. */
    fun resolve(renderers: List<RendererInterface>, minecraftVersion: String?): RendererInterface {
        val classic = renderers.firstOrNull { it.getUniqueIdentifier() == NGGL4ESRenderer.getUniqueIdentifier() }
            ?: renderers.firstOrNull { it !== this }
            ?: NGGL4ESRenderer
        return try {
            val mg = renderers.firstOrNull { it.getUniqueIdentifier() == MobileGluesRenderer.getUniqueIdentifier() }
            if (mg != null && Build.VERSION.SDK_INT >= 26 && isAtLeast117(minecraftVersion)) {
                tuneMobileGlues()
                Logger.info(TAG, "Auto renderer -> MobileGlues (mc=$minecraftVersion)")
                mg
            } else {
                Logger.info(TAG, "Auto renderer -> ${classic.getRendererName()} (mc=$minecraftVersion)")
                classic
            }
        } catch (e: Exception) {
            classic
        }
    }

    /** Release versions below 1.17 use the classic renderer; snapshots and unknown versions count as new. */
    private fun isAtLeast117(mc: String?): Boolean {
        val minor = Regex("""^1\.(\d+)""").find(mc ?: return true)?.groupValues?.get(1)?.toIntOrNull() ?: return true
        return minor >= 17
    }

    /**
     * Writes a safe MobileGlues profile only when the user has no config yet; an existing config is never touched.
     */
    private fun tuneMobileGlues() {
        try {
            if (MobileGluesConfig.load() != null) return
            val config = MobileGluesConfig()
            config.set("enableANGLE", 1)
            config.set("enableNoError", 0)
            config.set("enableExtTimerQuery", 1)
            config.set("enableExtComputeShader", 0)
            config.set("enableExtDirectStateAccess", 0)
            config.set("maxGlslCacheSize", 64)
            config.set("angleDepthClearFixMode", 0)
            config.set("customGLVersion", 0)
            config.set("fsr1Setting", 0)
            config.save()
        } catch (_: Exception) {
            //stay silent: the renderer works with its own defaults
        }
    }
}
