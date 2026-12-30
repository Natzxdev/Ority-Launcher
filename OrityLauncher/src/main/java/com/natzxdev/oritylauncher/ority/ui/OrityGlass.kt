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

package com.natzxdev.oritylauncher.ority.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGlass
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient

/** Fill transparency used by glass surfaces (1 = opaque). */
/** Blur is disabled everywhere: wallpapers stay sharp. */
const val ORITY_BLUR_ENABLED = false

/** Glass card fill: a soft dark blue-black veil (about 36%) so text stays readable on bright wallpapers. */
private val GLASS_FILL = Color(0x5C0A0E1A)
/** Outside glass mode surfaces stay clearly more solid, so the two modes look different. */
private const val SOLID_MIN_ALPHA = 0.62f
/** Glass card edge. */
private val GLASS_EDGE = Color(0x4DFFFFFF)

/**
 * Makes a surface color see-through when liquid glass mode is on.
 * Outside of glass mode the color is returned untouched.
 */
@Composable
fun orityGlassFill(color: Color): Color =
    if (LocalOrityGlass.current) GLASS_FILL else color.copy(alpha = maxOf(color.alpha, SOLID_MIN_ALPHA))

/** 1dp light edge, brighter at the top-left like light catching glass. `null` when glass is off. */
@Composable
fun orityGlassBorder(): BorderStroke? =
    if (LocalOrityGlass.current) BorderStroke(1.2.dp, GLASS_EDGE) else null

/** Kept for API compatibility. Glass is flat and clean, so there is no extra highlight. */
@Composable
fun Modifier.orityGlassSheen(@Suppress("UNUSED_PARAMETER") shape: Shape): Modifier = this

/** Kept for API compatibility. No colored overlay: the wallpaper must stay untouched. */
@Composable
fun Modifier.orityAmbient(): Modifier = this

/**
 * Outline pill used for unselected tabs. Glass mode: transparent with a thin edge.
 * Normal mode: a clearly more solid fill and no edge.
 */
@Composable
fun Modifier.orityPill(shape: Shape): Modifier =
    if (LocalOrityGlass.current) {
        this.background(GLASS_FILL, shape).border(1.dp, GLASS_EDGE, shape)
    } else {
        this.background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f), shape)
    }

/** The dense glass of the large panels that sit over the game (editor menu, game menu, widget editor). */
class OrityPane(val container: Color, val contentColor: Color, val border: BorderStroke, val sheen: Brush)

private val PANE = OrityPane(
    //dense enough that the labels stay readable over the buttons of the layout
    container = Color(0xC20A0E1A),
    contentColor = Color.White,
    //light catching the edge and the top of the pane
    border = BorderStroke(
        1.2.dp,
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.32f))
        )
    ),
    sheen = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.16f),
        0.35f to Color.White.copy(alpha = 0.03f),
        1f to Color.Transparent
    )
)

/** `null` when liquid glass is off. */
@Composable
fun orityGlassPane(): OrityPane? = if (LocalOrityGlass.current) PANE else null
