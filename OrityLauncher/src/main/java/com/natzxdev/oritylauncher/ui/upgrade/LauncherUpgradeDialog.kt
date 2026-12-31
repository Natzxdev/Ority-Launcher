/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Modifications Copyright (C) 2026 Natzxdev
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

package com.natzxdev.oritylauncher.ui.upgrade

import com.natzxdev.oritylauncher.ority.ui.OrityPopupSurface
import com.natzxdev.oritylauncher.ui.theme.DefaultFontScope
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.DialogProperties
import com.natzxdev.oritylauncher.BuildConfig
import com.natzxdev.oritylauncher.ZLApplication
import com.natzxdev.oritylauncher.utils.device.Architecture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import com.natzxdev.oritylauncher.ority.ui.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.ui.components.MarkdownView
import com.natzxdev.oritylauncher.ui.components.defaultMarkdownConfig
import com.iffly.compose.markdown.config.MarkdownRenderConfig
import com.natzxdev.oritylauncher.ui.components.verticalScrollWithBar
import com.natzxdev.oritylauncher.ui.theme.cardColor
import com.natzxdev.oritylauncher.ui.theme.onCardColor
import com.natzxdev.oritylauncher.upgrade.RemoteData
import com.natzxdev.oritylauncher.upgrade.findCurrentBody
import com.natzxdev.oritylauncher.upgrade.getCurrentCouldDrive
import com.natzxdev.oritylauncher.utils.formatDate
import java.util.Locale

@Composable
fun UpgradeDialog(
    data: RemoteData,
    onDismissRequest: () -> Unit,
    onFilesClick: () -> Unit,
    onIgnored: () -> Unit,
    onLinkClick: (String) -> Unit,
    onCloudDriveClick: (RemoteData.CloudDrive) -> Unit
) {
    val body = remember(data) {
        data.findCurrentBody(Locale.getDefault()) ?: data.defaultBody
    }
    val cloudDrive = remember(data) {
        data.getCurrentCouldDrive(Locale.getDefault())
    }

    val context = LocalContext.current
    //download size of the APK that matches this device (falls back to the first APK)
    val sizeText = remember(data) {
        pickApkSizeBytes(data)?.takeIf { it > 0L }?.let { Formatter.formatFileSize(context, it) }
    }
    val onMobileData = remember {
        runCatching {
            val cm = context.getSystemService(ConnectivityManager::class.java)
            val caps = cm.getNetworkCapabilities(cm.activeNetwork)
            caps != null &&
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) &&
                !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        }.getOrDefault(false)
    }
    val maxDialogHeight = (LocalConfiguration.current.screenHeightDp * 0.92f).dp

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        OrityPopupSurface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 560.dp)
                .heightIn(max = maxDialogHeight),
            shape = MaterialTheme.shapes.extraLarge,
            color = cardColor(false),
            contentColor = onCardColor(),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                //header: icon tile + title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_download),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.upgrade_available_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = stringResource(
                        R.string.upgrade_available_summary,
                        data.version,
                        BuildConfig.VERSION_NAME
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (sizeText != null) {
                    Text(
                        text = stringResource(R.string.upgrade_download_size, sizeText),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.alpha(0.75f)
                    )
                }
                if (onMobileData) {
                    Text(
                        text = stringResource(R.string.upgrade_mobile_data_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                //release notes card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    shape = RoundedCornerShape(20.dp),
                    color = onCardColor().copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, onCardColor().copy(alpha = 0.14f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.upgrade_whats_new),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        CompositionLocalProvider(
                            LocalUriHandler provides object : UriHandler {
                                override fun openUri(uri: String) {
                                    onLinkClick(uri)
                                }
                            }
                        ) {
                            DefaultFontScope {
                                MarkdownView(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f, fill = false)
                                        .verticalScrollWithBar(rememberScrollState()),
                                    content = body.markdown,
                                    config = defaultMarkdownConfig(),
                                )
                            }
                        }
                    }
                }

                //按钮
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (cloudDrive == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        FilledTonalButton(
                            onClick = {
                                if (cloudDrive.links.isEmpty()) {
                                    //未配置多网盘链接，使用默认链接（旧版兼容，必定会有）
                                    onLinkClick(cloudDrive.link)
                                } else if (cloudDrive.links.size == 1) {
                                    //只有一个网盘链接，则直接访问链接
                                    onLinkClick(cloudDrive.links[0].link)
                                } else {
                                    onCloudDriveClick(cloudDrive)
                                }
                            }
                        ) {
                            Text(text = stringResource(R.string.upgrade_cloud_drive))
                        }
                        Spacer(Modifier.weight(1f))
                    }

                    FilledTonalButton(
                        onClick = {
                            onIgnored()
                            onDismissRequest()
                        }
                    ) {
                        Text(text = stringResource(R.string.generic_ignore))
                    }

                    Button(
                        onClick = onFilesClick
                    ) {
                        Text(text = stringResource(R.string.upgrade_more))
                    }
                }
            }
        }
    }
}

/** Size of the APK that fits this device, picked by file name; falls back to the first APK. */
private fun pickApkSizeBytes(data: RemoteData): Long? {
    val apks = data.files.filter { it.fileName.endsWith(".apk", ignoreCase = true) }
    if (apks.isEmpty()) return null
    val arch = Architecture.archAsString(ZLApplication.DEVICE_ARCHITECTURE)
    val match = apks.firstOrNull { file ->
        val name = file.fileName.lowercase()
        when (arch) {
            "arm64" -> "arm64" in name
            "arm" -> ("armeabi" in name || "arm" in name) && "arm64" !in name
            "x86_64" -> "x86_64" in name
            "x86" -> "x86" in name && "x86_64" !in name
            else -> false
        }
    }
    return (match ?: apks.first()).size
}
