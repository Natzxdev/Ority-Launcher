/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Modifications Copyright (C) 2026 Natzxdev and Ority Team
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

package com.natzxdev.oritylauncher.game.launch

import android.content.Context
import com.google.gson.JsonObject
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.coroutine.Task
import com.natzxdev.oritylauncher.coroutine.TaskSystem
import com.natzxdev.oritylauncher.game.account.Account
import com.natzxdev.oritylauncher.game.account.AccountsManager
import com.natzxdev.oritylauncher.game.account.auth_server.ResponseException
import com.natzxdev.oritylauncher.game.account.isLocalAccount
import com.natzxdev.oritylauncher.game.account.microsoft.MinecraftProfileException
import com.natzxdev.oritylauncher.game.account.microsoft.NotPurchasedMinecraftException
import com.natzxdev.oritylauncher.game.account.microsoft.XboxLoginException
import com.natzxdev.oritylauncher.game.account.microsoft.toLocal
import com.natzxdev.oritylauncher.game.version.download.DownloadMode
import com.natzxdev.oritylauncher.game.version.download.MinecraftDownloader
import com.natzxdev.oritylauncher.game.version.installed.GraphicsApi
import com.natzxdev.oritylauncher.game.version.installed.Version
import com.natzxdev.oritylauncher.game.version.installed.VersionFolders
import com.natzxdev.oritylauncher.game.version.mod.AllModReader
import com.natzxdev.oritylauncher.ority.ExperimentalModeManager
import com.natzxdev.oritylauncher.ority.perf.OrityIdleTasks
import com.natzxdev.oritylauncher.ority.perf.OrityIntegrityCache
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.AndroidStringText
import com.natzxdev.oritylauncher.ui.activities.runGame
import com.natzxdev.oritylauncher.ui.androidText
import com.natzxdev.oritylauncher.utils.GSON
import com.natzxdev.oritylauncher.utils.file.readText
import com.natzxdev.oritylauncher.utils.logging.Logger
import com.natzxdev.oritylauncher.utils.network.isNetworkAvailable
import com.natzxdev.oritylauncher.utils.network.toLocal
import com.natzxdev.oritylauncher.viewmodel.ErrorViewModel
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException
import java.util.zip.ZipFile

private const val TAG = "LaunchGame"

object LaunchGame {
    var isLaunching: Boolean = false
        private set

    fun launchGame(
        context: Context,
        version: Version,
        exitActivity: () -> Unit,
        waitForVulkanChecker: suspend () -> Unit,
        submitError: (ErrorViewModel.ThrowableMessage) -> Unit
    ) {
        if (isLaunching) return
        val account = AccountsManager.currentAccountFlow.value ?: return
        isLaunching = true

        //检查是否联网，根据这个条件决定是否登录账号
        //以及，没有联网时，让微软账号、外置账号作为离线账号登录
        val hasNetwork = isNetworkAvailable(context)

        val downloadTask = createDownloadTask(
            context = context,
            version = version,
            account = account,
            exitActivity = exitActivity,
            waitForVulkanChecker = waitForVulkanChecker,
            submitError = submitError
        )
        fun startDownloadTask() {
            TaskSystem.submitTask(downloadTask) { isLaunching = false }
        }

        val loginTask = createLoginTask(
            context = context,
            hasNetwork = hasNetwork,
            account = account,
            submitError = submitError
        ) {
            startDownloadTask()
        }

        if (loginTask != null) {
            TaskSystem.submitTask(loginTask)
        } else {
            if (!hasNetwork && !account.isLocalAccount()) {
                //没联网时作为离线账号登录
                version.offlineAccountLogin = true
            }
            startDownloadTask()
        }
    }

