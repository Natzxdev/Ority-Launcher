/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Modifications Copyright (C) 2026 Natzxdev and Ority Team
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

package com.natzxdev.oritylauncher.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/** Default (system font) typography. Also the one used by "sensitive" text such as logs and changelogs. */
val AppTypography = Typography()

/** The same typography with [family] applied to every text style. */
fun Typography.withFontFamily(family: FontFamily): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family)
)

object OrityFonts {
    private val weights = listOf(
        "Light" to FontWeight.Light,
        "Regular" to FontWeight.Normal,
        "Medium" to FontWeight.Medium,
        "SemiBold" to FontWeight.SemiBold,
        "Bold" to FontWeight.Bold
    )

    /**
     * Chakra Petch, loaded from `assets/fonts/ChakraPetch-<Weight>.ttf`.
     * Returns null (system font is used) when the files are missing or broken, so a build never fails
     * or crashes because of the font.
     */
    fun chakraPetch(context: Context): FontFamily? {
        val assets = context.assets
        val present = runCatching { assets.list("fonts")?.toSet() }.getOrNull() ?: return null
        val fonts = weights.mapNotNull { (name, weight) ->
            val file = "ChakraPetch-$name.ttf"
            if (file !in present) return@mapNotNull null
            val path = "fonts/$file"
            if (runCatching { Typeface.createFromAsset(assets, path) }.isFailure) return@mapNotNull null
            Font(path, assets, weight, FontStyle.Normal)
        }
        return fonts.takeIf { it.isNotEmpty() }?.let { FontFamily(it) }
    }
}

/** Wrap text that must stay in the plain system font (logs, changelogs, licenses, code). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DefaultFontScope(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = MaterialTheme.colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = MaterialTheme.shapes,
        typography = AppTypography,
        content = content
    )
}
