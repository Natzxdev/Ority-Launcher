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

package com.natzxdev.oritylauncher.ui.screens.game.elements

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowRgb565
import coil3.request.crossfade
import com.natzxdev.oritylauncher.utils.formatNumberByLocale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.download.assets.platform.Platform
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformClasses
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformReleaseType
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformSearchFilter
import com.natzxdev.oritylauncher.game.download.assets.platform.mirroredModrinthSource
import com.natzxdev.oritylauncher.game.download.assets.platform.mirroredPlatformSearcher
import com.natzxdev.oritylauncher.game.version.installed.VersionFolders
import com.natzxdev.oritylauncher.ority.ui.OrityPopupSurface
import com.natzxdev.oritylauncher.utils.network.downloadFileSuspend
import androidx.compose.material3.Button
import com.natzxdev.oritylauncher.game.download.assets.platform.AbstractPlatformSearcher
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformSearchData
import com.natzxdev.oritylauncher.game.download.assets.platform.mirroredCurseForgeSource
import com.natzxdev.oritylauncher.game.version.saves.unpackSaveZip
import com.natzxdev.oritylauncher.ui.screens.content.download.assets.elements.AssetsPage
import com.natzxdev.oritylauncher.utils.file.FileUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InterruptedIOException

private const val PAGE_SIZE = 20
private const val ICON_PIXELS = 96

private enum class ItemState { Downloading, Installed, NotFound, Failed }

private enum class StoreTab(val classes: PlatformClasses, val folder: VersionFolders, val label: Int) {
    ResourcePacks(PlatformClasses.RESOURCE_PACK, VersionFolders.RESOURCE_PACK, R.string.download_category_resource_pack),
    Worlds(PlatformClasses.SAVES, VersionFolders.SAVES, R.string.download_category_saves),
    Shaders(PlatformClasses.SHADERS, VersionFolders.SHADERS, R.string.download_category_shaders)
}

private suspend fun <T> withSearcher(platform: Platform, block: suspend (AbstractPlatformSearcher) -> T): T =
    if (platform == Platform.CURSEFORGE) {
        mirroredPlatformSearcher(searchers = mirroredCurseForgeSource(), printLog = false) { block(it) }
    } else {
        mirroredPlatformSearcher(searchers = mirroredModrinthSource(), printLog = false) { block(it) }
    }

/**
 * Resource packs, worlds and shaders, without leaving the game.
 *
 * The caller only composes this while it is open. Everything here (results, searches, downloads)
 * belongs to that composition, so closing it cancels the work and leaves nothing running in the game.
 * One page of results at a time, and the icons are tiny and left out of the memory cache.
 */
@Composable
fun GameDownloadStore(
    gameDir: File,
    minecraftVersion: String?,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var tab by remember { mutableStateOf(StoreTab.ResourcePacks) }
    var chosenPlatform by remember { mutableStateOf(Platform.MODRINTH) }
    //worlds only exist on CurseForge
    val platform = if (tab == StoreTab.Worlds) Platform.CURSEFORGE else chosenPlatform
    var input by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    /** Zero based, only this one page is ever held */
    var page by remember { mutableStateOf(0) }
    /** Counts the search presses, so searching the same words again retries */
    var request by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<AssetsPage?>(null) }
    val states = remember { mutableStateMapOf<String, ItemState>() }

    val search = {
        query = input.trim()
        page = 0
        request++
    }

    LaunchedEffect(tab, platform, request, page) {
        loading = true
        failed = false
        try {
            val found = withSearcher(platform) { searcher ->
                searcher.searchAssets(
                    query = query,
                    searchFilter = PlatformSearchFilter(
                        searchName = query,
                        //a world made for another version still opens, so worlds are not narrowed down
                        gameVersion = minecraftVersion.takeIf { tab != StoreTab.Worlds },
                        index = page * PAGE_SIZE,
                        limit = PAGE_SIZE
                    ),
                    platformClasses = tab.classes
                )
            }
            result = withContext(Dispatchers.Default) { found.getAssetsPage(tab.classes) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failed = true
        }
        loading = false
    }

    fun download(item: PlatformSearchData, into: StoreTab): Job = scope.launch {
        val key = item.stateKey()
        states[key] = ItemState.Downloading
        states[key] = try {
            downloadItem(into, item.platform(), item.platformId(), minecraftVersion, gameDir)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ItemState.Failed
        }
    }

    //its own window: the game gets no touches or key presses meant for this page, and typing works
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        OrityPopupSurface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.97f),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StoreTab.entries.forEach { entry ->
                        val select = {
                            if (entry != tab) {
                                tab = entry
                                page = 0
                                result = null
                                loading = true
                            }
                        }
                        if (entry == tab) {
                            Button(onClick = select) { Text(stringResource(entry.label), maxLines = 1) }
                        } else {
                            OutlinedButton(onClick = select) { Text(stringResource(entry.label), maxLines = 1) }
                        }
                    }
                    Text(
                        modifier = Modifier.weight(1f),
                        text = minecraftVersion.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                    IconButton(onClick = onClose) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.generic_close)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text(stringResource(R.string.generic_search)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { search() })
                    )
                    //tapping switches between the two platforms
                    OutlinedButton(
                        enabled = tab != StoreTab.Worlds,
                        onClick = {
                            chosenPlatform = if (chosenPlatform == Platform.MODRINTH) Platform.CURSEFORGE else Platform.MODRINTH
                            page = 0
                            result = null
                            loading = true
                        }
                    ) { Text(platform.displayName, maxLines = 1) }
                    OutlinedButton(onClick = { search() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = stringResource(R.string.generic_search)
                        )
                    }
                }

                val hits = result?.data
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        //no spinner: it would redraw every frame on top of the running game
                        loading -> CenterText(stringResource(R.string.ority_pack_store_loading))
                        failed -> CenterText(stringResource(R.string.ority_pack_store_error))
                        hits.isNullOrEmpty() -> CenterText(stringResource(R.string.ority_pack_store_empty))
                        else -> {
                            //a new page starts at its top
                            val listState = remember(result) { LazyListState() }
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                state = listState,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(hits, key = { it.first.platformId() }) { (item, _) ->
                                    ItemRow(
                                        item = item,
                                        state = states[item.stateKey()],
                                        onDownload = { download(item, tab) }
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.ority_pack_store_hint),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2
                    )
                    val totalPages = result?.totalPage?.coerceAtLeast(1) ?: 1
                    IconButton(onClick = { page-- }, enabled = !loading && page > 0) {
                        Icon(painterResource(R.drawable.ic_arrow_left_rounded), contentDescription = null)
                    }
                    Text(
                        text = "${page + 1} / $totalPages",
                        style = MaterialTheme.typography.labelMedium
                    )
                    IconButton(onClick = { page++ }, enabled = !loading && result?.isLastPage == false) {
                        Icon(painterResource(R.drawable.ic_arrow_right_rounded), contentDescription = null)
                    }
                }
            }
        }
    }
}

