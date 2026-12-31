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

package com.natzxdev.oritylauncher.ui.activities

import com.natzxdev.oritylauncher.ority.OrityExitReason
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.context.COPY_LABEL_LINK
import com.natzxdev.oritylauncher.coroutine.Task
import com.natzxdev.oritylauncher.coroutine.TaskSystem
import com.natzxdev.oritylauncher.game.control.ControlManager
import com.natzxdev.oritylauncher.game.plugin.PluginLoader
import com.natzxdev.oritylauncher.game.plugin.driver.DriverPluginManager
import com.natzxdev.oritylauncher.game.renderer.Renderers
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.ui.activities.EXTRA_LAUNCH_VERSION
import com.natzxdev.oritylauncher.ui.activities.EXTRA_OPEN_LOG
import com.natzxdev.oritylauncher.ui.activities.EXTRA_OPEN_SETTINGS
import com.natzxdev.oritylauncher.notification.NotificationManager
import com.natzxdev.oritylauncher.path.PathManager
import com.natzxdev.oritylauncher.path.URL_SUPPORT
import com.natzxdev.oritylauncher.ority.ExperimentalModeManager
import com.natzxdev.oritylauncher.ority.perf.OrityIdleTasks
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.AndroidStringText
import com.natzxdev.oritylauncher.ui.androidText
import com.natzxdev.oritylauncher.ui.base.BaseAppCompatActivity
import com.natzxdev.oritylauncher.ui.base.ObserveFullScreenSetting
import com.natzxdev.oritylauncher.ui.buildAppendedText
import com.natzxdev.oritylauncher.ui.components.SimpleAlertDialog
import com.natzxdev.oritylauncher.ui.screens.NestedNavKey
import com.natzxdev.oritylauncher.ui.screens.NormalNavKey
import com.natzxdev.oritylauncher.ui.screens.content.elements.Background
import com.natzxdev.oritylauncher.ui.screens.content.elements.LaunchGameOperation
import com.natzxdev.oritylauncher.ui.screens.content.navigateToLogView
import com.natzxdev.oritylauncher.ui.screens.content.navigateToWeb
import com.natzxdev.oritylauncher.ui.screens.main.MainScreen
import com.natzxdev.oritylauncher.ui.screens.main.crashlogs.LogShareMenu
import com.natzxdev.oritylauncher.ui.screens.main.crashlogs.LogShareMenuOperation
import com.natzxdev.oritylauncher.ui.screens.main.crashlogs.ShareLinkOperation
import com.natzxdev.oritylauncher.ui.theme.OrityLauncherTheme
import com.natzxdev.oritylauncher.ui.theme.feativals.FestivalEffects
import com.natzxdev.oritylauncher.ui.theme.showThemed
import com.natzxdev.oritylauncher.ui.toAndroidString
import com.natzxdev.oritylauncher.ui.vulkan_checker.VCOperation
import com.natzxdev.oritylauncher.ui.vulkan_checker.VulkanChecker
import com.natzxdev.oritylauncher.upgrade.TooFrequentOperationException
import com.natzxdev.oritylauncher.utils.compareLangTag
import com.natzxdev.oritylauncher.utils.copyText
import com.natzxdev.oritylauncher.utils.device.VulkanChecker
import com.natzxdev.oritylauncher.utils.festival.getTodayFestivals
import com.natzxdev.oritylauncher.utils.file.shareFile
import com.natzxdev.oritylauncher.utils.isChinese
import com.natzxdev.oritylauncher.utils.logging.Logger
import com.natzxdev.oritylauncher.utils.network.openLink
import com.natzxdev.oritylauncher.utils.network.openLinkInternal
import com.natzxdev.oritylauncher.utils.PlayerNoticeManager
import com.natzxdev.oritylauncher.utils.string.getMessageOrToString
import com.natzxdev.oritylauncher.viewmodel.BackgroundViewModel
import com.natzxdev.oritylauncher.viewmodel.ErrorViewModel
import com.natzxdev.oritylauncher.viewmodel.EventViewModel
import com.natzxdev.oritylauncher.viewmodel.HomePageOperation
import com.natzxdev.oritylauncher.viewmodel.HomePageViewModel
import com.natzxdev.oritylauncher.viewmodel.LaunchGameViewModel
import com.natzxdev.oritylauncher.viewmodel.LauncherUpgradeOperation
import com.natzxdev.oritylauncher.viewmodel.LauncherUpgradeViewModel
import com.natzxdev.oritylauncher.viewmodel.LocalHomePageViewModel
import com.natzxdev.oritylauncher.viewmodel.LogShareViewModel
import com.natzxdev.oritylauncher.viewmodel.LogsUploadViewModel
import com.natzxdev.oritylauncher.viewmodel.ModpackConfirmUseMobileDataOperation
import com.natzxdev.oritylauncher.viewmodel.ModpackImportOperation
import com.natzxdev.oritylauncher.viewmodel.ModpackImportViewModel
import com.natzxdev.oritylauncher.viewmodel.ModpackVersionNameOperation
import com.natzxdev.oritylauncher.viewmodel.ScreenBackStackViewModel
import com.natzxdev.oritylauncher.viewmodel.VulkanCheckerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private const val TAG = "MainActivity"

