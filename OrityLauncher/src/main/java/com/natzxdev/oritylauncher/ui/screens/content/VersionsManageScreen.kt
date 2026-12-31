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

package com.natzxdev.oritylauncher.ui.screens.content

import com.natzxdev.oritylauncher.ority.ui.OrityDropdownMenu
import android.content.Context
import android.os.Environment
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.scrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.ority.ui.OrityVersionCard
import com.natzxdev.oritylauncher.ority.ui.orityGlassBorder
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.path.GamePathManager
import com.natzxdev.oritylauncher.game.version.installed.Version
import com.natzxdev.oritylauncher.game.version.installed.VersionComparator
import com.natzxdev.oritylauncher.game.version.installed.VersionMover
import com.natzxdev.oritylauncher.game.version.installed.VersionType
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.game.version.installed.cleanup.GameAssetCleaner
import com.natzxdev.oritylauncher.ui.activities.MainActivity
import com.natzxdev.oritylauncher.ui.base.BaseScreen
import com.natzxdev.oritylauncher.ui.components.BackgroundCard
import com.natzxdev.oritylauncher.ui.components.CardTitleLayout
import com.natzxdev.oritylauncher.ui.components.EdgeDirection
import com.natzxdev.oritylauncher.ui.components.IconTextButton
import com.natzxdev.oritylauncher.ui.components.MarqueeText
import com.natzxdev.oritylauncher.ui.components.ScalingActionButton
import com.natzxdev.oritylauncher.ui.components.ScalingLabel
import com.natzxdev.oritylauncher.ui.components.fadeEdge
import com.natzxdev.oritylauncher.ui.screens.NormalNavKey
import com.natzxdev.oritylauncher.ui.screens.content.elements.CleanupOperation
import com.natzxdev.oritylauncher.ui.screens.content.elements.GameFolderOperation
import com.natzxdev.oritylauncher.ui.screens.content.elements.GameFolderOperationDialog
import com.natzxdev.oritylauncher.ui.screens.content.elements.GamePathItemLayout
import com.natzxdev.oritylauncher.ui.screens.content.elements.GamePathOperation
import com.natzxdev.oritylauncher.ui.screens.content.elements.VersionCategory
import com.natzxdev.oritylauncher.ui.screens.content.elements.VersionCategoryItem
import com.natzxdev.oritylauncher.ui.screens.content.elements.VersionItemCallbacks
import com.natzxdev.oritylauncher.ui.screens.content.elements.VersionItemLayout
import com.natzxdev.oritylauncher.ui.screens.content.elements.VersionsOperation
import com.natzxdev.oritylauncher.utils.ShortcutUtils
import com.natzxdev.oritylauncher.utils.animation.swapAnimateDpAsState
import com.natzxdev.oritylauncher.utils.canHandlePermission
import com.natzxdev.oritylauncher.utils.checkStoragePermissions
import com.natzxdev.oritylauncher.viewmodel.ErrorViewModel
import com.natzxdev.oritylauncher.viewmodel.EventViewModel
import com.natzxdev.oritylauncher.viewmodel.ScreenBackStackViewModel
import com.natzxdev.oritylauncher.viewmodel.sendKeepScreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private class VersionsScreenViewModel : ViewModel() {
    /** 版本类别分类 */
    var versionCategory by mutableStateOf(VersionCategory.ALL)
        private set
    /** 重排序刷新key */
    var resortKey by mutableIntStateOf(0)
        private set

    /** 游戏路径相关操作 */
    var gamePathOperation by mutableStateOf<GamePathOperation>(GamePathOperation.None)

    /** 全部版本的数量 */
    var allVersionsCount by mutableIntStateOf(0)
    /** 原版版本数量 */
    var vanillaVersionsCount by mutableIntStateOf(0)
    /** 模组加载器版本数量 */
    var modloaderVersionsCount by mutableIntStateOf(0)

    fun startRefreshVersions() {
        if (!VersionsManager.isRefreshing.value) {
            VersionsManager.refresh("VersionsScreenViewModel.startRefreshVersions")
        }
    }

    private var currentJob: Job? = null
    private var mutex: Mutex = Mutex()

    /**
     * 变更当前版本列表的过滤类型
     */
    fun changeCategory(category: VersionCategory) {
        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            mutex.withLock {
                this@VersionsScreenViewModel.versionCategory = category
            }
        }
    }

    /**
     * 重新排序当前版本列表
     */
    fun resortVersions() {
        resortKey++
    }

    /** 清理游戏文件操作 */
    var cleanupOperation by mutableStateOf<CleanupOperation>(CleanupOperation.None)

    /** 游戏无用资源清理者 */
    var cleaner by mutableStateOf<GameAssetCleaner?>(null)

    /** 游戏文件夹操作（移动版本） */
    var gameFolderOperation by mutableStateOf<GameFolderOperation>(GameFolderOperation.None)

    /** 版本移动器 */
    var mover by mutableStateOf<VersionMover?>(null)

    fun startMoveVersions(
        context: Context,
        versions: List<Version>,
        targetPath: String,
        onStart: () -> Unit = {},
        onStop: () -> Unit = {},
        onComplete: ((List<String>, List<Pair<String, String>>) -> Unit)? = null
    ) {
        mover = VersionMover(
            context = context,
            scope = viewModelScope,
            versions = versions,
            sourceGameHome = GamePathManager.currentPath.value,
            targetGamePath = targetPath,
            changeState = { gameFolderOperation = it }
        ).also {
            gameFolderOperation = GameFolderOperation.MoveVersionsProgress(it)
            it.start(
                onEnd = { moved, failed ->
                    mover = null
                    gameFolderOperation = GameFolderOperation.MoveVersionsResult(moved, failed)
                    onComplete?.invoke(moved, failed)
                    onStop()
                },
                onThrowable = { th ->
                    mover = null
                    gameFolderOperation = GameFolderOperation.None
                    onStop()
                }
            )
        }
        onStart()
    }

    fun cancelMove() {
        mover?.cancel()
        mover = null
        gameFolderOperation = GameFolderOperation.None
    }

    fun cleanUnusedFiles(
        onStart: () -> Unit = {},
        onStop: () -> Unit = {}
    ) {
        cleaner = GameAssetCleaner(
            scope = viewModelScope
        ).also {
            cleanupOperation = CleanupOperation.Clean
            it.start(
                onEnd = { count, size ->
                    cleaner = null
                    cleanupOperation = CleanupOperation.Success(count, size)
                    onStop()
                },
                onThrowable = { th ->
                    cleaner = null
                    cleanupOperation = CleanupOperation.Error(th)
                    onStop()
                }
            )
        }
        onStart()
    }

    fun cancelCleaner() {
        cleaner?.cancel()
        cleaner = null
        cleanupOperation = CleanupOperation.None
    }

    override fun onCleared() {
        cancelCleaner()
        cancelMove()
        currentJob?.cancel()
    }
}

