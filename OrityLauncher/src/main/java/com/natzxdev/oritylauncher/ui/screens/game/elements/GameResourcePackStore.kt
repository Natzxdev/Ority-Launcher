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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowRgb565
import coil3.request.crossfade
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformSortField
import com.natzxdev.oritylauncher.game.download.assets.platform.modrinth.models.ModrinthResourcePackCategory
import com.natzxdev.oritylauncher.ority.ui.OrityDropdownMenu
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
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformClasses
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformReleaseType
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformSearchFilter
import com.natzxdev.oritylauncher.game.download.assets.platform.mirroredModrinthSource
import com.natzxdev.oritylauncher.game.download.assets.platform.mirroredPlatformSearcher
import com.natzxdev.oritylauncher.game.download.assets.platform.modrinth.ModrinthSearchResult
import com.natzxdev.oritylauncher.game.download.assets.platform.modrinth.models.getPrimary
import com.natzxdev.oritylauncher.game.version.installed.VersionFolders
import com.natzxdev.oritylauncher.ority.ui.OrityPopupSurface
import com.natzxdev.oritylauncher.utils.network.downloadFileSuspend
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

private enum class PackState { Downloading, Installed, NotFound, Failed }

/**
 * Resource packs from Modrinth, without leaving the game.
 *
 * The caller only composes this while it is open. Everything here (results, searches, downloads)
 * belongs to that composition, so closing it cancels the work and leaves nothing running in the game.
 * One page of results at a time, and the icons are tiny and left out of the memory cache.
 */