@AndroidEntryPoint
class MainActivity : BaseAppCompatActivity() {
    override fun isIgnoreNotch(): Boolean = AllSettings.launcherFullScreen.getValue()

    /**
     * 屏幕堆栈管理ViewModel
     */
    private val screenBackStackModel: ScreenBackStackViewModel by viewModels()

    /**
     * 启动游戏ViewModel
     */
    private val launchGameViewModel: LaunchGameViewModel by viewModels()

    /**
     * 错误信息ViewModel
     */
    private val errorViewModel: ErrorViewModel by viewModels()

    /**
     * 与Compose交互的事件ViewModel
     */
    val eventViewModel: EventViewModel by viewModels()

    /**
     * 启动器背景内容管理 ViewModel
     */
    val backgroundViewModel: BackgroundViewModel by viewModels()

    /**
     * 整合包导入 ViewModel
     */
    val modpackImportViewModel: ModpackImportViewModel by viewModels()

    /**
     * 启动器更新状态 ViewModel
     */
    val launcherUpgradeViewModel: LauncherUpgradeViewModel by viewModels()

    /**
     * 启动器自定义主页 ViewModel
     */
    val homePageViewModel: HomePageViewModel by viewModels()

    /**
     * 游戏日志分享菜单 ViewModel
     */
    private val logShareViewModel: LogShareViewModel by viewModels()

    /**
     * 游戏日志上传 ViewModel
     */
    private val logsUploadViewModel: LogsUploadViewModel by viewModels()

    /**
     * Vulkan检测状态 ViewModel
     */
    private val vulkanCheckerViewModel: VulkanCheckerViewModel by viewModels()

    /**
     * 是否开启捕获按键模式
     */
    private var isCaptureKey = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //处理外部导入
        val isImporting = handleImportIfNeeded(intent)

        //加载渲染器
        Renderers.init()
        //加载插件
        PluginLoader.loadAllPlugins(this, false)
        refreshData()

        //初始化通知管理（创建渠道）
        NotificationManager.initManager(this)

        //检查更新
        if (!isImporting && launcherUpgradeViewModel.operation == LauncherUpgradeOperation.None) {
            lifecycleScope.launch {
                launcherUpgradeViewModel.checkOnAppStart()
            }
        }

        //Experimental Mode: warm up the selected game version while the user is still on the dashboard
        lifecycleScope.launch {
            VersionsManager.currentVersion.collect { version ->
                if (version != null) ExperimentalModeManager.prewarm(version)
            }
        }