@Composable
private fun rememberVersionViewModel() : VersionsScreenViewModel {
    return viewModel(
        key = NormalNavKey.VersionsManager.toString()
    ) {
        VersionsScreenViewModel()
    }
}

@Composable
private fun rememberVersions(
    versions: StateFlow<List<Version>>,
    viewModel: VersionsScreenViewModel,
): State<List<Version>> {
    val vers by versions.collectAsStateWithLifecycle()
    val category = viewModel.versionCategory
    val resortKey = viewModel.resortKey

    return remember(vers, category, resortKey) {
        derivedStateOf {
            viewModel.allVersionsCount = vers.size

            val vanillaVersions = vers
                .filter { ver -> ver.versionType == VersionType.VANILLA }
                .also { viewModel.vanillaVersionsCount = it.size }
            val modloaderVersions = vers
                .filter { ver -> ver.versionType == VersionType.MODLOADERS }
                .also { viewModel.modloaderVersionsCount = it.size }

            when (category) {
                VersionCategory.ALL -> vers
                VersionCategory.VANILLA -> vanillaVersions
                VersionCategory.MODLOADER -> modloaderVersions
            }.sortedWith(VersionComparator)
        }
    }
}

@Composable
fun VersionsManageScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val viewModel = rememberVersionViewModel()
    val context = LocalContext.current

    val versions by rememberVersions(VersionsManager.versions, viewModel)
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

    GamePathOperation(
        gamePathOperation = viewModel.gamePathOperation,
        changeState = { viewModel.gamePathOperation = it },
        submitError = submitError
    )

    GameFolderOperationDialog(
        operation = viewModel.gameFolderOperation,
        changeState = { viewModel.gameFolderOperation = it },
        versions = versions,
        onStartMove = { selectedVersions, targetPath ->
            viewModel.startMoveVersions(
                context = context,
                versions = selectedVersions,
                targetPath = targetPath,
                onStart = { eventViewModel.sendKeepScreen(true) },
                onStop = { eventViewModel.sendKeepScreen(false) }
            )
        }
    )

    BaseScreen(
        screenKey = NormalNavKey.VersionsManager,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        val surfaceYOffset by swapAnimateDpAsState(
            targetValue = (-40).dp,
            swapIn = isVisible
        )
        var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
        VersionsOperation(
            versionsOperation = versionsOperation,
            updateVersionsOperation = { versionsOperation = it },
            submitError = submitError
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(x = 0, y = surfaceYOffset.roundToPx()) }
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VersionsTopBar(
                isRefreshing = isRefreshing,
                versionCategory = viewModel.versionCategory,
                onCategoryChange = { viewModel.changeCategory(it) },
                allVersionsCount = viewModel.allVersionsCount,
                vanillaVersionsCount = viewModel.vanillaVersionsCount,
                modloaderVersionsCount = viewModel.modloaderVersionsCount,
                swapToFileSelector = { path ->
                    backScreenViewModel.mainScreen.backStack.navigateToFileSelector(
                        startPath = path,
                        selectFile = false,
                        saveKey = NormalNavKey.VersionsManager
                    ) { path ->
                        viewModel.gamePathOperation = GamePathOperation.AddNewPath(path)
                    }
                },
                onCleanupGameFiles = {
                    if (viewModel.cleanupOperation == CleanupOperation.None) {
                        viewModel.cleanupOperation = CleanupOperation.Tip
                    }
                },
                onMoveVersions = {
                    viewModel.gameFolderOperation = GameFolderOperation.MoveVersionsSelect
                },
                changePathOperation = { viewModel.gamePathOperation = it },
                onRefresh = { viewModel.startRefreshVersions() },
                onInstall = { backScreenViewModel.navigateToDownload() }
            )

            BackgroundCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                if (isRefreshing) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        LoadingIndicator()
                    }
                } else if (versions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ScalingLabel(text = stringResource(R.string.versions_manage_no_versions))
                    }
                } else {
                    val gridState = rememberLazyGridState()
                    LazyVerticalGrid(
                        modifier = Modifier.fillMaxSize(),
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        state = gridState,
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(versions, key = { it.toString() }) { version ->
                            val callbacks = remember(version) {
                                VersionItemCallbacks(
                                    submitError = submitError,
                                    onSelected = {
                                        if (version == currentVersion) return@VersionItemCallbacks
                                        if (!VersionsManager.saveVersion(version)) {
                                            //invalid versions can not be selected
                                            versionsOperation = VersionsOperation.InvalidDelete(version)
                                        }
                                    },
                                    onSettingsClick = { navigateToVersions(version) },
                                    onRenameClick = { versionsOperation = VersionsOperation.Rename(version) },
                                    onCopyClick = { versionsOperation = VersionsOperation.Copy(version) },
                                    onExportClick = { navigateToExport(version) },
                                    onDeleteClick = { versionsOperation = VersionsOperation.Delete(version) },
                                    onPinned = { viewModel.resortVersions() },
                                    onAddShortcutClick = { ShortcutUtils.pinVersion(context, version) }
                                )
                            }
                            OrityVersionCard(
                                version = version,
                                selected = version == currentVersion,
                                callbacks = callbacks,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                            )
                        }
                    }
                }
            }
        }

        CleanupOperation(
            operation = viewModel.cleanupOperation,
            changeOperation = { viewModel.cleanupOperation = it },
            cleaner = viewModel.cleaner,
            onClean = {
                viewModel.cleanUnusedFiles(
                    onStart = { eventViewModel.sendKeepScreen(true) },
                    onStop = { eventViewModel.sendKeepScreen(false) }
                )
            },
            onCancel = {
                viewModel.cancelCleaner()
                eventViewModel.sendKeepScreen(false)
            },
            submitError = submitError
        )
    }
}

