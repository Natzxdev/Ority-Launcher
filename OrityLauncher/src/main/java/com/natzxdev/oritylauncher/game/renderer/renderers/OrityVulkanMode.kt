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
import com.natzxdev.oritylauncher.context.GlobalContext
import com.natzxdev.oritylauncher.game.renderer.RendererInterface
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.utils.device.checkVulkanSupport
import com.natzxdev.oritylauncher.utils.logging.Logger

/**
 * Vulkan Mode. When it is on and the phone reports Vulkan, every game starts with the Vulkan based renderer
 * (Zink on Kopper), whatever renderer was picked and whatever the Minecraft version is.
 * If the phone has no Vulkan (or anything fails) the normal renderer choice is used instead.
 */
object OrityVulkanMode {
    private const val TAG = "OrityVulkanMode"

    fun isSupported(): Boolean = try {
        Build.VERSION.SDK_INT >= 24 && checkVulkanSupport(GlobalContext.packageManager)
    } catch (_: Throwable) {
        false
    }

    fun isActive(): Boolean = try {
        AllSettings.orityVulkanMode.getValue() && isSupported()
    } catch (_: Throwable) {
        false
    }

    /** The renderer to force, or null to keep the normal selection. */
    fun pick(renderers: List<RendererInterface>): RendererInterface? {
        if (!isActive()) return null
        val vulkan = renderers.firstOrNull { it.getUniqueIdentifier() == KopperZinkRenderer.getUniqueIdentifier() } ?: return null
        Logger.info(TAG, "Vulkan Mode on -> ${vulkan.getRendererName()}")
        return vulkan
    }
}
