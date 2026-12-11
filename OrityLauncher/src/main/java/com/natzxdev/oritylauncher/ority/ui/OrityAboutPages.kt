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

import com.natzxdev.oritylauncher.ui.theme.DefaultFontScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.natzxdev.oritylauncher.BuildConfig
import com.natzxdev.oritylauncher.BuildKeys
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.ui.components.BackgroundCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Side menu of the About page: app card on top, then Overview / What's new / Libraries / GPL-3.0. */
@Composable
fun OrityAboutMenu(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = listOf(
        R.drawable.ic_info_outlined to R.string.ority_about_tab_overview,
        R.drawable.ic_article_outlined to R.string.ority_about_tab_whats_new,
        R.drawable.ic_extension_outlined to R.string.ority_about_tab_libraries,
        R.drawable.ic_description_outlined to R.string.ority_about_tab_license
    )
    val gradient = LocalOrityGradient.current

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BackgroundCard(shape = MaterialTheme.shapes.extraLarge) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_launcher),
                        contentDescription = null,
                        modifier = Modifier.size(44.dp)
                    )
                    Column {
                        Text(
                            text = BuildKeys.LAUNCHER_NAME,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = stringResource(R.string.about_launcher_version, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.alpha(0.75f),
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.ority_about_unofficial_tag),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.alpha(0.6f),
                    maxLines = 1
                )
            }
        }

        entries.forEachIndexed { index, (icon, label) ->
            val isSelected = index == selected
            val rowModifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .then(
                    if (isSelected) Modifier.background(gradient.horizontal(), CircleShape)
                    else Modifier
                )
                .clickable { onSelect(index) }
                .padding(horizontal = 16.dp, vertical = 12.dp)
            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (isSelected) gradient.onGradient else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(label),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) gradient.onGradient else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

/** "What's new": read from the bundled `ority_changelog.md`, so it works offline. */
@Composable
fun OrityChangelogPage(modifier: Modifier = Modifier) = DefaultFontScope {
    val context = LocalContext.current
    val lines by produceState<List<String>>(emptyList()) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("ority_changelog.md").bufferedReader().use { it.readLines() }
            }.getOrDefault(emptyList()).filter { it.isNotBlank() }
        }
    }
    val title = lines.firstOrNull { it.startsWith("# ") }?.removePrefix("# ")
    val body = lines.filterNot { it.startsWith("# ") }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        BackgroundCard(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(body) { line ->
                    when {
                        line.startsWith("### ") -> Text(
                            text = line.removePrefix("### "),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        line.startsWith("- ") -> Text(
                            text = "\u2022  " + line.removePrefix("- "),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        else -> Text(text = line, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

/** GPL-3.0 text from the bundled raw resource. */
@Composable
fun OrityLicensePage(modifier: Modifier = Modifier) = DefaultFontScope {
    val context = LocalContext.current
    val text by produceState("") {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.resources.openRawResource(R.raw.gpl_3_license).bufferedReader().use { it.readText() }
            }.getOrDefault("")
        }
    }
    BackgroundCard(modifier = modifier, shape = MaterialTheme.shapes.extraLarge) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = text,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}
