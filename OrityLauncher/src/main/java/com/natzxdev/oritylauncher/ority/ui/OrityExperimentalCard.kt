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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.ority.ExperimentalModeManager
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.CardPosition
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.SwitchSettingsCard

private val CardShape = 20.dp

/**
 * The "Experimental Mode" card of the game settings: a Liquid Glass settings card whose switch (the
 * launcher's own gradient switch) follows the gradient the user picked. While ON it gets a thin gradient
 * edge, a soft glow and a small TURBO badge. The disclaimer sits under the switch.
 *
 * The value lives in [AllSettings.experimentalMode] and is OFF by default.
 */
@Composable
fun ExperimentalModeCard(modifier: Modifier = Modifier) {
    val gradient = LocalOrityGradient.current
    val enabled = AllSettings.experimentalMode.state
    val glow by animateFloatAsState(
        targetValue = if (enabled) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "experimentalGlow"
    )
    val shape = RoundedCornerShape(CardShape)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .drawBehind {
                if (glow <= 0f) return@drawBehind
                //Soft glow: a few faint, growing outlines of the gradient behind the card
                val steps = listOf(2.dp to 0.16f, 4.dp to 0.10f, 6.dp to 0.05f)
                for ((spread, alpha) in steps) {
                    val grow = spread.toPx()
                    drawRoundRect(
                        brush = Brush.horizontalGradient(gradient.colors.map { it.copy(alpha = alpha * glow) }),
                        topLeft = Offset(-grow, -grow),
                        size = Size(size.width + grow * 2, size.height + grow * 2),
                        cornerRadius = CornerRadius(CardShape.toPx() + grow)
                    )
                }
            }
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(gradient.colors.map { it.copy(alpha = 0.85f * glow) }),
                shape = shape
            )
    ) {
        SwitchSettingsCard(
            unit = AllSettings.experimentalMode,
            //Warm up the selected version right away when the user turns it on
            onCheckedChange = { value ->
                if (value) VersionsManager.currentVersion.value?.let { ExperimentalModeManager.prewarm(it) }
            },
            title = stringResource(R.string.settings_game_experimental_title),
            summary = stringResource(R.string.settings_game_experimental_summary),
            position = CardPosition.Middle,
            outerShape = CardShape,
            innerShape = CardShape,
            trailingIcon = { TurboBadge(visible = enabled) },
            columnLayout = {
                Text(
                    text = stringResource(R.string.settings_game_experimental_disclaimer),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        )
    }
}

/** Small gradient pill that fades in next to the switch while the mode is ON. */
@Composable
private fun RowScope.TurboBadge(visible: Boolean) {
    val gradient = LocalOrityGradient.current
    AnimatedVisibility(visible = visible) {
        Box(
            modifier = Modifier
                .padding(end = 10.dp)
                .clip(RoundedCornerShape(50))
                .background(gradient.horizontal())
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_game_experimental_badge),
                color = gradient.onGradient,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
        }
    }
}
