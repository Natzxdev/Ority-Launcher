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

package com.natzxdev.oritylauncher.ority.ai

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.natzxdev.oritylauncher.game.version.installed.VersionConfig

/**
 * Lock and one-slot backup of the AI JVM arguments of a version, stored in its version config.
 * The UI is the only caller and must confirm with the user before [delete] or [restore].
 */
object OrityJvmLock {
    /** Bumped after every change so Compose screens re-read the plain config fields. */
    var revision by mutableIntStateOf(0)
        private set

    fun isLocked(config: VersionConfig): Boolean = config.aiJvmLocked == true

    fun hasBackup(config: VersionConfig): Boolean = !isLocked(config) && !config.aiJvmArgs.isNullOrBlank()

    @Throws(Throwable::class)
    fun apply(config: VersionConfig, plan: OrityJvmWhitelist.Plan) = change(config) {
        if (!isLocked(config)) rememberCurrent(config)
        else restoreRam(config)
        config.aiJvmArgs = plan.argsLine()
        config.aiJvmRam = plan.heapMb.takeIf { it > 0 }
        lockNow(config)
    }

    /** "Edit manually": the lock and badge go away, the AI result stays in the backup slot. */
    @Throws(Throwable::class)
    fun unlock(config: VersionConfig) = change(config) {
        config.aiJvmLocked = null
    }

    @Throws(Throwable::class)
    fun restore(config: VersionConfig) = change(config) {
        if (hasBackup(config)) {
            rememberCurrent(config)
            lockNow(config)
        }
    }

    /** Removes the AI result and brings back what the version used before it. */
    @Throws(Throwable::class)
    fun delete(config: VersionConfig) = change(config) {
        config.aiJvmLocked = null
        config.jvmArgs = config.aiJvmPrevArgs.orEmpty()
        restoreRam(config)
        config.aiJvmArgs = null
        config.aiJvmRam = null
        config.aiJvmPrevArgs = null
        config.aiJvmPrevRam = null
    }

    private fun rememberCurrent(config: VersionConfig) {
        config.aiJvmPrevArgs = config.jvmArgs
        //a RAM value that is still the AI one is not the user's own, keep the older one
        if (config.aiJvmRam == null || config.ramAllocation != config.aiJvmRam) {
            config.aiJvmPrevRam = config.ramAllocation
        }
    }

    /** Only undo the RAM value if the user has not changed it since the AI set it. */
    private fun restoreRam(config: VersionConfig) {
        if (config.aiJvmRam != null && config.ramAllocation == config.aiJvmRam) {
            config.ramAllocation = config.aiJvmPrevRam ?: -1
        }
    }

    private fun lockNow(config: VersionConfig) {
        config.jvmArgs = config.aiJvmArgs.orEmpty()
        config.aiJvmRam?.let { config.ramAllocation = it }
        config.aiJvmLocked = true
    }

    private inline fun change(config: VersionConfig, block: () -> Unit) {
        val before = config.copy()
        try {
            block()
            config.saveWithThrowable()
        } catch (e: Throwable) {
            config.jvmArgs = before.jvmArgs
            config.ramAllocation = before.ramAllocation
            config.copyAiJvmFrom(before)
            throw e
        } finally {
            revision++
        }
    }
}
