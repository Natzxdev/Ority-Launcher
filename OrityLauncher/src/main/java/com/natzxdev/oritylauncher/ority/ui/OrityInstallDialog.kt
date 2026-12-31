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

import com.natzxdev.oritylauncher.ui.theme.OrityPaneTheme
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.coroutine.TaskStage
import com.natzxdev.oritylauncher.coroutine.TitledTask
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.ui.AndroidStringText
import com.natzxdev.oritylauncher.utils.file.formatFileSize

/**
 * Install dialog as a timeline: a gradient header with the overall progress, then one node per step on a
 * vertical rail. Finished steps become filled gradient checks, the running step grows into a progress ring
 * with its message and speed, waiting steps are hollow dots.
 */
@Composable
fun OrityInstallDialog(
    title: String,
    tasks: List<TitledTask>,
    onCancel: () -> Unit,
    onMinimize: (() -> Unit)? = null
) = OrityPaneTheme {
    val gradient = LocalOrityGradient.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    val stages = tasks.map { it.task.stage.collectAsStateWithLifecycle().value }
    val done = stages.count { it == TaskStage.COMPLETED }
    val overall = if (tasks.isEmpty()) 0f else done.toFloat() / tasks.size

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnClickOutside = false)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
            OrityPopupSurface(
                modifier = Modifier
                    .padding(6.dp)
                    .heightIn(max = maxHeight - 12.dp),
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                contentColor = onSurface,
                border = orityGlassBorder(),
                shadowElevation = 8.dp
            ) {
                Column {
                    //header: title, counter and the overall bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                modifier = Modifier.weight(1f),
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(onSurface.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text("$done / ${tasks.size}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(onSurface.copy(alpha = 0.12f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(overall.coerceIn(0.02f, 1f))
                                    .height(5.dp)
                                    .background(gradient.horizontal(), CircleShape)
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 22.dp, vertical = 4.dp)
                    ) {
                        items(tasks.size) { index ->
                            TimelineStep(task = tasks[index], last = index == tasks.lastIndex)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (onMinimize != null) {
                            DialogPill(
                                modifier = Modifier.weight(1f),
                                text = stringResource(R.string.generic_minimize),
                                outlined = true,
                                onClick = onMinimize
                            )
                        }
                        DialogPill(
                            modifier = Modifier.weight(1f),
                            text = stringResource(R.string.generic_cancel),
                            outlined = onMinimize == null,
                            onClick = onCancel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogPill(modifier: Modifier, text: String, outlined: Boolean, onClick: () -> Unit) {
    val gradient = LocalOrityGradient.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .clip(CircleShape)
            .then(if (outlined) Modifier.background(onSurface.copy(alpha = 0.10f)) else Modifier.background(gradient.horizontal()))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (outlined) onSurface else gradient.onGradient,
            maxLines = 1
        )
    }
}

@Composable
private fun TimelineStep(task: TitledTask, last: Boolean) {
    val gradient = LocalOrityGradient.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    val stage by task.task.stage.collectAsStateWithLifecycle()
    val progress by task.task.progress.collectAsStateWithLifecycle()
    val message by task.task.message.collectAsStateWithLifecycle()
    val rate by task.task.rateBytesPerSec.collectAsStateWithLifecycle()
    val running = stage == TaskStage.RUNNING

    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        //rail: node + connector
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
            Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                when (stage) {
                    TaskStage.COMPLETED -> Box(
                        modifier = Modifier.size(24.dp).background(gradient.diagonal(), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            modifier = Modifier.size(14.dp),
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = gradient.onGradient
                        )
                    }
                    TaskStage.RUNNING -> OrityProgressRing(progress = progress, size = 32.dp)
                    TaskStage.PREPARING -> Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(Color.Transparent, CircleShape)
                            .background(onSurface.copy(alpha = 0.22f), CircleShape)
                    )
                }
            }
            if (!last) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(
                            if (stage == TaskStage.COMPLETED) gradient.vertical()
                            else androidx.compose.ui.graphics.SolidColor(onSurface.copy(alpha = 0.15f))
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 14.dp, top = 5.dp)
                .alpha(if (stage == TaskStage.PREPARING) 0.55f else 1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AndroidStringText(
                text = task.title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (running) FontWeight.Bold else FontWeight.Medium
                )
            )
            if (running) {
                message?.let {
                    AndroidStringText(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.alpha(0.8f)
                    )
                }
                rate?.let { bytes ->
                    val text = remember(bytes) { "${formatFileSize(bytes)}/s" }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(onSurface.copy(alpha = 0.10f))
                            .padding(horizontal = 8.dp, vertical = 1.dp)
                    ) { Text(text, style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
    }
}
