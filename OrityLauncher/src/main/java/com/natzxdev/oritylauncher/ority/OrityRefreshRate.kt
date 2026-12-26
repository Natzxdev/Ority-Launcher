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

package com.natzxdev.oritylauncher.ority

import android.app.Activity
import android.os.Build
import android.view.Display
import com.natzxdev.oritylauncher.utils.logging.Logger

/**
 * Asks the phone for its highest refresh rate. This is only a request: the system can still lower it
 * (battery saver, heat, or the display settings of the phone).
 */
object OrityRefreshRate {
    private const val TAG = "OrityRefreshRate"

    /**
     * [enabled] ON: prefer the fastest display mode of the current resolution.
     * [enabled] OFF: clear the preference, so the system decides again.
     */
    fun apply(activity: Activity, enabled: Boolean) {
        runCatching {
            val window = activity.window ?: return
            val params = window.attributes
            val best = if (enabled) fastestMode(activity) else null
            val modeId = best?.modeId ?: 0
            val rate = best?.refreshRate ?: 0f
            if (params.preferredDisplayModeId == modeId && params.preferredRefreshRate == rate) return
            params.preferredDisplayModeId = modeId
            params.preferredRefreshRate = rate
            window.attributes = params
        }.onFailure { e ->
            Logger.warning(TAG, "Failed to set the refresh rate", e)
        }
    }

    private fun fastestMode(activity: Activity): Display.Mode? {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        } ?: return null
        val current = display.mode
        return display.supportedModes
            .filter { it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight }
            .maxByOrNull { it.refreshRate }
    }
}
