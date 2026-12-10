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

package com.natzxdev.oritylauncher.ority.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.natzxdev.oritylauncher.setting.AllSettings

/** Default stops of the "custom" gradient (same as the blue preset). */
const val ORITY_DEFAULT_CUSTOM_GRADIENT = "#00AEFF,#4DDDEE,#D8FFFF"

/**
 * Gradient presets. Every preset has exactly three stops: strong -> mid -> soft.
 * [BLUE] is the default.
 */
enum class OrityGradientPreset(val stops: List<Color>) {
    BLUE(listOf(Color(0xFF00AEFF), Color(0xFF4DDDEE), Color(0xFFD8FFFF))),
    PINK(listOf(Color(0xFFFF0044), Color(0xFFEE5C8C), Color(0xFFFFD0F0))),
    PURPLE(listOf(Color(0xFFB000FF), Color(0xFFDC5AE8), Color(0xFFF6D8FF))),
    GREEN(listOf(Color(0xFF00FF66), Color(0xFF88F59A), Color(0xFFD2FFE4))),
    YELLOW(listOf(Color(0xFFFFFC00), Color(0xFFEFF788), Color(0xFFFFFCD1))),
    /** Stops come from [AllSettings.orityGradientCustom]. */
    CUSTOM(emptyList())
}

/** A resolved gradient with at least two stops. */
data class OrityGradient(val colors: List<Color>) {
    init { require(colors.size >= 2) { "A gradient needs at least two colors" } }

    /** Strongest stop, also used as the Material seed color. */
    val primary: Color get() = colors.first()
    val mid: Color get() = colors[colors.size / 2]
    val soft: Color get() = colors.last()

    fun horizontal(): Brush = Brush.horizontalGradient(colors)
    fun vertical(): Brush = Brush.verticalGradient(colors)
    fun diagonal(): Brush = Brush.linearGradient(colors, start = Offset.Zero, end = Offset.Infinite)

    /** Readable text color to put on top of the gradient (dark navy). */
    val onGradient: Color get() = Color(0xFF07102A)
}

val DefaultOrityGradient = OrityGradient(OrityGradientPreset.BLUE.stops)

val LocalOrityGradient = staticCompositionLocalOf { DefaultOrityGradient }

/** True when liquid glass mode is enabled. */
val LocalOrityGlass = staticCompositionLocalOf { false }

/** Parses "#RRGGBB" (or "RRGGBB"). Returns null for anything invalid. */
fun parseHexColor(raw: String): Color? {
    val t = raw.trim().removePrefix("#")
    if (t.length != 6 || !t.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) return null
    return Color(0xFF000000.toInt() or t.toInt(16))
}

fun Color.toHex(): String = "#%06X".format(toArgb() and 0xFFFFFF)

/** Serializes three colors for [AllSettings.orityGradientCustom]. */
fun encodeCustomGradient(colors: List<Color>): String = colors.joinToString(",") { it.toHex() }

/** Safe parser: falls back to the default stops when stored data is corrupt. */
fun decodeCustomGradient(raw: String): List<Color> {
    val parsed = raw.split(',').mapNotNull { parseHexColor(it) }
    return if (parsed.size == 3) parsed else OrityGradientPreset.BLUE.stops
}

fun resolveOrityGradient(preset: OrityGradientPreset, customRaw: String): OrityGradient =
    OrityGradient(
        if (preset == OrityGradientPreset.CUSTOM) decodeCustomGradient(customRaw) else preset.stops
    )

/** Reads the current gradient from settings (recomposes when the setting changes). */
@Composable
fun rememberOrityGradient(): OrityGradient {
    val preset = AllSettings.orityGradientPreset.state
    val custom = AllSettings.orityGradientCustom.state
    return remember(preset, custom) { resolveOrityGradient(preset, custom) }
}
