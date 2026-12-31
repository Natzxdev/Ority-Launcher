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

import com.natzxdev.oritylauncher.ority.ui.OrityAlertDialog
import com.natzxdev.oritylauncher.ority.ui.OrityCategoryBar
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import com.natzxdev.oritylauncher.ority.ui.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.JsonSyntaxException
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.download.assets.platform.PlatformClasses
import com.natzxdev.oritylauncher.game.download.game.GameDownloadInfo
import com.natzxdev.oritylauncher.game.download.game.GameInstaller
import com.natzxdev.oritylauncher.game.download.game.optifine.CantFetchingOptiFineUrlException
import com.natzxdev.oritylauncher.game.download.jvm_server.JvmCrashException
import com.natzxdev.oritylauncher.game.version.download.DownloadFailedException
import com.natzxdev.oritylauncher.game.version.installed.Version
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.notification.NotificationManager
import com.natzxdev.oritylauncher.ui.androidText
import com.natzxdev.oritylauncher.ui.base.BaseScreen
import com.natzxdev.oritylauncher.ui.components.MarqueeText
import com.natzxdev.oritylauncher.ui.components.NotificationCheck
import com.natzxdev.oritylauncher.ui.components.fadeEdge
import com.natzxdev.oritylauncher.ui.components.verticalScrollWithBar
import com.natzxdev.oritylauncher.ui.screens.NestedNavKey
import com.natzxdev.oritylauncher.ui.screens.NormalNavKey
import com.natzxdev.oritylauncher.ui.screens.TitledNavKey
import com.natzxdev.oritylauncher.ui.screens.content.elements.CategoryIcon
import com.natzxdev.oritylauncher.ui.screens.content.elements.CategoryItem
import com.natzxdev.oritylauncher.ui.screens.content.elements.TitleTaskFlowDialog
import com.natzxdev.oritylauncher.ui.screens.content.versions.AddonDiffs
import com.natzxdev.oritylauncher.ui.screens.content.versions.ModsManagerScreen
import com.natzxdev.oritylauncher.ui.screens.content.versions.ResourcePackManageScreen
import com.natzxdev.oritylauncher.ui.screens.content.versions.SavesManagerScreen
import com.natzxdev.oritylauncher.ui.screens.content.versions.ScreenshotsManagerScreen
import com.natzxdev.oritylauncher.ui.screens.content.versions.ServerListScreen
import com.natzxdev.oritylauncher.ui.screens.content.versions.ShadersManagerScreen
import com.natzxdev.oritylauncher.ui.screens.content.versions.UpdateLoaderScreen
import com.natzxdev.oritylauncher.ui.screens.content.versions.VersionConfigScreen
import com.natzxdev.oritylauncher.ui.screens.content.versions.VersionOverViewScreen
import com.natzxdev.oritylauncher.ui.screens.navigateOnce
import com.natzxdev.oritylauncher.ui.screens.onBack
import com.natzxdev.oritylauncher.ui.screens.rememberTransitionSpec
import com.natzxdev.oritylauncher.ui.theme.showThemed
import com.natzxdev.oritylauncher.utils.animation.swapAnimateDpAsState
import com.natzxdev.oritylauncher.utils.logging.Logger
import com.natzxdev.oritylauncher.viewmodel.ErrorViewModel
import com.natzxdev.oritylauncher.viewmodel.EventViewModel
import com.natzxdev.oritylauncher.viewmodel.ScreenBackStackViewModel
import com.natzxdev.oritylauncher.viewmodel.sendToast
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException
import java.util.concurrent.TimeoutException

private const val TAG = "VersionSettings"

/** 更新加载器状态操作 */
private sealed interface UpdateLoaderOperation {
    data object None: UpdateLoaderOperation
    /** 提醒加载器的变更情况 */
    data class Tip(val diffs: AddonDiffs, val info: GameDownloadInfo): UpdateLoaderOperation
    /** 警告通知权限，可以无视，并直接开始安装 */
    data class WarningForNotification(val diffs: AddonDiffs, val info: GameDownloadInfo): UpdateLoaderOperation
    /** 开始安装 */
    data object Install: UpdateLoaderOperation
    /** 安装过程中出现异常 */
    data class Error(val th: Throwable): UpdateLoaderOperation
}

