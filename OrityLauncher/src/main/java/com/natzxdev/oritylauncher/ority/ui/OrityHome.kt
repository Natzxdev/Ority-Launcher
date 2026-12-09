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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.account.Account
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.ui.components.BackgroundCard
import com.natzxdev.oritylauncher.ui.screens.content.elements.PlayerFace

/** One-line account pill (avatar, name, arrow). Tap to switch or add an account. */
@Composable
fun OrityAccountPill(
    account: Account?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackgroundCard(
        modifier = modifier,
        shape = CircleShape,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (account != null) {
                PlayerFace(account = account, avatarSize = 28.dp)
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    modifier = Modifier.padding(4.dp).size(20.dp)
                )
            }
            Text(
                text = account?.username ?: stringResource(R.string.account_add_new_account),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Small "Latest log" button. Opens the full log of the selected version when one exists. */
@Composable
fun OrityLatestLogChip(
    onNavigateToLog: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    //checked on tap only: no polling, no background work
    val logFile = remember(currentVersion) { currentVersion?.let { VersionsManager.getLatestLog(it) } }
    BackgroundCard(
        modifier = modifier,
        shape = CircleShape,
        onClick = {
            logFile?.takeIf { it.exists() }?.absolutePath?.let(onNavigateToLog)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_description_outlined),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.ority_latest_log),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}

/** Round (i) button that opens the About page. */
@Composable
fun OrityInfoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackgroundCard(
        modifier = modifier,
        shape = CircleShape,
        onClick = onClick
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_info_outlined),
            contentDescription = stringResource(R.string.about_launcher_title),
            modifier = Modifier.padding(9.dp).size(20.dp).alpha(0.95f)
        )
    }
}
