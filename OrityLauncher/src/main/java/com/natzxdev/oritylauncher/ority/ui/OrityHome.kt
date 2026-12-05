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

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.components.BackgroundCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile

private const val LOG_TAIL_BYTES = 64 * 1024
private const val LOG_MAX_LINES = 300
private const val LOG_POLL_MS = 2000L

/** Reads the last [maxLines] lines of [file] without loading the whole file. */
private fun readTail(file: File, maxBytes: Int, maxLines: Int): List<String> = runCatching {
    RandomAccessFile(file, "r").use { raf ->
        val len = raf.length()
        val start = (len - maxBytes).coerceAtLeast(0L)
        raf.seek(start)
        val buf = ByteArray((len - start).toInt())
        raf.readFully(buf)
        val lines = String(buf, Charsets.UTF_8).lines().let { if (start > 0) it.drop(1) else it }
        lines.dropLastWhile { it.isEmpty() }.takeLast(maxLines)
    }
}.getOrDefault(emptyList())

/**
 * Latest game log, newest line at the bottom. Re-reads the file only when it changes
 * (checked every [LOG_POLL_MS] ms while visible). Tap to open the full log.
 */
@Composable
fun OrityGameLogCard(
    modifier: Modifier = Modifier,
    onNavigateToLog: (String) -> Unit
) {
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val logFile = remember(currentVersion) { currentVersion?.let { VersionsManager.getLatestLog(it) } }
    var lines by remember { mutableStateOf(emptyList<String>()) }

    LaunchedEffect(logFile) {
        var lastLen = -1L
        var lastMod = -1L
        while (isActive) {
            val f = logFile
            if (f != null && f.exists()) {
                val len = f.length()
                val mod = f.lastModified()
                if (len != lastLen || mod != lastMod) {
                    lastLen = len
                    lastMod = mod
                    lines = withContext(Dispatchers.IO) { readTail(f, LOG_TAIL_BYTES, LOG_MAX_LINES) }
                }
            } else if (lines.isNotEmpty()) {
                lines = emptyList()
                lastLen = -1L
                lastMod = -1L
            }
            delay(LOG_POLL_MS)
        }
    }

    val listState = rememberLazyListState()
    var prevSize by remember { mutableIntStateOf(0) }
    LaunchedEffect(lines) {
        val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        //follow new lines only when the user is already at the bottom
        if (lines.isNotEmpty() && (prevSize == 0 || last >= prevSize - 2)) {
            listState.scrollToItem(lines.lastIndex)
        }
        prevSize = lines.size
    }

    val canOpen = logFile?.exists() == true
    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        onClick = { logFile?.absolutePath?.let(onNavigateToLog) },
        enabled = canOpen
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Text(
                text = stringResource(R.string.ority_log_title),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
            if (lines.isEmpty()) {
                Text(
                    text = stringResource(R.string.ority_log_empty),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 6.dp).alpha(0.65f)
                )
            } else {
                val errorColor = MaterialTheme.colorScheme.error
                val warnColor = MaterialTheme.colorScheme.tertiary
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 6.dp)
                ) {
                    itemsIndexed(lines) { _, line ->
                        Text(
                            text = line,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = when {
                                "/ERROR]" in line || "Exception" in line -> errorColor
                                "/WARN]" in line -> warnColor
                                else -> Color.Unspecified
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun decodeScaled(file: File, maxEdge: Int): ImageBitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxEdge || bounds.outHeight / (sample * 2) >= maxEdge) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
}.getOrNull()

/** Copies the picked image into app storage (a content Uri can lose access later). */
private suspend fun importHomeImage(context: Context, uri: Uri) {
    withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "ority").apply { mkdirs() }
            val target = File(dir, "home_${System.currentTimeMillis()}.img")
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { input.copyTo(it) }
            } ?: error("cannot open image")
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(target.absolutePath, bounds)
            if (bounds.outWidth <= 0) {
                target.delete()
                error("not an image")
            }
            val old = AllSettings.orityHomeImage.state
            withContext(Dispatchers.Main) { AllSettings.orityHomeImage.save(target.absolutePath) }
            if (old.isNotEmpty()) File(old).delete()
        }
    }
}

/**
 * Home screen picture panel. The user picks an image from the gallery and sets its opacity
 * so it blends with the main wallpaper. Tap the panel to show the controls.
 */
@Composable
fun OrityImagePanel(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val path = AllSettings.orityHomeImage.state
    val alphaPercent = AllSettings.orityHomeImageAlpha.state
    var showControls by remember { mutableStateOf(false) }

    val image by produceState<ImageBitmap?>(null, path) {
        value = if (path.isEmpty()) null else withContext(Dispatchers.IO) { decodeScaled(File(path), 1280) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { importHomeImage(context, uri) }
    }
    val pick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        onClick = { if (image == null) pick() else showControls = !showControls }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val bmp = image
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(alphaPercent / 100f)
                )
            } else {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_launcher),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp).alpha(0.7f)
                    )
                    Text(
                        text = stringResource(R.string.ority_home_empty),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.alpha(0.75f)
                    )
                }
            }

            if (bmp != null && showControls) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0x99000000))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.ority_home_opacity) + " $alphaPercent%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = pick) { Text(stringResource(R.string.ority_home_change)) }
                        TextButton(onClick = {
                            val old = AllSettings.orityHomeImage.state
                            AllSettings.orityHomeImage.save("")
                            if (old.isNotEmpty()) scope.launch(Dispatchers.IO) { File(old).delete() }
                            showControls = false
                        }) { Text(stringResource(R.string.ority_home_remove)) }
                    }
                    Slider(
                        value = alphaPercent.toFloat(),
                        onValueChange = { AllSettings.orityHomeImageAlpha.updateState(it.toInt()) },
                        onValueChangeFinished = { AllSettings.orityHomeImageAlpha.save() },
                        valueRange = 0f..100f
                    )
                }
            }
        }
    }
}

/**
 * What's new in this build. Read from the bundled `ority_changelog.md`, so it works offline
 * and costs nothing at runtime.
 */
@Composable
fun OrityChangelogCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lines by produceState<List<String>>(emptyList()) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("ority_changelog.md").bufferedReader().use { it.readLines() }
            }.getOrDefault(emptyList()).filter { it.isNotBlank() }
        }
    }

    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Text(
                text = stringResource(R.string.ority_changelog_title),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                items(lines) { line ->
                    when {
                        line.startsWith("# ") -> Text(
                            text = line.removePrefix("# "),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        line.startsWith("### ") -> Text(
                            text = line.removePrefix("### "),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        line.startsWith("- ") -> Text(
                            text = "\u2022  " + line.removePrefix("- "),
                            style = MaterialTheme.typography.bodySmall
                        )
                        else -> Text(text = line, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