private class UpdateLoaderViewModel: ViewModel() {
    var installOperation by mutableStateOf<UpdateLoaderOperation>(UpdateLoaderOperation.None)

    /**
     * 游戏安装器
     */
    var installer by mutableStateOf<GameInstaller?>(null)

    fun install(
        context: Context,
        info: GameDownloadInfo
    ) {
        installOperation = UpdateLoaderOperation.Install
        installer = GameInstaller(context, info, viewModelScope).also {
            it.updateLoader(
                onInstalled = {
                    installer = null
                    installOperation = UpdateLoaderOperation.None

                    viewModelScope.launch(Dispatchers.Main) {
                        VersionsManager.refresh("[UpdateLoader] GameInstaller.onInstalled")

                        MaterialAlertDialogBuilder(context)
                            .setTitle(R.string.download_install_success_title)
                            .setMessage(R.string.versions_update_loader_success_message)
                            .setPositiveButton(R.string.generic_confirm) { dialog, _ ->
                                dialog.dismiss()
                            }
                            .showThemed()
                    }
                },
                onError = { th ->
                    installer = null
                    installOperation = UpdateLoaderOperation.Error(th)
                }
            )
        }
    }

    fun cancel() {
        installer?.cancelInstall(
            clearTarget = false
        )
        installer = null
        installOperation = UpdateLoaderOperation.None
    }

    override fun onCleared() {
        cancel()
    }
}

@Composable
private fun rememberUpdateLoaderViewModel(
    key: NestedNavKey.VersionSettings
): UpdateLoaderViewModel {
    return viewModel(
        key = key.toString() + "_UpdateLoader"
    ) {
        UpdateLoaderViewModel()
    }
}

@Composable
fun VersionSettingsScreen(
    key: NestedNavKey.VersionSettings,
    backScreenViewModel: ScreenBackStackViewModel,
    backToMainScreen: () -> Unit,
    onExportModpack: () -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val context = LocalContext.current
    val viewModel = rememberUpdateLoaderViewModel(key = key)

    val cBackToMainScreen by rememberUpdatedState(backToMainScreen)
    DisposableEffect(key) {
        val listener = object : suspend () -> Unit {
            override suspend fun invoke() {
                cBackToMainScreen()
            }
        }
        VersionsManager.registerListener(listener)
        onDispose {
            VersionsManager.unregisterListener(listener)
        }
    }

    UpdateLoaderOperation(
        operation = viewModel.installOperation,
        changeOperation = { viewModel.installOperation = it },
        installer = viewModel.installer,
        onInstall = { info ->
            viewModel.install(context, info)
        },
        onCancel = {
            viewModel.cancel()
        }
    )

    BaseScreen(
        screenKey = key,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        Column(modifier = Modifier.fillMaxSize()) {
            val loaderInfo = remember(key) {
                key.version.getVersionInfo()?.loaderInfo
            }

            TabMenu(
                isVisible = isVisible,
                backStack = key.backStack,
                versionsScreenKey = key.currentKey,
                canUpdateLoader = loaderInfo == null || loaderInfo.loader.autoDownloadable,
                isUpdateLoader = loaderInfo != null && loaderInfo.loader.autoDownloadable,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
            )

            NavigationUI(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                key = key,
                viewModel = viewModel,
                backScreenViewModel = backScreenViewModel,
                versionsScreenKey = key.currentKey,
                onCurrentKeyChange = { newKey ->
                    key.currentKey = newKey
                },
                backToMainScreen = backToMainScreen,
                onExport = onExportModpack,
                version = key.version,
                eventViewModel = eventViewModel,
                submitError = submitError
            )
        }
    }
}