    private fun createDownloadTask(
        context: Context,
        version: Version,
        account: Account,
        exitActivity: () -> Unit,
        waitForVulkanChecker: suspend () -> Unit,
        submitError: (ErrorViewModel.ThrowableMessage) -> Unit
    ): Task {
        //Ority: the user pressed Play, stop the idle pre-warm
        OrityIdleTasks.onPlayPressed()
        return MinecraftDownloader(
            context = context,
            version = version.getVersionInfo()?.minecraftVersion ?: version.getVersionName(),
            customName = version.getVersionName(),
            //Experimental Mode also skips the check while the files are unchanged since the last verified launch
            verifyIntegrity = !version.skipGameIntegrityCheck() && !ExperimentalModeManager.canSkipIntegrityCheck(version),
            mode = DownloadMode.VERIFY_AND_REPAIR,
            onCompletion = { task ->
                task.updateProgress(-1f)
                task.updateMessage(null)
                checkEnableTouchProxy(version)
                task.updateMessage(androidText(R.string.game_vulkan_check_title))
                checkVulkanCapabilities(version, waitForVulkanChecker)

                OrityIntegrityCache.flushAsync()

                //Experimental Mode: remember the verified state, then clean old caches/logs before the JVM starts
                ExperimentalModeManager.markVerified(version)
                ExperimentalModeManager.silentCleanup(version.getGameDir())

                runGame(context, version, account)
                exitActivity()
            },
            onError = { message ->
                submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.minecraft_download_failed),
                        message = androidText(message)
                    )
                )
            }
        ).getDownloadTask()
    }

    /**
     * 检查是否安装了 TouchController，安装后开启控制代理
     */
    private suspend fun checkEnableTouchProxy(version: Version) {
        val modsDir = VersionFolders.MOD.getDir(version.getGameDir())
        //The result is assigned (not only set to true), so removing the mod turns the proxy off again.
        //Experimental Mode answers from a cache while the mods folder is unchanged.
        version.enableTouchProxy = ExperimentalModeManager.hasTouchController(modsDir) {
            AllModReader(modsDir).readAllLocals().any { it.id == "touchcontroller" }
        }
    }

    private suspend fun checkVulkanCapabilities(
        version: Version,
        waitForVulkanChecker: suspend () -> Unit
    ) {
        if (!AllSettings.autoVulkanChecker.getValue()) return

        val api = version.getGraphicsApi()
        if (api == GraphicsApi.OPENGL) return

        //游戏可能使用Vulkan，检查版本是否为 26.2+
        val clientJar = version.getClientJar()
        if (clientJar.exists()) {
            val hasVulkan = runCatching {
                withContext(Dispatchers.IO) {
                    //在客户端中读取数据版本
                    ZipFile(clientJar).use { zip ->
                        zip.getEntry("version.json")
                            ?.readText(zip)
                            ?.let { GSON.fromJson(it, JsonObject::class.java) }
                            ?.let { json ->
                                //https://zh.minecraft.wiki/w/%E7%89%88%E6%9C%AC%E4%BF%A1%E6%81%AF%E6%96%87%E4%BB%B6%E6%A0%BC%E5%BC%8F
                                json.get("world_version")?.asInt
                            }
                    }?.let { worldVersion ->
                        //26.2-snapshot-1
                        worldVersion >= 4883
                    }
                } ?: false
            }.onFailure { e ->
                Logger.warning(TAG, "Unable to determine the data version of this client Jar, possibly due to an outdated version.", e)
            }.getOrDefault(false)

            if (hasVulkan) {
                //等待Vulkan检查完成
                waitForVulkanChecker()
            }
        }
    }

    private fun createLoginTask(
        context: Context,
        hasNetwork: Boolean,
        account: Account,
        submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
        onFinally: () -> Unit
    ): Task? {
        val needsRefresh = hasNetwork && System.currentTimeMillis() > account.expiresAt - 5 * 60 * 1000

        return if (needsRefresh) {
            AccountsManager.performLoginTask(
                context = context,
                account = account,
                onSuccess = { acc, _ ->
                    AccountsManager.suspendSaveAccount(acc)
                },
                onFailed = { error ->
                    val message: AndroidStringText = when (error) {
                        is NotPurchasedMinecraftException -> toLocal()
                        is MinecraftProfileException -> error.toLocal()
                        is XboxLoginException -> error.toLocal()
                        is ResponseException -> androidText(error.responseMessage)
                        is HttpRequestTimeoutException -> androidText(R.string.error_timeout)
                        is UnknownHostException, is UnresolvedAddressException -> androidText(R.string.error_network_unreachable)
                        is ConnectException -> androidText(R.string.error_connection_failed)
                        is io.ktor.client.plugins.ResponseException -> error.toLocal()
                        else -> {
                            Logger.error(TAG, "An unknown exception was caught!", error)
                            androidText(
                                error.localizedMessage ?: error.message ?: error::class.qualifiedName ?: "Unknown error"
                            )
                        }
                    }

                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(R.string.account_logging_in_failed),
                            message = message
                        )
                    )
                },
                onFinally = onFinally
            )
        } else {
            null
        }
    }
}
