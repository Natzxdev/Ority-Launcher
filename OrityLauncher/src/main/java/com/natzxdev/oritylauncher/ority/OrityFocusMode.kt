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
import android.app.ActivityManager
import android.content.Context
import com.natzxdev.oritylauncher.setting.AllSettings
import java.lang.ref.WeakReference

/**
 * Focus Mode: pins the game screen with Android's own screen pinning. Android asks the user first, needs no
 * permission, and drops the pin by itself when the game process ends, so no phone setting is ever left changed.
 */
object OrityFocusMode {
    private var pinned: WeakReference<Activity>? = null

    /** Asks at most once per game screen, so declining (or unpinning by hand) is not followed by a new prompt. */
    fun enter(activity: Activity) {
        if (pinned?.get() === activity || !AllSettings.orityFocusMode.getValue()) return
        runCatching {
            val manager = activity.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            if (manager.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
                activity.startLockTask()
                pinned = WeakReference(activity)
            }
        }
    }

    /** Must run before another screen is opened as a new task, Android blocks that while pinned. */
    fun release() {
        val activity = pinned?.get() ?: return
        runCatching { activity.stopLockTask() }
    }
}