/**
 * The top bar: game folder chip (with its menu), category switch, refresh and install.
 */
@Composable
private fun VersionsTopBar(
    isRefreshing: Boolean,
    versionCategory: VersionCategory,
    onCategoryChange: (VersionCategory) -> Unit,
    allVersionsCount: Int,
    vanillaVersionsCount: Int,
    modloaderVersionsCount: Int,
    swapToFileSelector: (path: String) -> Unit,
    onCleanupGameFiles: () -> Unit,
    onMoveVersions: () -> Unit,
    changePathOperation: (GamePathOperation) -> Unit,
    onRefresh: () -> Unit,
    onInstall: () -> Unit
) {
    val gradient = LocalOrityGradient.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GamePathChip(
            isRefreshing = isRefreshing,
            swapToFileSelector = swapToFileSelector,
            onCleanupGameFiles = onCleanupGameFiles,
            onMoveVersions = onMoveVersions,
            changePathOperation = changePathOperation
        )

        //category switch: one pill, the selected entry is filled with the gradient
        Surface(shape = CircleShape, color = onSurface.copy(alpha = 0.08f), border = orityGlassBorder()) {
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf(
                    VersionCategory.ALL to allVersionsCount,
                    VersionCategory.VANILLA to vanillaVersionsCount,
                    VersionCategory.MODLOADER to modloaderVersionsCount
                ).forEach { (category, count) ->
                    val selected = versionCategory == category
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .then(if (selected) Modifier.background(gradient.horizontal()) else Modifier)
                            .clickable { onCategoryChange(category) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = stringResource(category.textRes) + "  " + count,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (selected) gradient.onGradient else onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        IconButton(onClick = onRefresh) {
            Icon(
                painter = painterResource(R.drawable.ic_refresh),
                contentDescription = stringResource(R.string.generic_refresh)
            )
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(gradient.horizontal())
                .clickable(onClick = onInstall)
                .padding(horizontal = 16.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_o_download),
                    contentDescription = null,
                    tint = gradient.onGradient
                )
                Text(
                    text = stringResource(R.string.versions_manage_install_new),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = gradient.onGradient,
                    maxLines = 1
                )
            }
        }
    }
}