/** The two platforms number their projects on their own, so the platform is part of the key. */
private fun PlatformSearchData.stateKey() = "${platform()}:${platformId()}"

@Composable
private fun ItemRow(
    item: PlatformSearchData,
    state: ItemState?,
    onDownload: () -> Unit
) {
    val context = LocalContext.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //small, and never kept in memory: it is gone as soon as its row is
        val url = item.platformIconUrl()
        val icon = remember(url) {
            ImageRequest.Builder(context)
                .data(url)
                .size(ICON_PIXELS)
                .allowRgb565(true)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .crossfade(false)
                .build()
        }
        AsyncImage(
            model = icon,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp)),
            placeholder = painterResource(R.drawable.ic_image_outlined),
            error = painterResource(R.drawable.ic_image_outlined),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.weight(1f)) {
            //long names wrap instead of being cut off
            Text(
                text = item.platformTitle(),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.platformDescription(),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val downloads = remember(item) { formatNumberByLocale(context, item.platformDownloadCount()) }
            Text(
                text = "${item.platformAuthor()}  •  ⬇ $downloads",
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        OutlinedButton(
            onClick = onDownload,
            enabled = state != ItemState.Downloading && state != ItemState.Installed
        ) {
            Text(
                stringResource(
                    when (state) {
                        null -> R.string.generic_download
                        ItemState.Downloading -> R.string.ority_pack_store_downloading
                        ItemState.Installed -> R.string.ority_pack_store_installed
                        ItemState.NotFound -> R.string.ority_pack_store_no_version
                        ItemState.Failed -> R.string.ority_pack_store_retry
                    }
                )
            )
        }
    }
}

@Composable
private fun CenterText(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Downloads the newest file of the project that fits this Minecraft version, releases first. */
private suspend fun downloadItem(
    tab: StoreTab,
    platform: Platform,
    projectId: String,
    minecraftVersion: String?,
    gameDir: File
): ItemState {
    val versions = withSearcher(platform) { it.getVersions(projectId) { _, _ -> } }
        .filter { it.initFile(projectId) }

    val fitting = versions
        .filter { minecraftVersion == null || minecraftVersion in it.platformGameVersion() }
        //a world saved by another version is still offered
        .ifEmpty { if (tab == StoreTab.Worlds) versions else emptyList() }
    val newest = fitting
        .filter { it.platformReleaseType() == PlatformReleaseType.RELEASE }
        .ifEmpty { fitting }
        .maxByOrNull { it.platformDatePublished() }
        ?: return ItemState.NotFound

    return withContext(Dispatchers.IO) {
        //only the name: the server never decides where the file lands
        val name = File(newest.platformFileName()).name
        val folder = File(gameDir, tab.folder.folderName)
        val isWorld = tab == StoreTab.Worlds
        val targetName = if (isWorld) name.substringBeforeLast('.') else name
        if (targetName.isBlank() || targetName.startsWith(".")) return@withContext ItemState.Failed
        val target = File(folder, targetName)
        if (target.exists()) return@withContext ItemState.Installed

        //everything is built here first, so a cancelled download never leaves half a file behind
        val work = File(gameDir, ".ority_download/${platform.name}_$projectId")
        val job = currentCoroutineContext().job
        try {
            val part = File(work, name)
            downloadFileSuspend(
                url = newest.platformDownloadUrl(),
                outputFile = part,
                sha1 = newest.platformSha1(),
                //closing the page stops the transfer here
                sizeCallback = { bytes -> if (bytes > 0 && !job.isActive) throw InterruptedIOException() }
            )
            ensureActive()
            val ready = if (isWorld) {
                val unpacked = File(work, "world")
                unpackSaveZip(part, unpacked)
                File(unpacked, part.nameWithoutExtension)
            } else part
            ensureActive()
            folder.mkdirs()
            if (ready.renameTo(target)) ItemState.Installed else ItemState.Failed
        } finally {
            FileUtils.deleteQuietly(work)
            //only goes away once no other download is using it
            work.parentFile?.delete()
        }
    }
}
