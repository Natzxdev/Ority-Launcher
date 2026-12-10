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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient

/** Destinations shown in [OrityRail]. */
enum class OrityDestination { Home, Download, Files, Recordings, Multiplayer, Settings }

/**
 * Ority's side navigation. Replaces the original top-right icon strip with a floating
 * vertical rail on the left edge. The selected destination is filled with the active gradient.
 *
 * @param showTaskIndicator show a spinner entry that opens the task menu
 */
@Composable
fun OrityRail(
    selected: OrityDestination?,
    showTaskIndicator: Boolean,
    modifier: Modifier = Modifier,
    onSelect: (OrityDestination) -> Unit,
    onTaskClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
            .width(56.dp)
            .fillMaxHeight(),
        shape = shape,
        color = orityGlassFill(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        border = orityGlassBorder(),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .orityGlassSheen(shape)
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            //Logo, tap to go home
            Image(
                painter = painterResource(R.drawable.img_launcher),
                contentDescription = stringResource(R.string.generic_main_menu),
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(OrityDestination.Home) },
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RailItem(
                    selected = selected == OrityDestination.Home,
                    icon = painterResource(R.drawable.ic_home_filled),
                    label = stringResource(R.string.generic_main_menu),
                    onClick = { onSelect(OrityDestination.Home) }
                )
                RailItem(
                    selected = selected == OrityDestination.Download,
                    icon = painterResource(R.drawable.ic_download_2_filled),
                    label = stringResource(R.string.generic_download),
                    onClick = { onSelect(OrityDestination.Download) }
                )
                RailItem(
                    selected = selected == OrityDestination.Files,
                    icon = painterResource(R.drawable.ic_folder_outlined),
                    label = stringResource(R.string.page_title_file_manager),
                    onClick = { onSelect(OrityDestination.Files) }
                )
                RailItem(
                    selected = selected == OrityDestination.Recordings,
                    icon = painterResource(R.drawable.ic_videocam_outlined),
                    label = stringResource(R.string.page_title_recordings),
                    onClick = { onSelect(OrityDestination.Recordings) }
                )
                RailItem(
                    selected = selected == OrityDestination.Multiplayer,
                    icon = painterResource(R.drawable.ic_group_filled),
                    label = stringResource(R.string.terracotta),
                    onClick = { onSelect(OrityDestination.Multiplayer) }
                )
            }

            AnimatedVisibility(visible = showTaskIndicator) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onTaskClick),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = LocalOrityGradient.current.primary
                    )
                }
            }

            RailItem(
                selected = selected == OrityDestination.Settings,
                icon = painterResource(R.drawable.ic_settings_filled),
                label = stringResource(R.string.generic_setting),
                onClick = { onSelect(OrityDestination.Settings) }
            )
        }
    }
}

@Composable
private fun RailItem(
    selected: Boolean,
    icon: Painter,
    label: String,
    onClick: () -> Unit
) {
    val gradient = LocalOrityGradient.current
    val shape = RoundedCornerShape(16.dp)
    val tint = if (selected) gradient.onGradient else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .then(if (selected) Modifier.background(gradient.diagonal(), shape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}
