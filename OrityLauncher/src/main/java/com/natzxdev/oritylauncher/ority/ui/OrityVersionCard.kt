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

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.version.installed.Version
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.ui.androidText
import com.natzxdev.oritylauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.natzxdev.oritylauncher.ui.screens.content.elements.VersionItemCallbacks
import com.natzxdev.oritylauncher.utils.logging.Logger
import com.natzxdev.oritylauncher.utils.string.getMessageOrToString
import com.natzxdev.oritylauncher.viewmodel.ErrorViewModel

private const val TAG = "OrityVersionCard"

/**
 * One installed version as a card for the version grid: version info on top, and below it the
 * "active" badge on the left with pin, settings and a more-menu on the right.
 * Tap the card to make it the active version.
 */
@Composable
fun OrityVersionCard(
    version: Version,
    selected: Boolean,
    callbacks: VersionItemCallbacks,
    modifier: Modifier = Modifier
) {
    val gradient = LocalOrityGradient.current
    val shape = RoundedCornerShape(24.dp)
    val onSurface = MaterialTheme.colorScheme.onSurface
    val wash = remember(gradient) {
        Brush.verticalGradient(listOf(gradient.primary.copy(alpha = 0.20f), Color.Transparent))
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = onSurface.copy(alpha = 0.06f),
        contentColor = onSurface,
        border = if (selected) BorderStroke(1.5.dp, gradient.horizontal())
        else BorderStroke(1.dp, onSurface.copy(alpha = 0.10f)),
        onClick = { if (!selected) callbacks.onSelected() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (selected) Modifier.background(wash) else Modifier)
                .padding(start = 14.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CommonVersionInfoLayout(
                modifier = Modifier.fillMaxWidth().padding(end = 6.dp),
                version = version,
                iconSize = 44.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .background(gradient.horizontal())
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.ority_version_active),
                                color = gradient.onGradient,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    modifier = Modifier.size(38.dp),
                    enabled = version.isValid(),
                    onClick = {
                        val currentValue = version.pinnedState
                        runCatching {
                            version.setPinnedAndSave(!currentValue)
                        }.onFailure { e ->
                            Logger.error(TAG, "Failed to save version config!", e)
                            callbacks.submitError(
                                ErrorViewModel.ThrowableMessage(
                                    title = androidText(R.string.versions_config_failed_to_save),
                                    message = androidText(e.getMessageOrToString())
                                )
                            )
                        }.onSuccess {
                            callbacks.onPinned()
                        }
                    }
                ) {
                    Crossfade(targetState = version.pinnedState, label = "VersionPin") { pinned ->
                        Icon(
                            modifier = Modifier.size(20.dp).rotate(45.0f),
                            painter = painterResource(
                                if (pinned) R.drawable.ic_pinned_filled else R.drawable.ic_pinned_outlined
                            ),
                            contentDescription = stringResource(R.string.versions_manage_pin)
                        )
                    }
                }

                IconButton(
                    modifier = Modifier.size(38.dp),
                    enabled = version.isValid(),
                    onClick = callbacks.onSettingsClick
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.ic_o_settings),
                        contentDescription = stringResource(R.string.versions_manage_settings)
                    )
                }

                var menuExpanded by remember { mutableStateOf(false) }
                Box {
                    IconButton(
                        modifier = Modifier.size(38.dp),
                        onClick = { menuExpanded = !menuExpanded }
                    ) {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            painter = painterResource(R.drawable.ic_more_horiz),
                            contentDescription = stringResource(R.string.generic_more)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 3.dp,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        VersionMenuItem(R.string.generic_rename, R.drawable.ic_edit_filled) {
                            callbacks.onRenameClick(); menuExpanded = false
                        }
                        VersionMenuItem(R.string.generic_copy, R.drawable.ic_file_copy_filled) {
                            callbacks.onCopyClick(); menuExpanded = false
                        }
                        VersionMenuItem(R.string.versions_export, R.drawable.ic_folder_zip_filled) {
                            callbacks.onExportClick(); menuExpanded = false
                        }
                        VersionMenuItem(R.string.versions_manage_add_shortcut, R.drawable.ic_add_box_outlined) {
                            callbacks.onAddShortcutClick(); menuExpanded = false
                        }
                        VersionMenuItem(R.string.generic_delete, R.drawable.ic_delete_filled) {
                            callbacks.onDeleteClick(); menuExpanded = false
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VersionMenuItem(
    @androidx.annotation.StringRes text: Int,
    @androidx.annotation.DrawableRes icon: Int,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(text = stringResource(text)) },
        leadingIcon = {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(icon),
                contentDescription = stringResource(text)
            )
        },
        onClick = onClick
    )
}
