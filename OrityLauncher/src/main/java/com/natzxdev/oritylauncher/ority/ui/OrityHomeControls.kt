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

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.account.Account
import com.natzxdev.oritylauncher.game.account.AccountsManager
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.ui.screens.content.elements.PlayerFace

/** Dark translucent fill used by the small floating controls on the home screen (readable on any wallpaper). */
private val FloatFill = Color(0x80101418)
private val FloatEdge = BorderStroke(1.dp, Color(0x33FFFFFF))

/**
 * Account pill for the top-left of the home screen: face + name + chevron.
 * Tap to switch account or open account management.
 */
@Composable
fun OrityAccountPill(
    modifier: Modifier = Modifier,
    onManageAccounts: () -> Unit
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val accounts by AccountsManager.accountsFlow.collectAsStateWithLifecycle()
    var open by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            shape = CircleShape,
            color = FloatFill,
            contentColor = Color.White,
            border = FloatEdge,
            onClick = { if (account == null) onManageAccounts() else open = true }
        ) {
            Row(
                modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val current = account
                if (current != null) {
                    PlayerFace(
                        modifier = Modifier.clip(CircleShape),
                        account = current,
                        avatarSize = 30.dp
                    )
                } else {
                    Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = current?.username ?: stringResource(R.string.account_add_new_account),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 2.dp)
                )
                if (current != null) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = MaterialTheme.shapes.large
        ) {
            accounts.forEach { item: Account ->
                DropdownMenuItem(
                    text = { Text(item.username, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { PlayerFace(modifier = Modifier.clip(CircleShape), account = item, avatarSize = 24.dp) },
                    onClick = {
                        AccountsManager.setCurrentAccount(item)
                        open = false
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(R.string.ority_account_manage)) },
                onClick = {
                    open = false
                    onManageAccounts()
                }
            )
        }
    }
}

/** Small "notes icon + Latest log" chip. Opens the latest log of the selected game version. */
@Composable
fun OrityLogChip(
    modifier: Modifier = Modifier,
    onOpenLog: (String) -> Unit
) {
    val context = LocalContext.current
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val noLog = stringResource(R.string.ority_log_empty)

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = FloatFill,
        contentColor = Color.White,
        border = FloatEdge,
        onClick = {
            val file = version?.let { VersionsManager.getLatestLog(it) }
            if (file != null && file.exists()) onOpenLog(file.absolutePath)
            else Toast.makeText(context, noLog, Toast.LENGTH_SHORT).show()
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_assignment_filled),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.ority_log_chip),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}

/** Round icon button for the top-right of the home screen (About). */
@Composable
fun OrityRoundIconButton(
    iconRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = FloatFill,
        contentColor = Color.White,
        border = FloatEdge,
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
