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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.natzxdev.colorpicker.rememberColorPickerController
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.ui.components.ColorPickerDialog
import kotlin.math.roundToInt
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.CardPosition
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.SettingsCard
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.natzxdev.oritylauncher.ui.theme.ColorThemeType
import com.natzxdev.oritylauncher.ority.theme.OrityGradientPreset
import com.natzxdev.oritylauncher.ority.theme.decodeCustomGradient
import com.natzxdev.oritylauncher.ority.theme.encodeCustomGradient
import com.natzxdev.oritylauncher.ority.theme.parseHexColor
import com.natzxdev.oritylauncher.ority.theme.resolveOrityGradient
import com.natzxdev.oritylauncher.ority.theme.toHex

@Composable
private fun presetName(p: OrityGradientPreset): String = stringResource(
    when (p) {
        OrityGradientPreset.BLUE -> R.string.ority_gradient_blue
        OrityGradientPreset.PINK -> R.string.ority_gradient_pink
        OrityGradientPreset.PURPLE -> R.string.ority_gradient_purple
        OrityGradientPreset.GREEN -> R.string.ority_gradient_green
        OrityGradientPreset.YELLOW -> R.string.ority_gradient_yellow
        OrityGradientPreset.CUSTOM -> R.string.generic_custom
    }
)

/**
 * Settings cards for Ority's appearance: gradient theme picker and liquid glass switch.
 * Meant to sit in the middle of the launcher "appearance" settings group.
 */
@Composable
fun OrityAppearanceCards(modifier: Modifier = Modifier, position: CardPosition = CardPosition.Middle) {
    val selected = AllSettings.orityGradientPreset.state
    val customRaw = AllSettings.orityGradientCustom.state

    SettingsCard(
        modifier = modifier,
        position = position
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.ority_gradient_title),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = stringResource(R.string.ority_gradient_summary),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OrityGradientPreset.entries.forEach { preset ->
                    val g = resolveOrityGradient(preset, customRaw)
                    val isSelected = preset == selected
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                AllSettings.orityGradientPreset.save(preset)
                                //Picking a gradient also activates the Ority gradient theme
                                AllSettings.launcherColorTheme.save(ColorThemeType.ORITY)
                            }
                            .padding(4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(g.colors))
                                .border(
                                    BorderStroke(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    CircleShape
                                )
                        ) {}
                        Text(
                            text = presetName(preset),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            if (selected == OrityGradientPreset.CUSTOM) {
                Spacer(Modifier.height(10.dp))
                CustomGradientEditor(customRaw)
            }
        }
    }

    SwitchSettingsCard(
        modifier = modifier,
        position = CardPosition.Middle,
        unit = AllSettings.orityLiquidGlass,
        title = stringResource(R.string.ority_glass_title),
        summary = stringResource(R.string.ority_glass_summary)
    )
}

@Composable
private fun CustomGradientEditor(storedRaw: String) {
    val initial = remember { decodeCustomGradient(storedRaw).map { it.toHex() } }
    val texts = remember { mutableStateOf(initial) }
    //index of the stop whose color picker is open (-1 = none)
    var pickerIndex by remember { mutableIntStateOf(-1) }

    fun commit(updated: List<String>) {
        texts.value = updated
        val colors = updated.map { parseHexColor(it) }
        //Only persist when all three stops are valid colors
        if (colors.all { it != null }) {
            AllSettings.orityGradientCustom.save(encodeCustomGradient(colors.filterNotNull()))
        }
    }

    if (pickerIndex >= 0) {
        val start = parseHexColor(texts.value[pickerIndex]) ?: androidx.compose.ui.graphics.Color.White
        val controller = rememberColorPickerController(initialColor = start)
        ColorPickerDialog(
            colorController = controller,
            showAlpha = false,
            onCancel = { pickerIndex = -1 },
            onConfirm = { color ->
                val hex = "#%02X%02X%02X".format(
                    (color.red * 255).roundToInt(),
                    (color.green * 255).roundToInt(),
                    (color.blue * 255).roundToInt()
                )
                commit(texts.value.toMutableList().also { it[pickerIndex] = hex })
                pickerIndex = -1
            }
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        texts.value.forEachIndexed { index, value ->
            val parsed = parseHexColor(value)
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = value,
                onValueChange = { input ->
                    commit(texts.value.toMutableList().also { it[index] = input.take(7) })
                },
                isError = parsed == null,
                singleLine = true,
                label = { Text("#${index + 1}") },
                leadingIcon = if (parsed != null) {
                    {
                        Row(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(parsed)
                                .clickable { pickerIndex = index }
                        ) {}
                    }
                } else null
            )
        }
    }
}
