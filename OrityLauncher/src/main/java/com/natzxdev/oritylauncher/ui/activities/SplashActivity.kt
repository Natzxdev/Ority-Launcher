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

package com.natzxdev.oritylauncher.ui.activities

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import com.natzxdev.oritylauncher.game.plugin.PluginLoader
import com.natzxdev.oritylauncher.game.renderer.Renderers
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.SplashException
import com.natzxdev.oritylauncher.components.Components
import com.natzxdev.oritylauncher.components.InstallableItem
import com.natzxdev.oritylauncher.components.UnpackComponentsTask
import com.natzxdev.oritylauncher.components.jre.Jre
import com.natzxdev.oritylauncher.components.jre.UnpackJnaTask
import com.natzxdev.oritylauncher.components.jre.UnpackJreTask
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.base.BaseAppCompatActivity
import com.natzxdev.oritylauncher.ui.screens.splash.SplashScreen
import com.natzxdev.oritylauncher.ui.theme.OrityLauncherTheme
import com.natzxdev.oritylauncher.ui.theme.backgroundColor
import com.natzxdev.oritylauncher.ui.theme.onBackgroundColor
import com.natzxdev.oritylauncher.utils.logging.Logger
import com.natzxdev.oritylauncher.viewmodel.SplashBackStackViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

private const val TAG = "SplashActivity"

const val EXTRA_IMPORT_ACTION = "EXTRA_IMPORT_ACTION"
const val EXTRA_IMPORT_URI    = "EXTRA_IMPORT_URI"
const val EXTRA_IMPORT_TYPE   = "EXTRA_IMPORT_TYPE"
const val EXTRA_LAUNCH_VERSION = "EXTRA_LAUNCH_VERSION"
const val EXTRA_OPEN_LOG = "EXTRA_OPEN_LOG"
const val EXTRA_OPEN_SETTINGS = "EXTRA_OPEN_SETTINGS"

