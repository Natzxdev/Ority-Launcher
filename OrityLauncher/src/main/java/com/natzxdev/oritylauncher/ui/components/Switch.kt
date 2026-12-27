/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Modifications Copyright (C) 2026 Natzxdev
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

package com.natzxdev.oritylauncher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient

/**
 * Ority's switch: a thin rail with a diamond knob that turns as it slides.
 * Everything is drawn in one Canvas from a single animated value, so toggling never recomposes a subtree.
 */
@Composable
fun DefaultSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val progress = animateFloatAsState(if (checked) 1f else 0f, tween(180), label = "ority_switch")
    val gradient = LocalOrityGradient.current
    val brush = remember(gradient) { Brush.horizontalGradient(gradient.colors) }
    val off = MaterialTheme.colorScheme.outline
    val knobOff = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = source,
                indication = null,
                onValueChange = onCheckedChange
            )
            .size(width = 48.dp, height = 26.dp)
    ) {
        //read in the draw phase only
        val t = progress.value
        val alpha = if (enabled) 1f else 0.38f
        val railHeight = 10.dp.toPx()
        val railTop = (size.height - railHeight) / 2f
        val radius = CornerRadius(3.dp.toPx())
        val knob = 16.dp.toPx()
        val inset = 5.dp.toPx()
        val travel = size.width - knob - inset * 2
        val x = inset + travel * (if (layoutDirection == LayoutDirection.Ltr) t else 1f - t)

        drawRoundRect(off, Offset(0f, railTop), Size(size.width, railHeight), radius, alpha = alpha * 0.55f, style = Stroke(1.5.dp.toPx()))
        drawRoundRect(brush, Offset(0f, railTop), Size(size.width, railHeight), radius, alpha = alpha * t)

        val center = Offset(x + knob / 2f, size.height / 2f)
        val corner = Offset(center.x - knob / 2f, center.y - knob / 2f)
        rotate(degrees = 45f + 90f * t, pivot = center) {
            drawRoundRect(knobOff, corner, Size(knob, knob), radius, alpha = alpha * (1f - t))
            drawRoundRect(brush, corner, Size(knob, knob), radius, alpha = alpha * t)
        }
    }
}