/** The current game folder as a pill; its menu switches folder and holds the folder tools. */
@Composable
private fun GamePathChip(
    isRefreshing: Boolean,
    swapToFileSelector: (path: String) -> Unit,
    onCleanupGameFiles: () -> Unit,
    onMoveVersions: () -> Unit,
    changePathOperation: (GamePathOperation) -> Unit
) {
    val gamePaths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
    val currentPath by GamePathManager.currentPath.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    var expanded by remember { mutableStateOf(false) }

    val current = gamePaths.firstOrNull { it.path == currentPath }
    val defaultTitle = stringResource(R.string.versions_manage_game_path_default)
    val currentTitle = when {
        current == null -> defaultTitle
        current.id == GamePathManager.DEFAULT_ID -> defaultTitle
        else -> current.title
    }

    Box {
        Surface(
            onClick = { expanded = true },
            shape = CircleShape,
            color = onSurface.copy(alpha = 0.08f),
            border = orityGlassBorder()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_o_folder),
                    contentDescription = null
                )
                Text(
                    modifier = Modifier.widthIn(max = 160.dp),
                    text = currentTitle,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(text = "▾", style = MaterialTheme.typography.labelLarge, modifier = Modifier.alpha(0.6f))
            }
        }

        OrityDropdownMenu(
            expanded = expanded,
            shape = RoundedCornerShape(20.dp),
            onDismissRequest = { expanded = false }
        ) {
            gamePaths.forEach { pathItem ->
                val isCurrent = currentPath == pathItem.path
                val notDefault = pathItem.id != GamePathManager.DEFAULT_ID
                DropdownMenuItem(
                    enabled = canHandlePermission,
                    text = {
                        Column {
                            Text(
                                text = if (notDefault) pathItem.title else defaultTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                            Text(
                                modifier = Modifier.widthIn(max = 220.dp).alpha(0.6f),
                                text = pathItem.path,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    leadingIcon = {
                        if (isCurrent) {
                            Icon(
                                modifier = Modifier.size(18.dp),
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null
                            )
                        } else {
                            Spacer(modifier = Modifier.size(18.dp))
                        }
                    },
                    trailingIcon = {
                        if (notDefault) {
                            Row {
                                IconButton(
                                    modifier = Modifier.size(32.dp),
                                    onClick = {
                                        expanded = false
                                        changePathOperation(GamePathOperation.RenamePath(pathItem))
                                    }
                                ) {
                                    Icon(
                                        modifier = Modifier.size(18.dp),
                                        painter = painterResource(R.drawable.ic_edit_filled),
                                        contentDescription = stringResource(R.string.generic_rename)
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(32.dp),
                                    onClick = {
                                        expanded = false
                                        changePathOperation(GamePathOperation.DeletePath(pathItem))
                                    }
                                ) {
                                    Icon(
                                        modifier = Modifier.size(18.dp),
                                        painter = painterResource(R.drawable.ic_delete_filled),
                                        contentDescription = stringResource(R.string.generic_delete)
                                    )
                                }
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        if (isRefreshing) return@DropdownMenuItem //avoid refreshing too often, it resets currentGameInfo
                        if (pathItem.id == GamePathManager.DEFAULT_ID) {
                            GamePathManager.saveDefaultPath()
                        } else {
                            (context as? MainActivity)?.let { activity ->
                                checkStoragePermissions(
                                    activity = activity,
                                    message = activity.getString(R.string.versions_manage_game_storage_permissions),
                                    messageSdk30 = activity.getString(R.string.versions_manage_game_storage_permissions_sdk30),
                                    hasPermission = { GamePathManager.saveCurrentPath(pathItem.id) }
                                )
                            }
                        }
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                enabled = canHandlePermission,
                text = { Text(stringResource(R.string.versions_manage_game_path_add_new)) },
                onClick = {
                    expanded = false
                    (context as? MainActivity)?.let { activity ->
                        checkStoragePermissions(
                            activity = activity,
                            message = activity.getString(R.string.versions_manage_game_path_storage_permissions),
                            messageSdk30 = activity.getString(R.string.versions_manage_game_path_storage_permissions_sdk30),
                            hasPermission = {
                                swapToFileSelector(Environment.getExternalStorageDirectory().absolutePath)
                            }
                        )
                    }
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.versions_manage_move_versions)) },
                onClick = { expanded = false; onMoveVersions() }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.versions_manage_cleanup)) },
                onClick = { expanded = false; onCleanupGameFiles() }
            )
        }
    }
}
