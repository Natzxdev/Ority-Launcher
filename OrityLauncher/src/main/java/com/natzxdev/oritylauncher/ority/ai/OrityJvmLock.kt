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

import com.natzxdev.oritylauncher.setting.AllSettings

/**
 * Lock and one-slot backup of the AI JVM arguments, which apply globally.
 * The UI is the only caller and must confirm with the user before [delete] or [restore].
 */
object OrityJvmLock {
    fun isLocked(): Boolean = AllSettings.aiJvmLocked.state

    fun hasBackup(): Boolean = !isLocked() && AllSettings.aiJvmArgs.state.isNotBlank()

    fun apply(plan: OrityJvmWhitelist.Plan) {
        if (!isLocked()) rememberCurrent()
        else restoreRam()
        AllSettings.aiJvmArgs.save(plan.argsLine())
        AllSettings.aiJvmRam.save(if (plan.heapMb > 0) plan.heapMb else -1)
        lockNow()
    }

    /** "Edit manually": the lock and badge go away, the AI result stays in the backup slot. */
    fun unlock() {
        AllSettings.aiJvmLocked.save(false)
    }

    fun restore() {
        if (hasBackup()) {
            rememberCurrent()
            lockNow()
        }
    }

    /** Removes the AI result and brings back what was used before it. */
    fun delete() {
        AllSettings.aiJvmLocked.save(false)
        AllSettings.jvmArgs.save(AllSettings.aiJvmPrevArgs.getValue())
        restoreRam()
        AllSettings.aiJvmArgs.reset()
        AllSettings.aiJvmRam.reset()
        AllSettings.aiJvmPrevArgs.reset()
        AllSettings.aiJvmPrevRam.reset()
    }

    private fun rememberCurrent() {
        AllSettings.aiJvmPrevArgs.save(AllSettings.jvmArgs.getValue())
        //a RAM value that is still the AI one is not the user's own, keep the older one
        val ai = AllSettings.aiJvmRam.getValue()
        val ram = AllSettings.ramAllocation.getValue()
        if (ai <= 0 || ram != ai) AllSettings.aiJvmPrevRam.save(ram ?: -1)
    }

    /** Only undo the RAM value if the user has not changed it since the AI set it. */
    private fun restoreRam() {
        val ai = AllSettings.aiJvmRam.getValue()
        if (ai <= 0 || AllSettings.ramAllocation.getValue() != ai) return
        val previous = AllSettings.aiJvmPrevRam.getValue()
        if (previous > 0) AllSettings.ramAllocation.save(previous)
        else AllSettings.ramAllocation.reset()
    }

    private fun lockNow() {
        AllSettings.jvmArgs.save(AllSettings.aiJvmArgs.getValue())
        val ram = AllSettings.aiJvmRam.getValue()
        if (ram > 0) AllSettings.ramAllocation.save(ram)
        AllSettings.aiJvmLocked.save(true)
    }
}