@Composable
fun GameResourcePackStore(
    gameDir: File,
    minecraftVersion: String?,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val folder = remember(gameDir) { File(gameDir, VersionFolders.RESOURCE_PACK.folderName) }

    var input by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(PlatformSortField.RELEVANCE) }
    var category by remember { mutableStateOf<ModrinthResourcePackCategory?>(null) }
    /** Zero based, only this one page is ever held */
    var page by remember { mutableStateOf(0) }
    /** Counts the search presses, so searching the same words again retries */
    var request by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<ModrinthSearchResult?>(null) }
    val states = remember { mutableStateMapOf<String, PackState>() }

    val search = {
        query = input.trim()
        page = 0
        request++
    }

    LaunchedEffect(request, sort, category, page) {
        loading = true
        failed = false
        try {
            result = mirroredPlatformSearcher(
                searchers = mirroredModrinthSource(),
                printLog = false
            ) { searcher ->
                searcher.searchAssets(
                    query = query,
                    searchFilter = PlatformSearchFilter(
                        searchName = query,
                        gameVersion = minecraftVersion,
                        sortField = sort,
                        categories = listOfNotNull(category),
                        index = page * PAGE_SIZE,
                        limit = PAGE_SIZE
                    ),
                    platformClasses = PlatformClasses.RESOURCE_PACK
                )
            } as ModrinthSearchResult
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failed = true
        }
        loading = false
    }

    fun download(projectId: String): Job = scope.launch {
        states[projectId] = PackState.Downloading
        states[projectId] = try {
            downloadPack(projectId, minecraftVersion, folder)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            PackState.Failed
        }
    }

    //its own window: the game gets no touches or key presses meant for this page, and typing works
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        OrityPopupSurface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.ority_pack_store_title) +
                                minecraftVersion?.let { "  •  $it" }.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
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
                    FilterMenu(
                        label = stringResource(sort.getDisplayName()),
                        options = PlatformSortField.entries,
                        optionLabel = { stringResource(it.getDisplayName()) },
                        onSelect = {
                            sort = it
                            page = 0
                        }
                    )
                    FilterMenu(
                        label = category?.let { stringResource(it.getDisplayName()) }
                            ?: stringResource(R.string.download_assets_filter_category),
                        options = listOf(null) + ModrinthResourcePackCategory.entries,
                        optionLabel = { stringResource(it?.getDisplayName() ?: R.string.generic_all) },
                        onSelect = {
                            category = it
                            page = 0
                        }
                    )
                    OutlinedButton(onClick = { search() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = stringResource(R.string.generic_search)
                        )
                    }
                }

                val hits = result?.hits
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
                                items(hits.toList(), key = { it.projectId }) { pack ->
                                    PackRow(
                                        pack = pack,
                                        state = states[pack.projectId],
                                        onDownload = { download(pack.projectId) }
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
                    val totalPages = result?.let { (it.totalHits + PAGE_SIZE - 1) / PAGE_SIZE }?.coerceAtLeast(1) ?: 1
                    IconButton(onClick = { page-- }, enabled = !loading && page > 0) {
                        Icon(painterResource(R.drawable.ic_arrow_left_rounded), contentDescription = null)
                    }
                    Text(
                        text = "${page + 1} / $totalPages",
                        style = MaterialTheme.typography.labelMedium
                    )
                    IconButton(onClick = { page++ }, enabled = !loading && page + 1 < totalPages) {
                        Icon(painterResource(R.drawable.ic_arrow_right_rounded), contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> FilterMenu(
    label: String,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(text = label, maxLines = 1)
            Icon(painterResource(R.drawable.ic_arrow_drop_down_rounded), contentDescription = null)
        }
        OrityDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun PackRow(
    pack: ModrinthSearchResult.ModrinthProject,
    state: PackState?,
    onDownload: () -> Unit
) {
    val context = LocalContext.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //small, and never kept in memory: it is gone as soon as its row is
        val icon = remember(pack.iconUrl) {
            ImageRequest.Builder(context)
                .data(pack.iconUrl)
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
            Text(
                text = pack.title.orEmpty(),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pack.description.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val categories = ModrinthResourcePackCategory.entries
                .filter { pack.categories?.contains(it.facetValue()) == true }
                .map { stringResource(it.getDisplayName()) }
            val downloads = remember(pack.downloads) { formatNumberByLocale(context, pack.downloads) }
            Text(
                text = (listOf(pack.author, "⬇ $downloads") + categories).joinToString("  •  "),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        OutlinedButton(
            onClick = onDownload,
            enabled = state != PackState.Downloading && state != PackState.Installed
        ) {
            Text(
                stringResource(
                    when (state) {
                        null -> R.string.generic_download
                        PackState.Downloading -> R.string.ority_pack_store_downloading
                        PackState.Installed -> R.string.ority_pack_store_installed
                        PackState.NotFound -> R.string.ority_pack_store_no_version
                        PackState.Failed -> R.string.ority_pack_store_retry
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
private suspend fun downloadPack(
    projectId: String,
    minecraftVersion: String?,
    folder: File
): PackState {
    val versions = mirroredPlatformSearcher(
        searchers = mirroredModrinthSource(),
        printLog = false
    ) { it.getVersions(projectId) { _, _ -> } }

    val fitting = versions.filter { minecraftVersion == null || minecraftVersion in it.gameVersions }
    val newest = fitting
        .filter { it.versionType == PlatformReleaseType.RELEASE }
        .ifEmpty { fitting }
        .maxByOrNull { it.platformDatePublished() }
    val file = newest?.files?.getPrimary() ?: return PackState.NotFound

    return withContext(Dispatchers.IO) {
        //only the name: the server never decides where the file lands
        val target = File(folder, File(file.fileName).name)
        if (target.exists()) return@withContext PackState.Installed

        val part = File(folder, "${target.name}.part")
        val job = currentCoroutineContext().job
        try {
            downloadFileSuspend(
                url = file.url,
                outputFile = part,
                sha1 = file.hashes.sha1,
                //closing the page stops the transfer here
                sizeCallback = { bytes -> if (bytes > 0 && !job.isActive) throw InterruptedIOException() }
            )
            ensureActive()
            if (part.renameTo(target)) PackState.Installed else PackState.Failed
        } finally {
            part.delete()
        }
    }
}
