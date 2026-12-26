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

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.ority.ai.JvmAiMode
import com.natzxdev.oritylauncher.ority.ai.JvmAiOutcome
import com.natzxdev.oritylauncher.ority.ai.OrityJvmAi
import com.natzxdev.oritylauncher.ority.ai.OrityJvmLock
import com.natzxdev.oritylauncher.ority.ai.OrityJvmWhitelist
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.components.ScalingActionButton
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.CardPosition
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.SettingsCard
import com.natzxdev.oritylauncher.utils.logging.Logger
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "OrityJvmAiUI"
private const val HOLD_MS = 1000L

private sealed interface JvmStep {
    data object Idle : JvmStep
    data object Loading : JvmStep
    data object Choose : JvmStep
    data class Preview(val plan: OrityJvmWhitelist.Plan) : JvmStep
    data class Message(val outcome: JvmAiOutcome?) : JvmStep
}

private fun hoursLeft(remainingMs: Long): Int = ((remainingMs + 3_599_999L) / 3_600_000L).toInt().coerceAtLeast(1)

/** Settings card with the generate button, for the version that is currently selected. */
@Composable
fun OrityJvmAiCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gradient = LocalOrityGradient.current
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    var step by remember { mutableStateOf<JvmStep>(JvmStep.Idle) }
    var job by remember { mutableStateOf<Job?>(null) }
    val locked = OrityJvmLock.isLocked()

    Column(modifier = modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        SettingsCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .border(1.dp, gradient.horizontal(), RoundedCornerShape(20.dp)),
            //Middle adds no gap of its own, so the gradient edge hugs the card
            position = CardPosition.Middle,
            outerShape = 20.dp,
            innerShape = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.ority_jvmai_title),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = if (version != null) stringResource(R.string.ority_jvmai_summary)
                    else stringResource(R.string.ority_jvmai_no_version),
                    style = MaterialTheme.typography.labelSmall
                )
                //re-read after every generation or lock change
                val remaining = remember(step, locked) { OrityJvmAi.localRemainingMs() }
                if (remaining > 0L) {
                    Text(
                        text = stringResource(R.string.ority_jvmai_cooldown, hoursLeft(remaining)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                ScalingActionButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = version != null && step == JvmStep.Idle,
                    onClick = { step = JvmStep.Choose }
                ) {
                    Text(text = stringResource(R.string.ority_jvmai_generate))
                }
                val code = remember { OrityJvmAi.deviceCode() }
                SelectionContainer {
                    Text(
                        text = stringResource(R.string.ority_jvmai_device_code, code),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (locked) {
            OrityJvmLockedCard(Modifier.fillMaxWidth(), CardPosition.Single)
        } else {
            OrityJvmRestoreCard(Modifier.fillMaxWidth(), CardPosition.Single)
        }
    }

    when (val current = step) {
        JvmStep.Idle -> {}
        JvmStep.Choose -> ModeDialog(
            onCancel = { step = JvmStep.Idle },
            onPick = { mode ->
                val target = version
                if (target == null) {
                    step = JvmStep.Idle
                } else {
                    step = JvmStep.Loading
                    job = scope.launch {
                        step = when (val outcome = OrityJvmAi.generate(context, target, mode)) {
                            is JvmAiOutcome.Success -> JvmStep.Preview(outcome.plan)
                            else -> JvmStep.Message(outcome)
                        }
                    }
                }
            }
        )
        JvmStep.Loading -> {
            val cancel = {
                job?.cancel()
                step = JvmStep.Idle
            }
            OrityDialog(
                onDismissRequest = cancel,
                title = stringResource(R.string.ority_jvmai_title),
                confirmButton = { TextButton(onClick = cancel) { Text(stringResource(R.string.generic_cancel)) } }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OrityRingLoader()
                    Text(stringResource(R.string.ority_jvmai_loading))
                }
            }
        }
        is JvmStep.Preview -> PreviewDialog(
            plan = current.plan,
            onApply = {
                step = try {
                    OrityJvmLock.apply(current.plan)
                    OrityJvmAi.finishRequest()
                    JvmStep.Idle
                } catch (e: Throwable) {
                    Logger.error(TAG, "Failed to save the AI JVM arguments", e)
                    JvmStep.Message(null)
                }
            },
            onCancel = {
                OrityJvmAi.finishRequest()
                step = JvmStep.Idle
            }
        )
        is JvmStep.Message -> {
            val close = { step = JvmStep.Idle }
            OrityDialog(
                onDismissRequest = close,
                title = stringResource(R.string.ority_jvmai_title),
                confirmButton = { ScalingActionButton(onClick = close) { Text(stringResource(R.string.generic_close)) } }
            ) {
                Text(
                    text = when (val outcome = current.outcome) {
                        null -> stringResource(R.string.ority_jvmai_save_failed)
                        is JvmAiOutcome.Cooldown -> stringResource(R.string.ority_jvmai_cooldown, hoursLeft(outcome.remainingMs))
                        JvmAiOutcome.Busy -> stringResource(R.string.ority_jvmai_busy)
                        JvmAiOutcome.TooManyTries -> stringResource(R.string.ority_jvmai_too_many)
                        JvmAiOutcome.InvalidAnswer -> stringResource(R.string.ority_jvmai_invalid)
                        JvmAiOutcome.NotAvailable -> stringResource(R.string.ority_jvmai_unavailable)
                        is JvmAiOutcome.Failed -> stringResource(R.string.ority_jvmai_failed, outcome.reason)
                        is JvmAiOutcome.Success -> ""
                    }
                )
            }
        }
    }
}

@Composable
private fun ModeDialog(onCancel: () -> Unit, onPick: (JvmAiMode) -> Unit) {
    OrityDialog(
        onDismissRequest = onCancel,
        title = stringResource(R.string.ority_jvmai_mode_title),
        confirmButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.generic_cancel)) } }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple(JvmAiMode.SAVER, R.string.ority_jvmai_mode_saver, R.string.ority_jvmai_mode_saver_desc),
                Triple(JvmAiMode.BALANCED, R.string.ority_jvmai_mode_balanced, R.string.ority_jvmai_mode_balanced_desc),
                Triple(JvmAiMode.PERFORMANCE, R.string.ority_jvmai_mode_performance, R.string.ority_jvmai_mode_performance_desc)
            ).forEach { (mode, name, description) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ScalingActionButton(modifier = Modifier.fillMaxWidth(), onClick = { onPick(mode) }) {
                        Text(stringResource(name))
                    }
                    Text(
                        text = stringResource(description),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** The global JVM arguments field, replaced by a note while the AI arguments are locked into it. */
@Composable
fun OrityGlobalJvmArgsCard(modifier: Modifier, position: CardPosition, content: @Composable () -> Unit) {
    if (!OrityJvmLock.isLocked()) {
        content()
        return
    }
    SettingsCard(modifier = modifier, position = position) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier.size(14.dp),
                    painter = painterResource(R.drawable.ic_lock_filled),
                    contentDescription = null
                )
                Text(
                    text = stringResource(R.string.settings_game_jvm_args_title),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Text(
                text = stringResource(R.string.ority_jvmai_global_locked),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun PreviewDialog(
    plan: OrityJvmWhitelist.Plan,
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    val locked = OrityJvmLock.isLocked()
    val current = AllSettings.jvmArgs.state
    OrityDialog(
        onDismissRequest = onCancel,
        title = stringResource(R.string.ority_jvmai_preview_title),
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.generic_cancel)) } },
        confirmButton = {
            //replacing locked AI arguments needs the same deliberate hold as deleting them
            if (locked) {
                HoldButton(text = stringResource(R.string.ority_jvmai_apply_hold), onConfirm = onApply)
            } else {
                ScalingActionButton(onClick = onApply) { Text(stringResource(R.string.ority_jvmai_apply)) }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.ority_jvmai_preview_note), style = MaterialTheme.typography.labelSmall)
            if (plan.heapMb > 0) {
                ArgRow(
                    flag = "-Xms${plan.heapMb}M -Xmx${plan.heapMb}M",
                    reason = plan.heapReason + "\n" + stringResource(R.string.ority_jvmai_heap_note)
                )
            }
            plan.args.forEach { arg ->
                ArgRow(arg.flag, arg.reason.ifBlank { stringResource(R.string.ority_jvmai_reason_default) })
            }
            if (current.isNotBlank()) {
                Text(
                    text = stringResource(R.string.ority_jvmai_replaces, current),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ArgRow(flag: String, reason: String) {
    Column {
        Text(text = flag, style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
        Text(
            text = reason.trim(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private enum class Ask { NONE, DELETE, RESTORE, FAILED }

/** Read-only view of locked AI arguments with the only button that can change them. */
@Composable
fun OrityJvmLockedCard(modifier: Modifier, position: CardPosition) {
    val gradient = LocalOrityGradient.current
    var ask by remember { mutableStateOf(Ask.NONE) }

    fun run(action: () -> Unit) {
        ask = try {
            action()
            Ask.NONE
        } catch (e: Throwable) {
            Logger.error(TAG, "Failed to change the AI JVM arguments", e)
            Ask.FAILED
        }
    }

    SettingsCard(modifier = modifier.oritySoftEnter(), position = position) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_game_jvm_args_title),
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(gradient.horizontal())
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier.size(12.dp),
                    painter = painterResource(R.drawable.ic_lock_filled),
                    contentDescription = null,
                    tint = gradient.onGradient
                )
                Text(
                    text = stringResource(R.string.ority_jvmai_title),
                    color = gradient.onGradient,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = AllSettings.jvmArgs.state,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace
            )
            ScalingActionButton(onClick = { ask = Ask.DELETE }) {
                Text(stringResource(R.string.ority_jvmai_manage))
            }
        }
    }

    when (ask) {
        Ask.NONE, Ask.RESTORE -> {}
        Ask.DELETE -> {
            val cancel = { ask = Ask.NONE }
            val focus = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
            OrityDialog(
                modifier = Modifier.oritySoftEnter(),
                onDismissRequest = cancel,
                title = stringResource(R.string.ority_jvmai_manage),
                dismissButton = {
                    HoldButton(
                        text = stringResource(R.string.ority_jvmai_delete_hold),
                        onConfirm = { run { OrityJvmLock.delete() } }
                    )
                },
                confirmButton = {
                    ScalingActionButton(
                        modifier = Modifier.focusRequester(focus).focusable(),
                        onClick = cancel
                    ) {
                        Text(stringResource(R.string.generic_cancel))
                    }
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.ority_jvmai_delete_message))
                    //kept apart from Delete on purpose
                    TextButton(onClick = { run { OrityJvmLock.unlock() } }) {
                        Text(stringResource(R.string.ority_jvmai_edit_manual))
                    }
                }
            }
        }
        Ask.FAILED -> FailedDialog { ask = Ask.NONE }
    }
}

/** Shown after "edit manually": brings the backed up AI arguments back after a confirmation. */
@Composable
fun OrityJvmRestoreCard(modifier: Modifier, position: CardPosition) {
    if (!OrityJvmLock.hasBackup()) return
    var ask by remember { mutableStateOf(Ask.NONE) }

    SettingsCard(
        modifier = modifier,
        position = position,
        title = stringResource(R.string.ority_jvmai_restore),
        summary = AllSettings.aiJvmArgs.state,
        onClick = { ask = Ask.RESTORE }
    )

    when (ask) {
        Ask.NONE, Ask.DELETE -> {}
        Ask.RESTORE -> {
            val cancel = { ask = Ask.NONE }
            OrityDialog(
                onDismissRequest = cancel,
                title = stringResource(R.string.ority_jvmai_restore),
                dismissButton = { TextButton(onClick = cancel) { Text(stringResource(R.string.generic_cancel)) } },
                confirmButton = {
                    ScalingActionButton(
                        onClick = {
                            ask = try {
                                OrityJvmLock.restore()
                                Ask.NONE
                            } catch (e: Throwable) {
                                Logger.error(TAG, "Failed to restore the AI JVM arguments", e)
                                Ask.FAILED
                            }
                        }
                    ) {
                        Text(stringResource(R.string.generic_confirm))
                    }
                }
            ) {
                Text(stringResource(R.string.ority_jvmai_restore_message))
            }
        }
        Ask.FAILED -> FailedDialog { ask = Ask.NONE }
    }
}

@Composable
private fun FailedDialog(onClose: () -> Unit) {
    OrityDialog(
        onDismissRequest = onClose,
        title = stringResource(R.string.ority_jvmai_title),
        confirmButton = { ScalingActionButton(onClick = onClose) { Text(stringResource(R.string.generic_close)) } }
    ) {
        Text(stringResource(R.string.ority_jvmai_save_failed))
    }
}

/** Destructive button: it only fires after being held for about a second, the fill shows progress. */
@Composable
private fun HoldButton(text: String, onConfirm: () -> Unit) {
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    val confirm by rememberUpdatedState(onConfirm)
    val color = MaterialTheme.colorScheme.error
    val shape = RoundedCornerShape(50)

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .border(1.dp, color, shape)
            .drawBehind {
                drawRect(color.copy(alpha = 0.35f), size = Size(size.width * progress.value, size.height))
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        val hold = scope.launch {
                            launch { progress.animateTo(1f, tween(HOLD_MS.toInt(), easing = LinearEasing)) }
                            //a real delay, so turning system animations off does not make it instant
                            delay(HOLD_MS)
                            confirm()
                        }
                        tryAwaitRelease()
                        hold.cancel()
                        scope.launch { progress.snapTo(0f) }
                    }
                )
            }
            .semantics {
                role = Role.Button
                onClick(label = text) {
                    confirm()
                    true
                }
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = color, style = MaterialTheme.typography.labelLarge)
    }
}
