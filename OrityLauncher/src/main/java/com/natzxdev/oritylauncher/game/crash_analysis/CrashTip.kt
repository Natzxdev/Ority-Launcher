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

package com.natzxdev.oritylauncher.game.crash_analysis

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CrashTip(
    val severity: Severity,
    val title: String,
    val description: String,
    val solution: String
) : Parcelable

enum class Severity {
    INFO,
    WARNING,
    ERROR
}

data class ModInfo(
    val id: String,
    val name: String,
    val version: String
)

data class CrashContext(
    val exitCode: Int,
    val isSignal: Boolean,
    val allocatedRamMb: Int,
    val renderer: String,
    val javaVersion: String,
    val gameHome: String,
    val logContent: String,
    val mods: List<ModInfo>
)