private val settingItems = listOf(
    CategoryItem(NormalNavKey.Versions.OverView, { CategoryIcon(R.drawable.ic_dashboard_outlined, R.string.versions_settings_overview) }, R.string.versions_settings_overview),
    CategoryItem(NormalNavKey.Versions.Config, { CategoryIcon(R.drawable.ic_build_outlined, R.string.versions_settings_config) }, R.string.versions_settings_config),
    CategoryItem(NormalNavKey.Versions.UpdateLoader, { CategoryIcon(R.drawable.ic_update, R.string.versions_update_loader) }, R.string.versions_update_loader),
    CategoryItem(NormalNavKey.Versions.ModsManager, { CategoryIcon(R.drawable.ic_extension_outlined, R.string.mods_manage) }, R.string.mods_manage, division = true),
    CategoryItem(NormalNavKey.Versions.SavesManager, { CategoryIcon(R.drawable.ic_public, R.string.saves_manage) }, R.string.saves_manage),
    CategoryItem(NormalNavKey.Versions.ResourcePackManager, { CategoryIcon(R.drawable.ic_format_paint_outlined, R.string.resource_pack_manage) }, R.string.resource_pack_manage),
    CategoryItem(NormalNavKey.Versions.ShadersManager, { CategoryIcon(R.drawable.ic_lightbulb, R.string.shader_pack_manage) }, R.string.shader_pack_manage),
    CategoryItem(NormalNavKey.Versions.ScreenshotsManager, { CategoryIcon(R.drawable.ic_photo_library_outlined, R.string.screenshots_manage) }, R.string.screenshots_manage),
    CategoryItem(NormalNavKey.Versions.ServerList, { CategoryIcon(R.drawable.ic_dns_outlined, R.string.servers_list) }, R.string.servers_list, division = true),
)

@Composable
private fun TabMenu(
    isVisible: Boolean,
    backStack: NavBackStack<TitledNavKey>,
    versionsScreenKey: TitledNavKey?,
    canUpdateLoader: Boolean,
    isUpdateLoader: Boolean,
    modifier: Modifier = Modifier
) {
    val yOffset by swapAnimateDpAsState(
        targetValue = (-40).dp,
        swapIn = isVisible
    )

    //without automatic install support there is no "update / install loader" entry
    val items = if (canUpdateLoader) settingItems
    else settingItems.filter { it.key != NormalNavKey.Versions.UpdateLoader }
    val loaderTitle = if (isUpdateLoader) R.string.versions_update_loader else R.string.versions_install_loader

    OrityCategoryBar(
        items = items,
        selectedIndex = items.indexOfFirst { it.key === versionsScreenKey },
        onSelect = { item ->
            if (item.key == NormalNavKey.Versions.UpdateLoader) {
                NormalNavKey.Versions.UpdateLoader.title = androidText(loaderTitle)
            }
            backStack.navigateOnce(item.key)
        },
        label = { item ->
            stringResource(if (item.key == NormalNavKey.Versions.UpdateLoader) loaderTitle else item.textRes)
        },
        modifier = modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
    )
}

