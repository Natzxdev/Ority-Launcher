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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.utils.platform.bytesToMB
import com.natzxdev.oritylauncher.utils.platform.getTotalMemory
import com.natzxdev.oritylauncher.utils.platform.getUsedMemory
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
    var totalMb by remember { mutableDoubleStateOf(0.0) }
    var usedMb by remember { mutableDoubleStateOf(0.0) }
    LaunchedEffect(Unit) {
        while (true) {
            //system service call, keep it off the main thread
            val (total, used) = withContext(Dispatchers.Default) {
                getTotalMemory(context).bytesToMB() to getUsedMemory(context).bytesToMB()
            }
            totalMb = total
            usedMb = used
            delay(1000L)
        }
    }
    val ratio by animateFloatAsState(
        targetValue = if (totalMb > 0) (usedMb / totalMb).toFloat().coerceIn(0f, 1f) else 0f,
        label = "ority_hud_memory"
    )
    val gradient = LocalOrityGradient.current
    val barBrush = if (ratio > 0.88f) {
        androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(HudOk, HudBad))
    } else {
        gradient.horizontal()
    }

    fun format(mb: Double): String =
        if (totalMb >= 1024) "%.1f".format(mb / 1024.0) else "%d".format(mb.toInt())
    val unit = if (totalMb >= 1024) "GB" else "MB"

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
                text = "${format(usedMb)}/${format(totalMb)} $unit",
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
                    .fillMaxWidth(ratio)
                    .background(barBrush, CircleShape)
            )
        }
    }
}
