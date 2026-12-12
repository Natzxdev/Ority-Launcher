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

import androidx.compose.material3.LocalTextStyle
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    modifier: Modifier = Modifier,
    avatarSize: Dp = 28.dp,
    textSize: TextUnit = 14.sp,
    arrowSize: Dp = 20.dp
) {
    BackgroundCard(
        modifier = modifier,
        shape = CircleShape,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(start = 8.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (account != null) {
                PlayerFace(account = account, avatarSize = avatarSize)
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    modifier = Modifier.padding(4.dp).size(avatarSize * 0.6f)
                )
            }
            Text(
                text = account?.username ?: stringResource(R.string.account_add_new_account),
                style = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, fontSize = textSize),
                maxLines = 1
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                contentDescription = null,
                modifier = Modifier.size(arrowSize)
            )
        }
    }
}

/**
 * "Latest log" button. Opens the full log of the selected version.
 * Always reacts to a tap: without a log yet it says so instead of staying silent.
 */
@Composable
fun OrityLatestLogChip(
    onNavigateToLog: (String) -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 18.dp,
    textSize: TextUnit = 14.sp
) {
    val context = LocalContext.current
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    BackgroundCard(
        modifier = modifier,
        shape = CircleShape,
        onClick = {
            //checked on tap only: no polling, no background work
            val log = currentVersion?.let { VersionsManager.getLatestLog(it) }
            if (log != null && log.exists()) {
                onNavigateToLog(log.absolutePath)
            } else {
                Toast.makeText(context, R.string.ority_no_log_yet, Toast.LENGTH_SHORT).show()
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_description_outlined),
                contentDescription = null,
                modifier = Modifier.size(iconSize)
            )
            Text(
                text = stringResource(R.string.ority_latest_log),
                style = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, fontSize = textSize),
                maxLines = 1
            )
        }
    }
}

/** Round icon button (same look as the About button). */
@Composable
fun OrityRoundButton(
    iconRes: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp
) {
    BackgroundCard(
        modifier = modifier,
        shape = CircleShape,
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/** Round (i) button that opens the About page. */
@Composable
fun OrityInfoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp
) {
    OrityRoundButton(
        iconRes = R.drawable.ic_info_outlined,
        contentDescription = stringResource(R.string.about_launcher_title),
        onClick = onClick,
        modifier = modifier,
        iconSize = iconSize
    )
}
