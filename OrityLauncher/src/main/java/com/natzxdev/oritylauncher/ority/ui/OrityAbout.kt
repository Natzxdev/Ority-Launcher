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

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.BuildConfig
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.CardPosition
import com.natzxdev.oritylauncher.ui.screens.content.settings.layouts.SettingsCard
import com.natzxdev.oritylauncher.ority.OrityLinks
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient

/** Pill button filled with the active Ority gradient. */
@Composable
fun OrityGradientButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val g = LocalOrityGradient.current
    val shape = RoundedCornerShape(50)
    Text(
        text = text,
        color = g.onGradient,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(shape)
            .background(g.horizontal(), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    )
}

/**
 * "About Ority" block shown at the top of the About screen:
 * unofficial notice, license, server promo and donation links.
 */
@Composable
fun OrityAboutSection(
    modifier: Modifier = Modifier,
    openLink: (url: String) -> Unit
) {
    val context = LocalContext.current

    SettingsCard(modifier = modifier, position = CardPosition.Single) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_launcher),
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column {
                    Text(
                        text = stringResource(R.string.ority_about_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}  ·  " + stringResource(R.string.ority_about_author),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = stringResource(R.string.ority_about_license),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Text(
                text = stringResource(R.string.ority_about_unofficial),
                style = MaterialTheme.typography.bodySmall
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = { openLink(OrityLinks.WIKI) }) {
                    Text(stringResource(R.string.ority_wiki))
                }
                OutlinedButton(onClick = { openLink(OrityLinks.SOURCE) }) {
                    Text(stringResource(R.string.ority_source_code))
                }
            }

            HorizontalDivider()

            // Server promo
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.ority_server_title),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = stringResource(R.string.ority_server_text),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = stringResource(R.string.ority_server_ip),
                    style = MaterialTheme.typography.titleMedium,
                    color = LocalOrityGradient.current.primary
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OrityGradientButton(text = stringResource(R.string.ority_server_copy)) {
                    copyServerAddress(context)
                }
                OutlinedButton(onClick = { openLink(OrityLinks.SERVER_WEBSITE) }) {
                    Text(stringResource(R.string.ority_server_website))
                }
            }

            HorizontalDivider()

            // Donation
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.ority_donate_title),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = stringResource(R.string.ority_donate_text),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OrityGradientButton(text = stringResource(R.string.ority_donate_id)) {
                    openLink(OrityLinks.DONATE_ID)
                }
                OrityGradientButton(text = stringResource(R.string.ority_donate_global)) {
                    openLink(OrityLinks.DONATE_GLOBAL)
                }
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}

private fun copyServerAddress(context: Context) {
    runCatching {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Ority server", OrityLinks.SERVER_ADDRESS))
        Toast.makeText(context, OrityLinks.SERVER_ADDRESS, Toast.LENGTH_SHORT).show()
    }
}
