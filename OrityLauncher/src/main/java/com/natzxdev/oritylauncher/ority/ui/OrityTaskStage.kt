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

import androidx.compose.runtime.remember
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.coroutine.Task
import com.natzxdev.oritylauncher.coroutine.TaskSystem
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.ui.AndroidStringText
import com.natzxdev.oritylauncher.utils.file.formatFileSize
import kotlin.math.cos
import kotlin.math.sin

/**
 * Task dock: a slim floating glass column. Every task is a gradient progress ring with
 * the percentage in the middle, the message beside it and the speed as a small chip.
 */
@Composable
fun OrityTaskDock(
    tasks: List<Task>,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = LocalOrityGradient.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        contentColor = onSurface,
        border = orityGlassBorder()
    ) {
        Column {
            //header: gradient dot, title, counter, collapse
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCollapse)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(gradient.diagonal(), CircleShape)
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.main_task_menu),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(onSurface.copy(alpha = 0.12f))
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    Text(text = tasks.size.toString(), style = MaterialTheme.typography.labelMedium)
                }
                Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(R.drawable.ic_arrow_left_rounded),
                    contentDescription = stringResource(R.string.generic_collapse)
                )
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(onSurface.copy(alpha = 0.10f))
            )
            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = tasks, key = { it.id }) { task ->
                    val progress by task.progress.collectAsStateWithLifecycle()
                    val message by task.message.collectAsStateWithLifecycle()
                    val rate by task.rateBytesPerSec.collectAsStateWithLifecycle()
                    OrityTaskRow(
                        progress = progress,
                        message = message,
                        rateBytesPerSec = rate,
                        onCancel = { TaskSystem.cancelTask(task.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrityTaskRow(
    progress: Float,
    message: com.natzxdev.oritylauncher.ui.AndroidStringText?,
    rateBytesPerSec: Long?,
    onCancel: () -> Unit
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(onSurface.copy(alpha = 0.06f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OrityProgressRing(progress = progress, size = 46.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            message?.let {
                AndroidStringText(
                    text = it,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            rateBytesPerSec?.let { bytes ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(onSurface.copy(alpha = 0.10f))
                        .padding(horizontal = 8.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "${formatFileSize(bytes)}/s",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(onSurface.copy(alpha = 0.10f))
                .clickable(onClick = onCancel),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(14.dp),
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.generic_cancel)
            )
        }
    }
}

/** Gradient ring; a negative [progress] means indeterminate, then a short arc keeps orbiting. */
@Composable
fun OrityProgressRing(progress: Float, size: Dp, modifier: Modifier = Modifier) {
    val gradient = LocalOrityGradient.current
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val spin by rememberInfiniteTransition(label = "ring").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "spin"
    )
    val smooth by animateFloatAsState(
        targetValue = progress.coerceAtLeast(0f),
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "progress"
    )
    val indeterminate = progress < 0f
    //built once per theme instead of once per frame
    val brush = remember(gradient) { Brush.sweepGradient(gradient.colors + gradient.colors.first()) }
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = this.size.minDimension * 0.11f, cap = StrokeCap.Round)
            val inset = stroke.width / 2f
            val arcSize = Size(this.size.width - stroke.width, this.size.height - stroke.width)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = stroke)
            if (indeterminate) {
                drawArc(brush, spin - 90f, 100f, false, Offset(inset, inset), arcSize, style = stroke)
            } else {
                drawArc(brush, -90f, 360f * smooth, false, Offset(inset, inset), arcSize, style = stroke)
            }
        }
        if (!indeterminate) {
            Text(
                text = "${(smooth * 100).toInt()}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Launch stage: no card. A logo ring with three orbiting dots, a breathing glow behind it,
 * a gliding gradient line and the version as two pills.
 */
@Composable
fun OrityLaunchStage(
    title: String,
    versionName: String,
    versionInfo: String?,
    extraLine: String?,
    modifier: Modifier = Modifier
) {
    val gradient = LocalOrityGradient.current
    val inf = rememberInfiniteTransition(label = "stage")
    val orbit by inf.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit"
    )
    val breath by inf.animateFloat(
        initialValue = 0.85f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val glide by inf.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glide"
    )
    val onSurface = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
            //breathing glow
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .graphicsLayer {
                        scaleX = breath
                        scaleY = breath
                    }
                    .alpha(0.35f)
                    .background(
                        Brush.radialGradient(listOf(gradient.mid, Color.Transparent)),
                        CircleShape
                    )
            )
            //three dots on one orbit, spaced evenly
            Canvas(modifier = Modifier.size(120.dp)) {
                val r = size.minDimension / 2f - 6.dp.toPx()
                for (i in 0 until 3) {
                    val a = Math.toRadians((orbit + i * 120f).toDouble())
                    val c = Offset(
                        center.x + r * cos(a).toFloat(),
                        center.y + r * sin(a).toFloat()
                    )
                    val color = gradient.colors[i % gradient.colors.size]
                    drawCircle(color.copy(alpha = 0.25f), 9.dp.toPx(), c)
                    drawCircle(color, 5.dp.toPx(), c)
                }
            }
            OrityRingLoader(size = 52.dp)
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        //gliding gradient segment on a hairline
        Box(
            modifier = Modifier
                .width(220.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset((220f * 0.6f * glide).dp.roundToPx(), 0) }
                    .width((220f * 0.4f).dp)
                    .height(3.dp)
                    .background(gradient.horizontal(), CircleShape)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StagePill(versionName)
            versionInfo?.let { StagePill(it) }
        }
        extraLine?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun StagePill(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.10f))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
