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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SelectableChipElevation
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGlass
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient

/*
 * Drop-in replacements for the Material 3 selection controls. They keep the same
 * signatures, so a file only needs to change its import to get the Ority look:
 *  - "on" state is filled with the gradient the user picked in settings
 *  - "off" state follows liquid glass mode (clear glass + thin edge) or a solid surface
 * Unused Material [colors] parameters are accepted for source compatibility only.
 */

private const val DISABLED_ALPHA = 0.38f

// ---------------------------------------------------------------------------------------------
// Switch
// ---------------------------------------------------------------------------------------------

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: SwitchColors? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val gradient = LocalOrityGradient.current
    val scheme = MaterialTheme.colorScheme
    val glass = LocalOrityGlass.current
    val progress by animateFloatAsState(if (checked) 1f else 0f, label = "ority_switch")

    val offFill = orityGlassFill(scheme.surfaceContainerHighest)
    val border = if (glass) BorderStroke(1.2.dp, Color.White.copy(alpha = 0.30f + 0.20f * progress))
    else BorderStroke(2.dp, scheme.outline.copy(alpha = 1f - progress))

    val thumbSize = if (thumbContent != null) 24.dp else lerpDp(16.dp, 24.dp, progress)
    val thumbX = lerpDp(if (thumbContent != null) 4.dp else 8.dp, 24.dp, progress)
    val thumbColor = lerpColor(if (glass) Color.White.copy(alpha = 0.85f) else scheme.outline, Color.White, progress)

    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = interactionSource,
            indication = null,
            onValueChange = onCheckedChange
        )
    } else Modifier

    Box(
        modifier = modifier
            .then(toggle)
            .minimumInteractiveComponentSize()
            .wrapContentSize(Alignment.Center)
            .requiredSize(52.dp, 32.dp)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(CircleShape)
            .background(offFill, CircleShape)
            .drawBehind { drawRect(brush = gradient.horizontal(), alpha = progress) }
            .border(border, CircleShape),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbX)
                .size(thumbSize)
                .clip(CircleShape)
                .background(thumbColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            thumbContent?.invoke()
        }
    }
}

// ---------------------------------------------------------------------------------------------
// RadioButton
// ---------------------------------------------------------------------------------------------

@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: RadioButtonColors? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val gradient = LocalOrityGradient.current
    val idle = MaterialTheme.colorScheme.onSurfaceVariant
    val dot by animateFloatAsState(if (selected) 1f else 0f, label = "ority_radio")
    val alpha = if (enabled) 1f else DISABLED_ALPHA

    val select = if (onClick != null) {
        Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            interactionSource = interactionSource,
            indication = ripple(bounded = false, radius = 24.dp),
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .then(select)
            .minimumInteractiveComponentSize()
            .wrapContentSize(Alignment.Center)
            .requiredSize(20.dp)
            .drawBehind {
                val stroke = 2.dp.toPx()
                val radius = (size.minDimension - stroke) / 2f
                drawCircle(idle, radius = radius, style = Stroke(stroke), alpha = (1f - dot) * alpha)
                drawCircle(gradient.horizontal(), radius = radius, style = Stroke(stroke), alpha = dot * alpha)
                drawCircle(gradient.horizontal(), radius = 5.dp.toPx() * dot, alpha = alpha)
            }
    )
}

// ---------------------------------------------------------------------------------------------
// Checkbox
// ---------------------------------------------------------------------------------------------

@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CheckboxColors? = null,
    interactionSource: MutableInteractionSource? = null
) {
    TriStateCheckbox(
        state = ToggleableState(checked),
        onClick = onCheckedChange?.let { callback -> { callback(!checked) } },
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource
    )
}

@Composable
fun TriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: CheckboxColors? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val gradient = LocalOrityGradient.current
    val idle = MaterialTheme.colorScheme.onSurfaceVariant
    val fill by animateFloatAsState(
        if (state == ToggleableState.Off) 0f else 1f,
        label = "ority_checkbox"
    )
    val alpha = if (enabled) 1f else DISABLED_ALPHA

    val toggle = if (onClick != null) {
        Modifier.triStateToggleable(
            state = state,
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = interactionSource,
            indication = ripple(bounded = false, radius = 24.dp),
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .then(toggle)
            .minimumInteractiveComponentSize()
            .wrapContentSize(Alignment.Center)
            .requiredSize(20.dp)
            .drawBehind {
                val stroke = 2.dp.toPx()
                drawRoundRect(
                    brush = gradient.horizontal(),
                    cornerRadius = CornerRadius(5.dp.toPx()),
                    alpha = fill * alpha
                )
                drawRoundRect(
                    color = idle,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(stroke),
                    alpha = (1f - fill) * alpha
                )
                if (fill > 0f) {
                    val w = size.width
                    val h = size.height
                    val mark = Path().apply {
                        if (state == ToggleableState.Indeterminate) {
                            moveTo(w * 0.27f, h * 0.5f)
                            lineTo(w * 0.73f, h * 0.5f)
                        } else {
                            moveTo(w * 0.24f, h * 0.52f)
                            lineTo(w * 0.43f, h * 0.70f)
                            lineTo(w * 0.77f, h * 0.31f)
                        }
                    }
                    drawPath(
                        path = mark,
                        color = gradient.onGradient,
                        alpha = fill * alpha,
                        style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
    )
}

// ---------------------------------------------------------------------------------------------
// FilterChip
// ---------------------------------------------------------------------------------------------

/**
 * Selection chip: gradient when selected, glass pill (or solid pill) when not.
 * Same parameters as the Material 3 chip; color/elevation/border are ignored.
 */
@Composable
fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = FilterChipDefaults.shape,
    @Suppress("UNUSED_PARAMETER") colors: SelectableChipColors? = null,
    @Suppress("UNUSED_PARAMETER") elevation: SelectableChipElevation? = null,
    @Suppress("UNUSED_PARAMETER") border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val gradient = LocalOrityGradient.current
    val scheme = MaterialTheme.colorScheme

    val surface = if (selected) Modifier.background(gradient.horizontal(), shape)
    else Modifier.orityPill(shape)
    val contentColor = if (selected) gradient.onGradient else scheme.onSurface

    Row(
        modifier = modifier
            .height(36.dp)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(shape)
            .then(surface)
            .toggleable(
                value = selected,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = ripple(),
                onValueChange = { onClick() }
            )
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalTextStyle provides MaterialTheme.typography.labelLarge
        ) {
            leadingIcon?.invoke()
            label()
            trailingIcon?.invoke()
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Secondary (glass) button
// ---------------------------------------------------------------------------------------------

/**
 * Secondary action next to a gradient [Button], for example Cancel.
 * Glass mode: transparent with a thin edge. Normal mode: a solid pill.
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else DISABLED_ALPHA)
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .orityPill(shape)
            .clickable(
                interactionSource = source,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalTextStyle provides MaterialTheme.typography.labelLarge
        ) {
            content()
        }
    }
}
