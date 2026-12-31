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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.utils.platform.bytesToMB
import com.natzxdev.oritylauncher.utils.platform.getFreeMemory
import com.natzxdev.oritylauncher.utils.platform.getTotalMemory
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val HudGood = Color(0xFF4ADE80)
private val HudOk = Color(0xFFFBBF24)
private val HudBad = Color(0xFFF87171)

/** In-game FPS readout: a status dot, the number and a small label. */
@Composable
fun OrityHudFps(
    fps: Int,
    modifier: Modifier = Modifier
) {
    val dot = when {
        fps >= 50 -> HudGood
        fps >= 30 -> HudOk
        else -> HudBad
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(7.dp).background(dot, CircleShape))
        Text(
            text = fps.toString(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "FPS",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
            modifier = Modifier.alpha(0.7f)
        )
    }
}

/** In-game RAM readout: label, used / total and a slim gradient bar. Refreshes once per second. */
@Composable
fun OrityHudMemory(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    //Only what is visible is kept as state: a reading that changes neither the text nor the bar redraws nothing
    var label by remember { mutableStateOf("") }
    var barTarget by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        //the device's total never changes, so it is asked for once
        val total = withContext(Dispatchers.Default) { getTotalMemory(context).bytesToMB() }
        while (true) {
            //system service call, keep it off the main thread
            val used = total - withContext(Dispatchers.Default) { getFreeMemory(context).bytesToMB() }
            fun format(mb: Double): String =
                if (total >= 1024) "%.1f".format(mb / 1024.0) else "%d".format(mb.toInt())
            val unit = if (total >= 1024) "GB" else "MB"
            label = "${format(used)}/${format(total)} $unit"
            //steps of 1/224 of the 112 dp bar = half a dp
            barTarget = if (total > 0) ((used / total).toFloat().coerceIn(0f, 1f) * 224).roundToInt() / 224f else 0f
            delay(1000L)
        }
    }
    //read at layout time only: the bar's animation no longer recomposes the readout every frame
    val ratio = animateFloatAsState(
        targetValue = barTarget,
        label = "ority_hud_memory"
    )
    val gradient = LocalOrityGradient.current
    val nearlyFull by remember { derivedStateOf { ratio.value > 0.88f } }
    val barBrush = if (nearlyFull) {
        androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(HudOk, HudBad))
    } else {
        gradient.horizontal()
    }

    Column(
        modifier = modifier.width(112.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RAM",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                modifier = Modifier.alpha(0.7f)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .layout { measurable, constraints ->
                        val width = (constraints.maxWidth * ratio.value).roundToInt()
                            .coerceIn(constraints.minWidth, constraints.maxWidth)
                        val bar = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                        layout(bar.width, bar.height) { bar.place(0, 0) }
                    }
                    .background(barBrush, CircleShape)
            )
        }
    }
}