@Composable
private fun NavigationUI(
    modifier: Modifier = Modifier,
    key: NestedNavKey.VersionSettings,
    viewModel: UpdateLoaderViewModel,
    backScreenViewModel: ScreenBackStackViewModel,
    versionsScreenKey: TitledNavKey?,
    onCurrentKeyChange: (TitledNavKey?) -> Unit,
    backToMainScreen: () -> Unit,
    onExport: () -> Unit,
    version: Version,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val context = LocalContext.current
    val mainScreenKey = backScreenViewModel.mainScreen.currentKey

    val backStack = key.backStack
    val stackTopKey = backStack.lastOrNull()
    LaunchedEffect(stackTopKey) {
        onCurrentKeyChange(stackTopKey)
    }

    if (backStack.isNotEmpty()) {
        NavDisplay(
            backStack = backStack,
            modifier = modifier,
            onBack = {
                onBack(backStack)
            },
            transitionSpec = rememberTransitionSpec(),
            popTransitionSpec = rememberTransitionSpec(),
            entryProvider = entryProvider {
                entry<NormalNavKey.Versions.OverView> {
                    VersionOverViewScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        backToMainScreen = backToMainScreen,
                        onExport = onExport,
                        onOpenFolder = { folderPath ->
                            backScreenViewModel.mainScreen.navigateTo(
                                NormalNavKey.BuiltInFileManager(startPath = folderPath)
                            )
                        },
                        version = version,
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.Versions.Config> {
                    VersionConfigScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        version = version,
                        backToMainScreen = backToMainScreen,
                        onCheckVulkan = {
                            eventViewModel.sendEvent(
                                EventViewModel.Event.VulkanCheck
                            )
                        },
                        showToast = { text ->
                            eventViewModel.sendToast(text)
                        },
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.Versions.UpdateLoader> {
                    UpdateLoaderScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        backToMainScreen = backToMainScreen,
                        version = version
                    ) { diffs, info ->
                        if (viewModel.installOperation !is UpdateLoaderOperation.None) {
                            //不是待安装状态，拒绝此次安装
                            return@UpdateLoaderScreen
                        }
                        if (!NotificationManager.checkNotificationEnabled(context)) {
                            //警告通知权限
                            viewModel.installOperation = UpdateLoaderOperation.WarningForNotification(diffs, info)
                        } else {
                            viewModel.installOperation = UpdateLoaderOperation.Tip(diffs, info)
                        }
                    }
                }
                entry(NormalNavKey.Versions.ModsManager) {
                    ModsManagerScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        version = version,
                        backToMainScreen = backToMainScreen,
                        swapToDownload = {
                            backScreenViewModel.navigateToDownload(
                                targetScreen = backScreenViewModel.downloadModScreen
                            )
                        },
                        onSwapMoreInfo = { projectId, platform ->
                            backScreenViewModel.mainScreen.removeAndNavigateTo(
                                NestedNavKey.AssetInfo::class,
                                NestedNavKey.AssetInfo(platform, projectId, PlatformClasses.MOD)
                            )
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.Versions.SavesManager> {
                    SavesManagerScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        version = version,
                        backToMainScreen = backToMainScreen,
                        swapToDownload = {
                            backScreenViewModel.navigateToDownload(
                                targetScreen = backScreenViewModel.downloadSavesScreen
                            )
                        },
                        onQuickPlay = { version, saveName ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.PlaySave(
                                    version = version,
                                    saveName = saveName
                                )
                            )
                        },
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.Versions.ResourcePackManager> {
                    ResourcePackManageScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        version = version,
                        backToMainScreen = backToMainScreen,
                        swapToDownload =  {
                            backScreenViewModel.navigateToDownload(
                                targetScreen = backScreenViewModel.downloadResourcePackScreen
                            )
                        },
                        onSwapMoreInfo = { projectId, platform ->
                            backScreenViewModel.mainScreen.removeAndNavigateTo(
                                NestedNavKey.AssetInfo::class,
                                NestedNavKey.AssetInfo(platform, projectId, PlatformClasses.RESOURCE_PACK)
                            )
                        },
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.Versions.ShadersManager> {
                    ShadersManagerScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        version = version,
                        backToMainScreen = backToMainScreen,
                        swapToDownload = {
                            backScreenViewModel.navigateToDownload(
                                targetScreen = backScreenViewModel.downloadShadersScreen
                            )
                        },
                        onSwapMoreInfo = { projectId, platform ->
                            backScreenViewModel.mainScreen.removeAndNavigateTo(
                                NestedNavKey.AssetInfo::class,
                                NestedNavKey.AssetInfo(platform, projectId, PlatformClasses.SHADERS)
                            )
                        },
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.Versions.ScreenshotsManager> {
                    ScreenshotsManagerScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        version = version,
                        backToMainScreen = backToMainScreen,
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.Versions.ServerList> {
                    ServerListScreen(
                        mainScreenKey = mainScreenKey,
                        versionsScreenKey = versionsScreenKey,
                        version = version,
                        onQuickPlay = { version, address ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.PlayServer(
                                    version = version,
                                    address = address
                                )
                            )
                        },
                        backToMainScreen = backToMainScreen,
                    )
                }
            }
        )
    } else {
        Box(modifier)
    }
}

@Composable
private fun UpdateLoaderOperation(
    operation: UpdateLoaderOperation,
    changeOperation: (UpdateLoaderOperation) -> Unit,
    installer: GameInstaller?,
    onInstall: (GameDownloadInfo) -> Unit,
    onCancel: () -> Unit
) {
    when (operation) {
        is UpdateLoaderOperation.None -> {}
        is UpdateLoaderOperation.WarningForNotification -> {
            NotificationCheck(
                text = stringResource(R.string.notification_data_jvm_service_message),
                onGranted = {
                    changeOperation(UpdateLoaderOperation.Tip(operation.diffs, operation.info))
                },
                onIgnore = {
                    changeOperation(UpdateLoaderOperation.Tip(operation.diffs, operation.info))
                },
                onDismiss = {
                    changeOperation(UpdateLoaderOperation.None)
                }
            )
        }
        is UpdateLoaderOperation.Tip -> {
            val dismiss = {
                changeOperation(UpdateLoaderOperation.None)
            }
            OrityAlertDialog(
                onDismissRequest = dismiss,
                title = {
                    Text(text = stringResource(R.string.generic_tip))
                },
                text = {
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fadeEdge(state = scrollState)
                            .verticalScrollWithBar(state = scrollState),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = stringResource(R.string.versions_update_loader_diff_message))

                        //格式化差异文本
                        operation.diffs.list.forEach { diff ->
                            val modloader = diff.getLoader().displayName
                            val string = when (diff) {
                                is AddonDiffs.VersionChangeDiff -> {
                                    stringResource(R.string.versions_update_loader_diff_change, modloader, diff.original, diff.updateTo)
                                }
                                is AddonDiffs.RemoveDiff -> {
                                    stringResource(R.string.versions_update_loader_diff_remove, modloader)
                                }
                                is AddonDiffs.NewLoadDiff -> {
                                    stringResource(R.string.versions_update_loader_diff_load, modloader, diff.version)
                                }
                            }
                            Text(text = string)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onInstall(operation.info) }
                    ) {
                        MarqueeText(text = stringResource(R.string.generic_confirm))
                    }
                },
                dismissButton = {
                    Button(onClick = dismiss) {
                        MarqueeText(text = stringResource(R.string.generic_cancel))
                    }
                }
            )
        }
        is UpdateLoaderOperation.Install -> {
            if (installer != null) {
                val updateLoader by installer.tasksFlow.collectAsStateWithLifecycle()
                if (updateLoader.isNotEmpty()) {
                    //安装/变更加载器流程对话框
                    TitleTaskFlowDialog(
                        title = stringResource(R.string.versions_update_loader),
                        tasks = updateLoader,
                        onCancel = {
                            onCancel()
                            changeOperation(UpdateLoaderOperation.None)
                        }
                    )
                }
            }
        }
        is UpdateLoaderOperation.Error -> {
            val th = operation.th
            Logger.error(TAG, "Failed to download the game!", th)
            val message = when (th) {
                is HttpRequestTimeoutException, is SocketTimeoutException, is TimeoutException -> stringResource(R.string.error_timeout)
                is UnknownHostException, is UnresolvedAddressException -> stringResource(R.string.error_network_unreachable)
                is ConnectException -> stringResource(R.string.error_connection_failed)
                is SerializationException, is JsonSyntaxException -> stringResource(R.string.error_parse_failed)
                is CantFetchingOptiFineUrlException -> stringResource(R.string.download_install_error_cant_fetch_optifine_download_url)
                is JvmCrashException -> stringResource(R.string.download_install_error_jvm_crash, th.code)
                is DownloadFailedException -> stringResource(R.string.download_install_error_download_failed)
                else -> {
                    th.localizedMessage ?: th.message ?: th::class.qualifiedName ?: "Unknown error"
                }
            }
            val dismiss = {
                changeOperation(UpdateLoaderOperation.None)
            }
            OrityAlertDialog(
                onDismissRequest = dismiss,
                title = {
                    Text(text = stringResource(R.string.download_install_error_title))
                },
                text = {
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fadeEdge(state = scrollState)
                            .verticalScrollWithBar(state = scrollState),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = stringResource(R.string.versions_update_loader_error_message))
                        Text(text = message)
                    }
                },
                confirmButton = {
                    Button(onClick = dismiss) {
                        MarqueeText(text = stringResource(R.string.generic_confirm))
                    }
                }
            )
        }
    }
}