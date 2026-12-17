/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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

package com.natzxdev.oritylauncher.ui.screens.game.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.setting.enums.RecorderAudio
import com.natzxdev.oritylauncher.setting.enums.RecorderFps
import com.natzxdev.oritylauncher.setting.enums.RecorderQuality
import com.natzxdev.oritylauncher.setting.enums.RecorderResolution

/**
 * Dialog pilihan sebelum merekam: resolusi, FPS, kualitas, dan audio.
 * Pilihan disimpan ke pengaturan perekam saat "Mulai merekam" ditekan.
 */
@Composable
fun RecorderOptionsDialog(
    onStart: () -> Unit,
    onDismiss: () -> Unit
) {
    var resolution by remember { mutableStateOf(AllSettings.recorderResolution.getValue()) }
    var fps by remember { mutableStateOf(AllSettings.recorderFps.getValue()) }
    var quality by remember { mutableStateOf(AllSettings.recorderQuality.getValue()) }
    var audio by remember { mutableStateOf(AllSettings.recorderAudio.getValue()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.game_menu_option_screen_recorder),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OptionGroup(stringResource(R.string.settings_game_recorder_resolution_title)) {
                    RecorderResolution.entries.forEach { item ->
                        FilterChip(
                            selected = resolution == item,
                            onClick = { resolution = item },
                            label = {
                                Text(
                                    if (item == RecorderResolution.NATIVE)
                                        stringResource(R.string.settings_game_recorder_resolution_native)
                                    else "${item.height}p"
                                )
                            }
                        )
                    }
                }
                OptionGroup(stringResource(R.string.settings_game_recorder_fps_title)) {
                    RecorderFps.entries.forEach { item ->
                        FilterChip(
                            selected = fps == item,
                            onClick = { fps = item },
                            label = { Text("${item.fps} FPS") }
                        )
                    }
                }
                OptionGroup(stringResource(R.string.settings_game_recorder_quality_title)) {
                    RecorderQuality.entries.forEach { item ->
                        FilterChip(
                            selected = quality == item,
                            onClick = { quality = item },
                            label = {
                                Text(
                                    stringResource(
                                        when (item) {
                                            RecorderQuality.LOW -> R.string.settings_game_recorder_quality_low
                                            RecorderQuality.MEDIUM -> R.string.settings_game_recorder_quality_medium
                                            RecorderQuality.HIGH -> R.string.settings_game_recorder_quality_high
                                        }
                                    )
                                )
                            }
                        )
                    }
                }
                OptionGroup(stringResource(R.string.settings_game_recorder_audio_title)) {
                    RecorderAudio.entries.forEach { item ->
                        FilterChip(
                            selected = audio == item,
                            onClick = { audio = item },
                            label = {
                                Text(
                                    stringResource(
                                        when (item) {
                                            RecorderAudio.OFF -> R.string.settings_game_recorder_audio_off
                                            RecorderAudio.MIC -> R.string.settings_game_recorder_audio_mic
                                            RecorderAudio.GAME -> R.string.settings_game_recorder_audio_game
                                        }
                                    )
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    AllSettings.recorderResolution.save(resolution)
                    AllSettings.recorderFps.save(fps)
                    AllSettings.recorderQuality.save(quality)
                    AllSettings.recorderAudio.save(audio)
                    onStart()
                }
            ) {
                Text(stringResource(R.string.recorder_options_start))
            }
        },
        dismissButton = {
            FilledTonalButton(onClick = onDismiss) {
                Text(stringResource(R.string.generic_cancel))
            }
        }
    )
}

@Composable
private fun OptionGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            content()
        }
    }
}