const val IMPORT_TYPE_MODPACK = "modpack"
const val IMPORT_TYPE_CONTROLS = "controls"
const val IMPORT_TYPE_UNKNOWN = "unknown"

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : BaseAppCompatActivity() {
    private val unpackItems: MutableList<InstallableItem> = ArrayList()
    private val finishedTaskCount = AtomicInteger(0)

    private val backStackViewModel: SplashBackStackViewModel by viewModels()

    @Volatile
    private var checksDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        //keep the system splash on screen while the checks run (off the main thread, in parallel)
        splash.setKeepOnScreenCondition { !checksDone }

        //renderers and plugins are needed by the main screen: load them now, in parallel with the checks,
        //instead of one after the other on the main thread later. Both calls are idempotent and synchronized,
        //so the main screen simply waits for them if they are not done yet.
        lifecycleScope.launch(Dispatchers.IO) {
            Renderers.init()
            PluginLoader.loadAllPlugins(applicationContext, false)
        }

        //log only, never blocks anything
        lifecycleScope.launch(Dispatchers.IO) {
            listAssetsPath("runtimes").forEach { filePath ->
                Logger.info(TAG, "The launcher contains the runtime environment: $filePath")
            }
        }

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                prepareUnpackItems()
            }
            checksDone = true

            if (checkTasksToMain()) return@launch

            setContent {
                OrityLauncherTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = backgroundColor(),
                        contentColor = onBackgroundColor()
                    ) {
                        SplashScreen(
                            startAllTask = { startAllTask() },
                            unpackItems = unpackItems,
                            screenViewModel = backStackViewModel
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        //若依赖未完成，忽略所有外部导入
        if (!checksDone || !areAllTasksFinished()) {
            Logger.info(TAG, "Import intent received but dependencies are not ready, ignoring.")
            return
        }

        if (isImportIntent(intent) && !isLauncherIntent(intent)) {
            handleImportIntent(intent)
            finish()
            return
        }

        val versionName = intent.getStringExtra(EXTRA_LAUNCH_VERSION)
        if (versionName != null) {
            val forward = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_LAUNCH_VERSION, versionName)
            }
            startActivity(forward)
            finish()
        }
    }

    /**
     * Builds the list of things to unpack and checks the state of each of them.
     * Every task does its own file/asset checks, so they run in parallel.
     */
    private suspend fun prepareUnpackItems() = coroutineScope {
        val componentItems = Components.entries.map { component ->
            async {
                val task = UnpackComponentsTask(this@SplashActivity, component)
                if (task.isCheckFailed()) null
                else InstallableItem(component.displayName, getString(component.summary), task)
            }
        }
        val jreItems = Jre.entries.map { jre ->
            async {
                val task = UnpackJreTask(this@SplashActivity, jre)
                if (task.isCheckFailed()) null
                else InstallableItem(jre.jreName, getString(jre.summary), task)
            }
        }
        val jnaItem = async {
            val task = UnpackJnaTask(this@SplashActivity)
            if (task.isCheckFailed()) null
            else InstallableItem("JNA", getString(R.string.unpack_screen_jna), task)
        }

        unpackItems.addAll((componentItems + jreItems + listOf(jnaItem)).awaitAll().filterNotNull())
        unpackItems.sort()

        unpackItems.map { item ->
            async {
                val state = item.task.checkState()
                item.updateState(state)
                if (state == InstallableItem.State.FINISHED) {
                    finishedTaskCount.incrementAndGet()
                }
            }
        }.awaitAll()
    }

    private fun listAssetsPath(root: String): List<String> {
        return buildList {
            val rootFiles = runCatching {
                assets.list(root)?.takeIf { it.isNotEmpty() }
            }.getOrNull()
            if (rootFiles != null) {
                rootFiles.forEach { child ->
                    val childPath = "$root/$child"
                    val childFiles = runCatching {
                        assets.list(childPath)?.takeIf { it.isNotEmpty() }
                    }.getOrNull()

                    if (childFiles != null) {
                        addAll(listAssetsPath(childPath))
                    } else {
                        add(childPath)
                    }
                }
            } else {
                add(root)
            }
        }
    }

    private fun startAllTask() {
        lifecycleScope.launch {
            val jobs = unpackItems
                .filter {
                    val state = it.state.value
                    state == InstallableItem.State.NOT_STARTED ||
                    state == InstallableItem.State.PENDING
                }
                .map { item ->
                    launch(Dispatchers.IO) {
                        item.updateState(InstallableItem.State.RUNNING)
                        runCatching {
                            item.task.run()
                        }.onFailure {
                            throw SplashException(it)
                        }
                        finishedTaskCount.incrementAndGet()
                        item.updateState(InstallableItem.State.FINISHED)
                    }
                }
            jobs.joinAll()
        }.invokeOnCompletion {
            AllSettings.javaRuntime.apply {
                //检查并设置默认的Java环境
                if (getValue().isEmpty()) save(Jre.JRE_8.jreName)
            }
            swapToMain()
        }
    }

    private fun checkTasksToMain(): Boolean {
        if (!areAllTasksFinished()) return false

        Logger.info(TAG, "All content that needs to be extracted is already the latest version!")

        if (isImportIntent(intent) && !isLauncherIntent(intent)) {
            val success = handleImportIntent(intent)
            if (success) {
                finish()
                return true
            }
        }

        swapToMain()
        return true
    }

    private fun swapToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        //no window animation between the two activities: it was one of the visible "blinks"
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
        finish()
    }



    private fun handleImportIntent(source: Intent): Boolean {
        if (!isImportIntent(source)) return false

        val uri: Uri? = when (source.action) {
            Intent.ACTION_SEND -> {
                source.clipData?.getItemAt(0)?.uri
                    ?: @Suppress("DEPRECATION") source.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            Intent.ACTION_VIEW -> source.data
            else -> null
        }

        if (uri == null) {
            Logger.warning(TAG, "No valid import Uri found")
            return false
        } else {
            try {
                //可持久化访问授权
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
                Logger.warning(TAG, "No persistable permission granted for $uri")
            }
        }

        val forward = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

            putExtra(EXTRA_IMPORT_ACTION, source.action)
            putExtra(EXTRA_IMPORT_URI, uri)
            putExtra(EXTRA_IMPORT_TYPE, resolveImportType(source))
        }

        startActivity(forward)
        return true
    }

    /**
     * 根据 AndroidManifest 内为 activity-alias 配置的 meta-data 来判断导入类型
     */
    private fun resolveImportType(intent: Intent): String {
        val comp = intent.component ?: return IMPORT_TYPE_UNKNOWN
        val info = packageManager.getActivityInfo(comp, PackageManager.GET_META_DATA)
        return info.metaData?.getString("import_type") ?: IMPORT_TYPE_UNKNOWN
    }

    private fun isLauncherIntent(intent: Intent?): Boolean {
        if (intent == null) return false
        return intent.action == Intent.ACTION_MAIN &&
                intent.categories?.contains(Intent.CATEGORY_LAUNCHER) == true
    }

    private fun isImportIntent(intent: Intent?): Boolean {
        val comp = intent?.component ?: return false
        val info = packageManager.getActivityInfo(comp, PackageManager.GET_META_DATA)
        return info.metaData?.getString("import_type") != null
    }

    private fun areAllTasksFinished(): Boolean {
        return finishedTaskCount.get() >= unpackItems.size
    }
}