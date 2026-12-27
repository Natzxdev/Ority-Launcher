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

import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient

private val TrackShape = RoundedCornerShape(9.dp)
private val ThumbShape = RoundedCornerShape(6.dp)

/** Size and motion of the stock switch, squarer, with the Ority gradient when on. */
@Composable
fun DefaultSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()

    val trackColor = when {
        enabled && checked -> colors.checkedTrackColor
        enabled -> colors.uncheckedTrackColor
        checked -> colors.disabledCheckedTrackColor
        else -> colors.disabledUncheckedTrackColor
    }
    val borderColor = when {
        enabled && checked -> colors.checkedBorderColor
        enabled -> colors.uncheckedBorderColor
        checked -> colors.disabledCheckedBorderColor
        else -> colors.disabledUncheckedBorderColor
    }
    val thumbColor = when {
        //dark thumb reads on every stop of the gradient
        enabled && checked -> LocalOrityGradient.current.onGradient
        enabled -> colors.uncheckedThumbColor
        checked -> colors.disabledCheckedThumbColor
        else -> colors.disabledUncheckedThumbColor
    }

    val gradient = LocalOrityGradient.current
    val thumbSize by animateDpAsState(if (pressed) 28.dp else 24.dp, label = "switch_size")
    val center by animateDpAsState(if (checked) 36.dp else 16.dp, label = "switch_position")
    val rotation by animateFloatAsState(if (checked) 0f else -180f, label = "switch_rotation")

    Box(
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
            .wrapContentSize(Alignment.Center)
            .size(width = 52.dp, height = 32.dp)
            .then(
                if (checked) Modifier.background(gradient.horizontal(), TrackShape, alpha = if (enabled) 1f else 0.4f)
                else Modifier.background(trackColor, TrackShape).border(2.dp, borderColor, TrackShape)
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset((center - thumbSize / 2).roundToPx(), 0) }
                .layout { measurable, _ ->
                    //the animated size is read here, so pressing only relayouts instead of recomposing every frame
                    val px = thumbSize.roundToPx()
                    val placeable = measurable.measure(Constraints.fixed(px, px))
                    layout(px, px) { placeable.place(0, 0) }
                }
                .background(thumbColor, ThumbShape),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(
                modifier = Modifier.graphicsLayer { rotationZ = rotation },
                targetState = checked,
                label = "switch_icon"
            ) {
                Icon(
                    modifier = Modifier.size(16.dp),
                    painter = painterResource(
                        if (it) R.drawable.ic_check else R.drawable.ic_close
                    ),
                    contentDescription = null,
                    tint = if (checked) Color.White
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }
    }
}
