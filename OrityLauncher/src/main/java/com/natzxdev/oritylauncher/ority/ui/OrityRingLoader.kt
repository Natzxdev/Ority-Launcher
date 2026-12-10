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


package com.natzxdev.oritylauncher.ority.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient

/** One full turn of the ring, in milliseconds (measured from the reference animation). */
private const val RING_TURN_MS = 6100

/**
 * Ority loading indicator: the two-piece logo ring turning clockwise.
 * The ring is tinted with the active gradient color, so it follows the theme.
 * Costs one rotating bitmap, so it is much lighter than the stock expressive indicator.
 */
@Composable
fun OrityRingLoader(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val angle by rememberInfiniteTransition(label = "ority_ring").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = RING_TURN_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ority_ring_angle"
    )
    Image(
        painter = painterResource(R.drawable.ic_ority_ring),
        contentDescription = null,
        colorFilter = ColorFilter.tint(LocalOrityGradient.current.primary),
        modifier = modifier
            .size(size)
            .rotate(angle)
    )
}