        //test build: report why the game process died, every time the launcher comes back
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                OrityExitReason.check(this@MainActivity)
            }
        }

        //Ority: low-priority idle work (endpoint pre-warm, CDS archive); cancelled when Play is pressed
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    kotlinx.coroutines.delay(4000)
                    OrityIdleTasks.onDashboardIdle()
                    kotlinx.coroutines.awaitCancellation()
                } finally {
                    //left RESUMED (screen off, another app, game started): stop the warm-up
                    OrityIdleTasks.onDashboardLeft()
                }
            }
        }

        //错误信息展示
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                errorViewModel.errorEvents.collect { tm ->
                    errorViewModel.showErrorDialog(
                        context = this@MainActivity,
                        tm = tm
                    )
                }
            }
        }

        //事件处理
        lifecycleScope.launch {
            eventViewModel.events.collect { event ->
                when (event) {
                    is EventViewModel.Event.Key.StartKeyCapture -> {
                        Logger.info("CollectEvent", "Start key capture!")
                        isCaptureKey = true
                    }
                    is EventViewModel.Event.Key.StopKeyCapture -> {
                        Logger.info("CollectEvent", "Stop key capture!")
                        isCaptureKey = false
                    }
                    is EventViewModel.Event.OpenLink -> {
                        val url = event.url
                        withContext(Dispatchers.Main) {
                            this@MainActivity.openLink(url)
                        }
                    }
                    is EventViewModel.Event.OpenWeb -> {
                        val url = event.url
                        withContext(Dispatchers.Main) {
                            screenBackStackModel.mainScreen.backStack.navigateToWeb(url)
                        }
                    }
                    is EventViewModel.Event.CheckUpdate -> {
                        checkUpdate()
                    }
                    is EventViewModel.Event.KeepScreen -> {
                        keepScreen(event.on)
                    }
                    is EventViewModel.Event.ImportControls -> {
                        importControlFiles(event.uris)
                    }
                    is EventViewModel.Event.DownloadPlugins -> {
                        showDownloadPlugins(event.link)
                    }
                    is EventViewModel.Event.Launch.Game -> {
                        launchGameViewModel.tryLaunch(event.version)
                    }
                    is EventViewModel.Event.Launch.PlayServer -> {
                        launchGameViewModel.quickPlayServer(event.version, event.address)
                    }
                    is EventViewModel.Event.Launch.PlaySave -> {
                        launchGameViewModel.quickPlaySave(event.version, event.saveName)
                    }
                    is EventViewModel.Event.LogShare.ShareGameLog -> {
                        val file = event.logFile
                        if (file.exists()) {
                            logsUploadViewModel.check(file)
                            logShareViewModel.openMenu(file)
                        }
                    }
                    is EventViewModel.Event.HomePage.Reload -> {
                        homePageViewModel.reloadPage(true)
                    }
                    is EventViewModel.Event.HomePage.GenDocPage -> {
                        if (homePageViewModel.isLocalExists()) {
                            //如果本地主页文件已存在，则警告用户是否进行覆盖
                            homePageViewModel.updateOperation(
                                HomePageOperation.WarningOverwrite
                            )
                        } else {
                            homePageViewModel.genDocPage(this@MainActivity)
                        }
                    }
                    is EventViewModel.Event.HomePage.Event -> {
                        val event0 = event.event
                        handleHomePageEvent(event0.key, event0.data)
                    }
                    is EventViewModel.Event.VulkanCheck -> {
                        checkVulkan()
                    }
                    is EventViewModel.Event.OpenSettings -> {
                        val key = when (event.target) {
                            "RENDERER" -> NormalNavKey.Settings.Renderer
                            "JAVA" -> NormalNavKey.Settings.JavaManager
                            else -> NormalNavKey.Settings.Game
                        }
                        screenBackStackModel.mainScreen.removeAndNavigateTo(
                            removes = screenBackStackModel.clearBeforeNavKeys,
                            screenKey = screenBackStackModel.settingsScreen
                        )
                        screenBackStackModel.settingsScreen.navigateTo(key)
                    }
                    is EventViewModel.Event.OpenLog -> {
                        screenBackStackModel.mainScreen.backStack.navigateToLogView(
                            logPath = event.path
                        )
                    }
                    else -> {
                        //忽略
                    }
                }
            }
        }

        val finishedGame = AllSettings.finishedGame
        val showSponsorship = AllSettings.showSponsorship

        val festivals = getTodayFestivals(
            containsChinese = isChinese(this@MainActivity)
        )

        setContent {
            OrityLauncherTheme(
                backgroundViewModel = backgroundViewModel,
                festivals = festivals
            ) {
                ObserveFullScreenSetting(AllSettings.launcherFullScreen.state)
                Box {
                    Background(
                        modifier = Modifier.fillMaxSize(),
                        viewModel = backgroundViewModel
                    )

                    CompositionLocalProvider(
                        LocalHomePageViewModel provides homePageViewModel
                    ) {
                        MainScreen(
                            screenBackStackModel = screenBackStackModel,
                            eventViewModel = eventViewModel,
                            modpackImportViewModel = modpackImportViewModel,
                            submitError = {
                                errorViewModel.showError(it)
                            }
                        )
                    }

                    //节日彩蛋效果层
                    FestivalEffects(
                        modifier = Modifier.fillMaxSize(),
                        festivals = festivals
                    )

                    //启动游戏操作流程
                    LaunchGameOperation(
                        activity = this@MainActivity,
                        eventViewModel = eventViewModel,
                        launchGameOperation = launchGameViewModel.launchGameOperation,
                        updateOperation = { launchGameViewModel.updateOperation(it) },
                        exitActivity = {
                            this@MainActivity.finish()
                        },
                        waitForVulkanChecker = vulkanCheckerViewModel::waitForVulkanChecker,
                        submitError = {
                            errorViewModel.showError(it)
                        },
                        toAccountManageScreen = { menu ->
                            screenBackStackModel.mainScreen.navigateTo(
                                screenKey = NormalNavKey.AccountManager(menu)
                            )
                        },
                        toVersionManageScreen = {
                            screenBackStackModel.mainScreen.removeAndNavigateTo(
                                remove = NestedNavKey.VersionSettings::class,
                                screenKey = NormalNavKey.VersionsManager
                            )
                        }
                    )
                }

                //显示赞助支持的小弹窗
                if (!isImporting && finishedGame.state >= 100 && showSponsorship.state) {
                    SimpleAlertDialog(
                        title = stringResource(R.string.about_sponsor),
                        text = stringResource(R.string.game_saponsorship_finished_game, finishedGame.state),
                        dismissText = stringResource(R.string.generic_close),
                        onDismiss = {
                            showSponsorship.save(false)
                        },
                        onConfirm = {
                            showSponsorship.save(false)
                            eventViewModel.sendEvent(
                                EventViewModel.Event.OpenLink(URL_SUPPORT)
                            )
                        }
                    )
                }

                ModpackImportOperation(
                    operation = modpackImportViewModel.importOperation,
                    changeOperation = { modpackImportViewModel.importOperation = it },
                    importer = modpackImportViewModel.importer,
                    onCancel = {
                        modpackImportViewModel.cancel()
                        lifecycleScope.launch {
                            keepScreen(false)
                        }
                    }
                )

                //用户确认版本名称 操作流程
                ModpackVersionNameOperation(
                    operation = modpackImportViewModel.versionNameOperation,
                    onConfirmVersionName = { name ->
                        modpackImportViewModel.confirmVersionName(name)
                    },
                    onCancel = {
                        modpackImportViewModel.cancel()
                    }
                )

                //用户确认使用移动网络 操作流程
                ModpackConfirmUseMobileDataOperation(
                    operation = modpackImportViewModel.confirmMobileDataOperation,
                    onConfirmUse = { use ->
                        modpackImportViewModel.confirmUseMobileData(use)
                    }
                )

                //启动器主页操作流程
                val homePageOp by homePageViewModel.pageOp.collectAsStateWithLifecycle()
                HomePageOperation(
                    operation = homePageOp,
                    onChange = {
                        homePageViewModel.updateOperation(it)
                    },
                    onGenDocPage = {
                        homePageViewModel.genDocPage(this@MainActivity)
                    }
                )

                //游戏日志分享菜单
                val logFile = logShareViewModel.currentLogFile
                if (logShareViewModel.showMenu && logFile != null) {
                    LogShareMenu(
                        operation = LogShareMenuOperation.ShowMenu,
                        onChange = { operation ->
                            if (operation == LogShareMenuOperation.None) {
                                logShareViewModel.closeMenu()
                            }
                        },
                        onView = {
                            screenBackStackModel.mainScreen.backStack.navigateToLogView(
                                logPath = logFile.absolutePath
                            )
                            logShareViewModel.closeMenu()
                        },
                        onShare = {
                            shareFile(this@MainActivity, logFile)
                            logShareViewModel.closeMenu()
                        },
                        canUpload = logsUploadViewModel.canUpload,
                        onUpload = {
                            logsUploadViewModel.operation = ShareLinkOperation.Tip
                            logShareViewModel.closeMenu()
                        }
                    )
                }

                ShareLinkOperation(
                    operation = logsUploadViewModel.operation,
                    onChange = { logsUploadViewModel.operation = it },
                    onUploadChancel = { logsUploadViewModel.cancel() },
                    onUpload = {
                        logFile?.let { file ->
                            logsUploadViewModel.upload(file) { link ->
                                openLink(link)
                                copyText(COPY_LABEL_LINK, link, this@MainActivity)
                            }
                        }
                    }
                )

                //检查更新操作流程
                LauncherUpgradeOperation(
                    operation = launcherUpgradeViewModel.operation,
                    onChanged = { launcherUpgradeViewModel.operation = it },
                    onIgnoredClick = { ver ->
                        AllSettings.lastIgnoredVersion.save(ver)
                    },
                    onLinkClick = { eventViewModel.sendEvent(EventViewModel.Event.OpenLink(it)) }
                )

                val vcOperation by vulkanCheckerViewModel.vcOperation.collectAsStateWithLifecycle()
                VulkanChecker(
                    operation = vcOperation,
                    onChange = {
                        vulkanCheckerViewModel.changeOperation(it)
                    },
                    startCheck = {
                        eventViewModel.sendEvent(EventViewModel.Event.VulkanCheck)
                    },
                    confirmResult = {
                        vulkanCheckerViewModel.resumeCont()
                        AllSettings.autoVulkanChecker.save(false)
                    }
                )

                PlayerNoticeDialog()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleImportIfNeeded(intent)
        // 重载渲染器
        Renderers.init(true)
        // 重载插件
        PluginLoader.loadAllPlugins(this, true)
    }

    /**
     * 检查设备 Vulkan 支持情况
     */
    private suspend fun checkVulkan() {
        val driver = DriverPluginManager.getDriver()
        val useTurnip = !(AllSettings.zinkPreferSystemDriver.getValue() || driver.isLauncher)

        withContext(Dispatchers.Main) {
            val result = if (useTurnip) {
                val tempDir = File(PathManager.DIR_CACHE, "vulkan_temp")
                VulkanChecker.checkCapabilities(null, driver.path, tempDir.absolutePath)
            } else {
                VulkanChecker.checkCapabilities(null, null, null)
            }
            vulkanCheckerViewModel.changeOperation(VCOperation.Result(result, useTurnip))
        }
    }

    /**
     * 检查启动器更新
     */
    private fun checkUpdate() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val success = launcherUpgradeViewModel.checkManually(
                    onInProgress = {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, getString(R.string.generic_in_progress), Toast.LENGTH_SHORT).show()
                        }
                    },
                    onIsLatest = {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, getString(R.string.upgrade_is_latest), Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                if (!success) throw RuntimeException()
            } catch (_: TooFrequentOperationException) {
                //太频繁了
                return@launch
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, getString(R.string.upgrade_get_remote_failed), Toast.LENGTH_SHORT).show()
                }
                return@launch
            }
        }
    }

    /**
     * 处理自定义主页的事件
     */
    private suspend fun handleHomePageEvent(
        key: String,
        data: String?
    ) {
        runCatching {
            when (key) {
                //浏览器内打开指定链接
                "url" -> {
                    data?.let { url ->
                        val trimmed = url.trim()
                        //防止 file://、intent:// 等危险 scheme
                        if (trimmed.startsWith("http://", ignoreCase = true) ||
                            trimmed.startsWith("https://", ignoreCase = true)
                        ) {
                            withContext(Dispatchers.Main) {
                                this@MainActivity.openLink(trimmed)
                            }
                        } else {
                            Logger.warning("HomePage", "Blocked unsafe URL from homepage event: $trimmed")
                        }
                    }
                }
                //检查启动器更新
                "check_update" -> checkUpdate()
                //启动当前选中的游戏版本
                "launch_game" -> {
                    val serverIp = data?.let { raw ->
                        runCatching {
                            val parms = raw.split("=", limit = 2)
                            if (parms.size == 2 && parms[0] == "server") {
                                parms[1].trim()
                            } else null
                        }.onFailure { e ->
                            Logger.warning("HomePage", "Failed to parse quick join server parameters: $raw", e)
                        }.getOrNull()
                    }
                    if (!serverIp.isNullOrEmpty()) {
                        //禁止控制字符与换行，防止注入命令行参数或配置文件
                        if (serverIp.none { it.code < 32 }) {
                            launchGameViewModel.tryPlayServer(serverIp)
                        } else {
                            Logger.warning("HomePage", "Invalid server address from homepage event: $serverIp")
                        }
                    } else {
                        launchGameViewModel.tryLaunch()
                    }
                }
                //复制指定文本
                "copy" -> {
                    data?.let { text ->
                        val trimmed = text.trim()
                        withContext(Dispatchers.Main) {
                            copyText(
                                null,
                                trimmed.take(10_000), //限制复制内容长度
                                this@MainActivity,
                                showToast = true
                            )
                        }
                    }
                }
                //刷新主页
                "refresh_page" -> homePageViewModel.reloadPage(true)
                //分享游戏日志
                "share_game_log" -> {
                    VersionsManager.currentVersion.value?.let { version ->
                        VersionsManager.getLatestLog(version).takeIf { it.exists() }
                    }?.let { logFile ->
                        withContext(Dispatchers.Main) {
                            logsUploadViewModel.check(logFile)
                            logShareViewModel.openMenu(logFile)
                        }
                    }
                }
                else -> {
                    Logger.warning("HomePage", "Unknown homepage event: key=$key, data=$data")
                }
            }
        }.onFailure { e ->
            Logger.warning("HomePage", "Failed to handle homepage event: key=$key, data=$data", e)
        }
    }

    /**
     * 是否保持屏幕不熄屏
     */
    private suspend fun keepScreen(on: Boolean) {
        withContext(Dispatchers.Main) {
            window?.apply {
                if (on) {
                    addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
    }

    /**
     * 弹出下载插件的链接提示对话框
     */
    private suspend fun showDownloadPlugins(link: EventViewModel.Event.DownloadPlugins.Links) {
        //匹配当前系统语言可见的网盘链接
        val locale = Locale.getDefault()
        val cloudDrive = link.cloudDrives.sortedByDescending {
            it.language.contains("_")
        }.find { drive ->
            locale.compareLangTag(drive.language)
        }

        withContext(Dispatchers.Main) {
            val builder = MaterialAlertDialogBuilder(this@MainActivity)
                .setTitle(R.string.plugin_download_title)
                .setMessage(R.string.plugin_download_summary)
                .setPositiveButton("Github") { dialog, _ ->
                    openLinkInternal(link.github)
                    dialog.dismiss()
                }

            cloudDrive?.link?.let { link ->
                builder.setNegativeButton(R.string.upgrade_cloud_drive) { dialog, _ ->
                    openLinkInternal(link)
                    dialog.dismiss()
                }
            }

            builder.showThemed()
        }
    }

    /**
     * 导入控制布局
     */
    private fun importControlFiles(uris: List<Uri>) {
        fun showError(
            title: AndroidStringText = androidText(R.string.control_manage_import_failed),
            message: AndroidStringText
        ) {
            errorViewModel.showError(
                ErrorViewModel.ThrowableMessage(
                    title = title,
                    message = message
                )
            )
        }
        TaskSystem.submitTask(
            Task.runTask(
                dispatcher = Dispatchers.IO,
                task = {
                    var done = false
                    uris.forEach { uri ->
                        val inputStream = contentResolver.openInputStream(uri) ?: run {
                            showError(message = androidText(R.string.multirt_runtime_import_failed_input_stream))
                            return@forEach
                        }
                        ControlManager.importControl(
                            inputStream = inputStream,
                            onSerializationError = {
                                showError(
                                    message = buildAppendedText {
                                        append(R.string.control_manage_import_failed_to_parse)
                                        append("\n")
                                        append(it.getMessageOrToString())
                                    }
                                )
                            },
                            catchedError =  {
                                showError(message = androidText(it.getMessageOrToString()))
                            },
                            onFinished = {
                                done = true
                            }
                        )
                    }
                    ControlManager.refresh()
                    if (done) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@MainActivity,
                                getString(R.string.generic_done),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )
        )
    }

    /**
     * 处理外部导入
     * @return 是否有导入任务正在进行中
     */
    private fun handleImportIfNeeded(intent: Intent?): Boolean {
        if (intent == null) return false

        val logPath = intent.getStringExtra(EXTRA_OPEN_LOG)
        if (logPath != null) {
            intent.removeExtra(EXTRA_OPEN_LOG)
            eventViewModel.sendEvent(EventViewModel.Event.OpenLog(logPath))
            return true
        }

        val settingsTarget = intent.getStringExtra(EXTRA_OPEN_SETTINGS)
        if (settingsTarget != null) {
            intent.removeExtra(EXTRA_OPEN_SETTINGS)
            eventViewModel.sendEvent(EventViewModel.Event.OpenSettings(settingsTarget))
            return true
        }

        val versionName = intent.getStringExtra(EXTRA_LAUNCH_VERSION)
        if (versionName != null) {
            intent.removeExtra(EXTRA_LAUNCH_VERSION)
            val version = VersionsManager.getVersion(versionName)
            if (version != null) {
                VersionsManager.saveVersion(version)
                launchGameViewModel.tryLaunch(version)
            }
            return true
        }

        val type = intent.getStringExtra(EXTRA_IMPORT_TYPE) ?: return false

        val importing = when (type) {
            IMPORT_TYPE_MODPACK -> handleModpackImport(intent)
            IMPORT_TYPE_CONTROLS -> handleControlsImport(intent)
            else -> false
        }

        intent.removeExtra(EXTRA_IMPORT_TYPE)
        return importing
    }

    /**
     * @return 是否已经触发了整合包导入程序
     */
    private fun handleModpackImport(intent: Intent): Boolean {
        val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_IMPORT_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_IMPORT_URI)
        }
        if (uri != null) {
            modpackImportViewModel.import(
                context = this@MainActivity,
                uri = uri,
                onStart = {
                    lifecycleScope.launch {
                        keepScreen(true)
                    }
                },
                onStop = {
                    lifecycleScope.launch {
                        keepScreen(false)
                    }
                }
            )
        }
        return uri != null
    }

    /**
     * @return 是否已经触发了控制布局导入程序
     */
    private fun handleControlsImport(intent: Intent): Boolean {
        val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_IMPORT_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_IMPORT_URI)
        }
        if (uri != null) {
            importControlFiles(listOf(uri))
        }
        return uri != null
    }

    override fun onResume() {
        super.onResume()
        ControlManager.checkDefaultAndRefresh(this@MainActivity)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (isCaptureKey) {
            Logger.info(TAG, "Capture key event: $event")
            eventViewModel.sendEvent(EventViewModel.Event.Key.OnKeyDown(event))
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}

@Composable
private fun PlayerNoticeDialog() {
    var content by remember { mutableStateOf("") }
    var isDismissed by remember { mutableStateOf(true) }

    suspend fun fetch() {
        val notice = PlayerNoticeManager.fetchNotice()
        if (notice.isNotEmpty()) {
            if (PlayerNoticeManager.isDismissed(notice)) {
                if (content != notice) {
                    isDismissed = false
                }
                content = notice
            } else {
                content = notice
                isDismissed = false
            }
        }
    }

    LaunchedEffect(Unit) {
        fetch()
        while (true) {
            delay(10_000)
            fetch()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            fetch()
        }
    }

    if (content.isNotEmpty() && !isDismissed) {
        SimpleAlertDialog(
            title = stringResource(R.string.generic_info),
            text = content,
            onDismiss = {
                PlayerNoticeManager.dismiss(content)
                isDismissed = true
            }
        )
    }
}