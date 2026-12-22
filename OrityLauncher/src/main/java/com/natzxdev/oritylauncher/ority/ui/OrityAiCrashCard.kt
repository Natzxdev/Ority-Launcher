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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.crash_analysis.ModAutoInstaller
import com.natzxdev.oritylauncher.game.crash_analysis.ModScanner
import com.natzxdev.oritylauncher.game.crash_analysis.SuggestedMod
import com.natzxdev.oritylauncher.ority.ai.AiAction
import com.natzxdev.oritylauncher.ority.ai.AiActionType
import com.natzxdev.oritylauncher.ority.ai.AiCrashResult
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URLEncoder

sealed interface AiUiState {
    data object Loading : AiUiState
    data class Done(val result: AiCrashResult) : AiUiState
    data class Failed(val reason: String) : AiUiState
}

/** Where an action button should take the user inside the launcher. */
enum class AiTarget { RENDERER, GAME, JAVA }

private sealed interface Step {
    data object Working : Step
    data class Ok(val text: String) : Step
    data class Fail(val text: String) : Step
}

/**
 * AI crash result: cause, fix and one-tap action buttons (install the right mod build,
 * disable a mod, open Renderer / Game / Java settings, ...).
 */
@Composable
fun OrityAiCrashCard(
    state: AiUiState,
    gameHome: String,
    onRetry: () -> Unit,
    onOpenSettings: (AiTarget) -> Unit,
    onDisableExperimental: () -> Unit,
    onRestart: () -> Unit,
    onOpenLink: (String) -> Unit,
    onCopyLog: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val gradient = LocalOrityGradient.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = onSurface.copy(alpha = 0.06f),
        border = orityGlassBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(10.dp).background(gradient.diagonal(), CircleShape))
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.ority_ai_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (state is AiUiState.Done) {
                    Chip(stringResource(R.string.ority_ai_confidence, state.result.confidence))
                }
            }

            when (state) {
                AiUiState.Loading -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OrityProgressRing(progress = -1f, size = 32.dp)
                    Text(
                        text = stringResource(R.string.ority_ai_analyzing),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                is AiUiState.Failed -> {
                    Text(
                        text = stringResource(R.string.ority_ai_failed, state.reason),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton(stringResource(R.string.ority_ai_retry), onClick = onRetry)
                        onCopyLog?.let { PillButton(stringResource(R.string.ority_ai_copy_log), outlined = true, onClick = it) }
                    }
                }

                is AiUiState.Done -> {
                    val r = state.result
                    Text(r.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Labeled(stringResource(R.string.ority_ai_cause), r.cause)
                    if (r.fix.isNotBlank()) Labeled(stringResource(R.string.ority_ai_fix), r.fix)

                    val steps = remember(r) { mutableStateMapOf<AiAction, Step>() }
                    val scope = rememberCoroutineScope()
                    val installed = stringResource(R.string.ority_ai_installed)
                    val installFailed = stringResource(R.string.ority_ai_install_failed)
                    val removedText = stringResource(R.string.ority_ai_removed)

                    r.actions.forEach { action ->
                        val step = steps[action]
                        val name = action.name ?: action.modId.orEmpty()
                        when (action.type) {
                            AiActionType.INSTALL_MOD -> {
                                val search = "https://modrinth.com/mods?q=" + URLEncoder.encode(name, "UTF-8")
                                when (step) {
                                    null, is Step.Fail -> {
                                        if (step is Step.Fail) {
                                            Text(step.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PillButton(stringResource(R.string.ority_ai_install, name)) {
                                                steps[action] = Step.Working
                                                scope.launch {
                                                    val mod = SuggestedMod(
                                                        modId = action.modId.orEmpty(),
                                                        slug = action.modId.orEmpty(),
                                                        displayName = name,
                                                        gameVersion = r.gameVersion,
                                                        loader = r.loader,
                                                        constraint = action.minVersion
                                                            ?.takeIf { Regex("""\d+(\.\d+)+""").matches(it) }
                                                            ?.let { ">=$it" }
                                                    )
                                                    steps[action] = when (val res = ModAutoInstaller.install(mod, gameHome)) {
                                                        is ModAutoInstaller.Result.Success -> Step.Ok(installed.format(res.fileName))
                                                        else -> Step.Fail(installFailed)
                                                    }
                                                }
                                            }
                                            if (step is Step.Fail) {
                                                PillButton(stringResource(R.string.ority_ai_search_modrinth), outlined = true) { onOpenLink(search) }
                                            }
                                        }
                                    }
                                    Step.Working -> Text(stringResource(R.string.ority_ai_installing), style = MaterialTheme.typography.bodySmall)
                                    is Step.Ok -> {
                                        Text(step.text, style = MaterialTheme.typography.bodySmall)
                                        PillButton(stringResource(R.string.ority_ai_restart), onClick = onRestart)
                                    }
                                }
                            }

                            AiActionType.REMOVE_MOD -> when (step) {
                                null -> PillButton(stringResource(R.string.ority_ai_remove, name)) {
                                    steps[action] = Step.Working
                                    scope.launch {
                                        val ok = withContext(Dispatchers.IO) { disableMod(gameHome, action.modId.orEmpty()) }
                                        steps[action] = if (ok) Step.Ok(removedText) else Step.Fail(installFailed)
                                    }
                                }
                                Step.Working -> Text(stringResource(R.string.ority_ai_installing), style = MaterialTheme.typography.bodySmall)
                                is Step.Ok -> {
                                    Text(step.text, style = MaterialTheme.typography.bodySmall)
                                    PillButton(stringResource(R.string.ority_ai_restart), onClick = onRestart)
                                }
                                is Step.Fail -> Text(step.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }

                            AiActionType.OPEN_RENDERER -> PillButton(stringResource(R.string.ority_ai_open_renderer)) { onOpenSettings(AiTarget.RENDERER) }
                            AiActionType.OPEN_GAME_SETTINGS -> PillButton(stringResource(R.string.ority_ai_open_game)) { onOpenSettings(AiTarget.GAME) }
                            AiActionType.OPEN_JAVA -> PillButton(stringResource(R.string.ority_ai_open_java)) { onOpenSettings(AiTarget.JAVA) }
                            AiActionType.DISABLE_EXPERIMENTAL -> PillButton(stringResource(R.string.ority_ai_disable_exp), onClick = onDisableExperimental)
                            AiActionType.RESTART -> PillButton(stringResource(R.string.ority_ai_restart), onClick = onRestart)
                        }
                    }
                    onCopyLog?.let { PillButton(stringResource(R.string.ority_ai_copy_log), outlined = true, onClick = it) }
                    Text(
                        text = stringResource(R.string.ority_ai_disclaimer),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.alpha(0.6f)
                    )
                }
            }
        }
    }
}

/** Moves the mod's jar(s) to mods_backup; nothing is deleted. */
private fun disableMod(gameHome: String, modId: String): Boolean = try {
    val jars = ModScanner.findJarsForMod(gameHome, setOf(modId))
    if (jars.isEmpty()) false else {
        val backup = File(gameHome, "mods_backup").also { it.mkdirs() }
        jars.all { jar ->
            var dest = File(backup, jar.name)
            if (dest.exists()) dest = File(backup, "${System.currentTimeMillis()}_${jar.name}")
            jar.renameTo(dest)
        }
    }
} catch (_: Exception) { false }

@Composable
private fun Labeled(label: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.alpha(0.65f))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Chip(text: String) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) { Text(text, style = MaterialTheme.typography.labelMedium) }
}

@Composable
private fun PillButton(text: String, outlined: Boolean = false, onClick: () -> Unit) {
    val gradient = LocalOrityGradient.current
    val base = Modifier.clip(CircleShape)
    Box(
        modifier = (if (outlined) base.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
        else base.background(gradient.horizontal()))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (outlined) MaterialTheme.colorScheme.onSurface else gradient.onGradient
        )
    }
}
