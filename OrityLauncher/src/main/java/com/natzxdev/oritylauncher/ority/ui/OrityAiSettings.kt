/*
 * Ority Launcher
 * Copyright (C) 2026 Natzxdev and Ority Team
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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.setting.unit.StringSettingUnit
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.CardPosition
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.SettingsCard
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.SwitchSettingsCard

/**
 * Settings for the AI crash analyzer: on/off, and optionally the user's own API keys
 * (Gemini, then Groq, then Coarena, then FreeModel). Without own keys the Ority proxy is used.
 */
@Composable
fun OrityAiSettingsCards(modifier: Modifier = Modifier) {
    val own = AllSettings.aiUseOwnKeys.state
    SettingsCardColumn(modifier = modifier) {
        SwitchSettingsCard(
            unit = AllSettings.aiCrashEnabled,
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.ority_ai_set_enable),
            summary = stringResource(R.string.ority_ai_set_enable_desc),
            position = CardPosition.Top
        )
        SwitchSettingsCard(
            unit = AllSettings.aiUseOwnKeys,
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(R.string.ority_ai_set_own),
            summary = stringResource(R.string.ority_ai_set_own_desc),
            position = if (own) CardPosition.Middle else CardPosition.Bottom
        )
        if (own) {
            SettingsCard(modifier = Modifier.fillMaxWidth(), position = CardPosition.Bottom) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeyField(AllSettings.aiGeminiKey, stringResource(R.string.ority_ai_key_gemini))
                    KeyField(AllSettings.aiGroqKey, stringResource(R.string.ority_ai_key_groq))
                    KeyField(AllSettings.aiCoarenaKey, stringResource(R.string.ority_ai_key_coarena))
                    KeyField(AllSettings.aiFreemodelKey, stringResource(R.string.ority_ai_key_freemodel))
                }
            }
        }
    }
}

@Composable
private fun KeyField(unit: StringSettingUnit, label: String) {
    var text by remember { mutableStateOf(unit.getValue()) }
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = text,
        onValueChange = {
            text = it.trim()
            unit.save(text)
        },
        singleLine = true,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        visualTransformation = PasswordVisualTransformation()
    )
}
