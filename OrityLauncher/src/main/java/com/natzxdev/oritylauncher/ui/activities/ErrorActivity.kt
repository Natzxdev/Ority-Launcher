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

import com.natzxdev.oritylauncher.ority.OrityFocusMode
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import com.natzxdev.oritylauncher.game.crash_analysis.CrashPatternParser
import com.natzxdev.oritylauncher.ority.ai.OrityAiAnalyzer
import com.natzxdev.oritylauncher.ority.ui.AiUiState
import com.natzxdev.oritylauncher.ority.ui.OrityAiCrashCard
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.game.crash_analysis.CrashReport
import com.natzxdev.oritylauncher.game.crash_analysis.ModAutoInstaller
import kotlinx.coroutines.launch
import java.net.URLEncoder
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.natzxdev.oritylauncher.ority.ExperimentalModeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jakewharton.processphoenix.ProcessPhoenix
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.context.COPY_LABEL_LINK
import com.natzxdev.oritylauncher.game.crash_analysis.CrashAnalyzer
import com.natzxdev.oritylauncher.game.crash_analysis.CrashContext
import com.natzxdev.oritylauncher.game.crash_analysis.CrashTip
import com.natzxdev.oritylauncher.game.crash_analysis.ModScanner
import com.natzxdev.oritylauncher.game.crash_analysis.Severity
import com.natzxdev.oritylauncher.path.PathManager
import com.natzxdev.oritylauncher.ui.base.BaseAppCompatActivity
import com.natzxdev.oritylauncher.ui.screens.main.ErrorScreen
import com.natzxdev.oritylauncher.ui.screens.main.crashlogs.ShareLinkOperation
import com.natzxdev.oritylauncher.ui.theme.OrityLauncherTheme
import com.natzxdev.oritylauncher.ui.theme.backgroundColor
import com.natzxdev.oritylauncher.ui.theme.onBackgroundColor
import com.natzxdev.oritylauncher.utils.copyText
import com.natzxdev.oritylauncher.utils.file.shareFile
import com.natzxdev.oritylauncher.utils.getParcelableSafely
import com.natzxdev.oritylauncher.utils.getSerializableSafely
import com.natzxdev.oritylauncher.utils.network.openLink
import com.natzxdev.oritylauncher.utils.string.throwableToString
import com.natzxdev.oritylauncher.viewmodel.LogsUploadViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.parcelize.Parcelize
import java.io.File

private const val BUNDLE_EXIT_TYPE = "BUNDLE_EXIT_TYPE"
private const val BUNDLE_THROWABLE = "BUNDLE_THROWABLE"
private const val BUNDLE_JVM_CRASH = "BUNDLE_JVM_CRASH"
private const val BUNDLE_CAN_RESTART = "BUNDLE_CAN_RESTART"
private const val EXIT_JVM = "EXIT_JVM"
private const val EXIT_LAUNCHER = "EXIT_LAUNCHER"
private const val LOG_TAIL_LINES = 120

fun showExitMessage(
    context: Context,
    code: Int,
    isSignal: Boolean,
    logPath: String,
    gameHome: String = "",
    allocatedRamMb: Int = 0,
    renderer: String = "",
    javaVersion: String = System.getProperty("java.version") ?: ""
) {
    OrityFocusMode.release()
    val intent = Intent(context, ErrorActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(BUNDLE_EXIT_TYPE, EXIT_JVM)
        putExtra(BUNDLE_JVM_CRASH, JvmCrash(code, isSignal, logPath, gameHome, allocatedRamMb, renderer, javaVersion))
    }
    context.startActivity(intent)
}

@Parcelize
private data class JvmCrash(
    val code: Int,
    val isSignal: Boolean,
    val logPath: String,
    val gameHome: String = "",
    val allocatedRamMb: Int = 0,
    val renderer: String = "",
    val javaVersion: String = ""
): Parcelable

@AndroidEntryPoint
class ErrorActivity : BaseAppCompatActivity() {

    /**
     * 游戏崩溃日志上传逻辑管理 ViewModel
     */
    private val viewModel: LogsUploadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val extras = intent.extras ?: return runFinish()
        extras.classLoader = javaClass.classLoader

        val exitType = extras.getString(BUNDLE_EXIT_TYPE, EXIT_LAUNCHER)

        val jvmCrash: JvmCrash? = if (exitType == EXIT_JVM) {
            extras.getParcelableSafely(BUNDLE_JVM_CRASH, JvmCrash::class.java)
        } else null

        val errorMessage = when (exitType) {
            EXIT_JVM -> {
                val crash = jvmCrash ?: return runFinish()
                val messageResId = if (crash.isSignal) R.string.crash_singnal_message else R.string.crash_exit_message
                val message = getString(messageResId, crash.code)
                val messageBody = getString(R.string.crash_exit_note)
                ErrorMessage(
                    message = message,
                    messageBody = messageBody,
                    crashType = CrashType.GAME_CRASH,
                    logFile = File(crash.logPath).also { file ->
                        viewModel.check(file)
                    }
                )
            }
            else -> {
                val throwable = extras.getSerializableSafely(BUNDLE_THROWABLE, Throwable::class.java) ?: return runFinish()
                val message = getString(R.string.crash_launcher_message)
                val messageBody = throwableToString(throwable)
                ErrorMessage(
                    message = message,
                    messageBody = messageBody,
                    crashType = CrashType.LAUNCHER_CRASH,
                    logFile = PathManager.FILE_CRASH_REPORT
                )
            }
        }

        val logFile = errorMessage.logFile
        val canRestart: Boolean = extras.getBoolean(BUNDLE_CAN_RESTART, true)
        val logExists = logFile.exists() && logFile.isFile

        //Reading the whole log and opening every mod jar can take seconds on a big modpack,
        //so the analysis runs off the main thread and the screen fills in when it is ready.
        var crashReports by mutableStateOf<List<CrashReport>>(emptyList())
        var logTail by mutableStateOf("")
        var crashTips by mutableStateOf<List<CrashTip>>(emptyList())
        var aiState by mutableStateOf<AiUiState?>(null)
        var aiContext by mutableStateOf<CrashContext?>(null)
        val aiLanguage = resources.configuration.locales[0].toLanguageTag()
        val runAi: (CrashContext) -> Unit = { ctx ->
            aiState = AiUiState.Loading
            lifecycleScope.launch {
                val res = OrityAiAnalyzer.analyze(ctx, cacheDir, aiLanguage)
                aiState = res.fold(
                    onSuccess = { AiUiState.Done(it) },
                    onFailure = { AiUiState.Failed((it.message ?: it.javaClass.simpleName).take(400)) }
                )
            }
        }
        if (jvmCrash != null && logExists) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val logContent = logFile.readText()
                    val mods = ModScanner.scanMods(jvmCrash.gameHome)
                    val crashCtx = CrashContext(
                        exitCode = jvmCrash.code,
                        isSignal = jvmCrash.isSignal,
                        allocatedRamMb = jvmCrash.allocatedRamMb,
                        renderer = jvmCrash.renderer,
                        javaVersion = jvmCrash.javaVersion,
                        gameHome = jvmCrash.gameHome,
                        logContent = logContent,
                        mods = mods
                    )
                    crashReports = try {
                        CrashPatternParser.parse(crashCtx)
                    } catch (_: Exception) {
                        emptyList()
                    }
                    logTail = logContent.lineSequence().toList().takeLast(LOG_TAIL_LINES).joinToString("\n")
                    crashTips = CrashAnalyzer.analyze(crashCtx)
                    aiContext = crashCtx
                    if (AllSettings.aiCrashEnabled.getValue()) {
                        withContext(Dispatchers.Main) { runAi(crashCtx) }
                    }
                } catch (_: Exception) {
                    //The crash screen still works without the analysis
                }
            }
        }

        val gameHome = jvmCrash?.gameHome.orEmpty()
        val aiMode = jvmCrash != null && logExists && AllSettings.aiCrashEnabled.getValue()
        val copyLog: () -> Unit = {
            lifecycleScope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching { logFile.readText().takeLast(120_000) }.getOrDefault("")
                }
                if (text.isNotEmpty()) copyText("log", text, this@ErrorActivity)
            }
        }

        setContent {
            OrityLauncherTheme {
                ShareLinkOperation(
                    operation = viewModel.operation,
                    onChange = { viewModel.operation = it },
                    onUploadChancel = { viewModel.cancel() },
                    onUpload = {
                        viewModel.upload(logFile) { link ->
                            openLink(link)
                            copyText(COPY_LABEL_LINK, link, this@ErrorActivity)
                        }
                    }
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = backgroundColor(),
                    contentColor = onBackgroundColor()
                ) {
                    ErrorScreen(
                        crashType = errorMessage.crashType,
                        shareLogs = logExists,
                        canUpload = viewModel.canUpload,
                        canRestart = canRestart,
                        onShowLogsClick = {
                            if (logExists) {
                                startActivity(
                                    Intent(this@ErrorActivity, MainActivity::class.java).apply {
                                        putExtra(EXTRA_OPEN_LOG, logFile.absolutePath)
                                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    }
                                )
                            }
                        },
                        onShareLogsClick = {
                            if (logExists) {
                                shareFile(this@ErrorActivity, logFile)
                            }
                        },
                        onUploadClick = {
                            viewModel.operation = ShareLinkOperation.Tip
                        },
                        onRestartClick = {
                            ProcessPhoenix.triggerRebirth(this@ErrorActivity)
                        },
                        onExitClick = { finish() },
                        onOrientationChanged = {
                            this@ErrorActivity.requestedOrientation = it
                        },
                    ) {
                        //With the AI analyzer on, the generic "check the log" text is replaced by the AI card
                        if (!aiMode) {
                            Text(
                                text = errorMessage.message,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = errorMessage.messageBody,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        //Experimental Mode was on during this crash: offer to turn it off and try again
                        if (jvmCrash != null && ExperimentalModeManager.isEnabled()) {
                            ExperimentalCrashCard(
                                onDisableAndRetry = {
                                    ExperimentalModeManager.disable()
                                    ProcessPhoenix.triggerRebirth(this@ErrorActivity)
                                }
                            )
                        }
                        aiState?.let { ai ->
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            OrityAiCrashCard(
                                state = ai,
                                gameHome = gameHome,
                                onRetry = { aiContext?.let(runAi) },
                                onOpenSettings = { target ->
                                    startActivity(
                                        Intent(this@ErrorActivity, MainActivity::class.java).apply {
                                            putExtra(EXTRA_OPEN_SETTINGS, target.name)
                                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                        }
                                    )
                                },
                                onDisableExperimental = {
                                    ExperimentalModeManager.disable()
                                    ProcessPhoenix.triggerRebirth(this@ErrorActivity)
                                },
                                onRestart = { ProcessPhoenix.triggerRebirth(this@ErrorActivity) },
                                onOpenLink = { openLink(it) },
                                onCopyLog = if (logExists) copyLog else null
                            )
                        }
                        //The AI replaces the raw crash detail and the local analysis; players copy the log if the AI is wrong
                        val localVisible = !aiMode
                        if (localVisible && crashReports.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            CrashReportsSection(
                                reports = crashReports,
                                gameHome = gameHome,
                                logTail = "",
                                onRestart = { ProcessPhoenix.triggerRebirth(this@ErrorActivity) }
                            )
                        }
                        if (localVisible && crashTips.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            CrashTipsSection(tips = crashTips)
                        }
                    }
                }
            }
        }
    }

    private data class ErrorMessage(
        val message: String,
        val messageBody: String,
        val crashType: CrashType,
        val logFile: File
    )

    private sealed interface InstallUi {
        data object Idle : InstallUi
        data object Working : InstallUi
        data class Done(val text: String) : InstallUi
        data class NotFound(val text: String) : InstallUi
        data class Failed(val text: String) : InstallUi
    }

    @Composable
    private fun ColumnScope.ExperimentalCrashCard(onDisableAndRetry: () -> Unit) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.crash_experimental_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = stringResource(R.string.crash_experimental_message),
                    style = MaterialTheme.typography.bodySmall
                )
                Button(onClick = onDisableAndRetry) {
                    Text(text = stringResource(R.string.crash_experimental_action))
                }
            }
        }
    }

    @Composable
    private fun ColumnScope.CrashReportsSection(
        reports: List<CrashReport>,
        gameHome: String,
        logTail: String,
        onRestart: () -> Unit
    ) {
        Text(
            text = stringResource(R.string.crash_report_section_title),
            style = MaterialTheme.typography.titleSmall
        )
        reports.forEach { report ->
            CrashReportCard(report = report, gameHome = gameHome, onRestart = onRestart)
        }
        if (logTail.isNotEmpty()) {
            CrashLogDetail(logTail)
        }
    }

    @Composable
    private fun CrashReportCard(report: CrashReport, gameHome: String, onRestart: () -> Unit) {
        val scope = rememberCoroutineScope()
        var state by remember { mutableStateOf<InstallUi>(InstallUi.Idle) }
        val mod = report.actionMod

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(report.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    report.modBadge?.let { badge ->
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(report.descriptionRes, *report.descriptionArgs.toTypedArray()),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "→ " + stringResource(report.suggestionRes, *report.suggestionArgs.toTypedArray()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                if (mod != null) {
                    val curseForgeUrl = "https://www.curseforge.com/minecraft/search?search=" +
                            URLEncoder.encode(mod.displayName, "UTF-8")
                    val startInstall: () -> Unit = {
                        state = InstallUi.Working
                        scope.launch {
                            state = when (val result = ModAutoInstaller.install(mod, gameHome)) {
                                is ModAutoInstaller.Result.Success -> InstallUi.Done(
                                    getString(
                                        if (result.backedUp) R.string.crash_report_result_success_backup
                                        else R.string.crash_report_result_success,
                                        result.fileName
                                    )
                                )
                                ModAutoInstaller.Result.NotFound -> InstallUi.NotFound(
                                    getString(R.string.crash_report_result_not_found, mod.displayName)
                                )
                                is ModAutoInstaller.Result.Failed -> InstallUi.Failed(
                                    getString(R.string.crash_report_result_failed, result.message)
                                )
                            }
                        }
                    }

                    when (val current = state) {
                        InstallUi.Idle, InstallUi.Working -> Button(
                            onClick = startInstall,
                            enabled = current == InstallUi.Idle
                        ) {
                            Text(
                                text = if (current == InstallUi.Idle)
                                    stringResource(R.string.crash_report_action_download, mod.displayName)
                                else stringResource(R.string.crash_report_action_downloading)
                            )
                        }
                        is InstallUi.Done -> {
                            Text(text = current.text, style = MaterialTheme.typography.bodySmall)
                            Button(onClick = onRestart) {
                                Text(text = stringResource(R.string.crash_report_action_restart))
                            }
                        }
                        is InstallUi.NotFound -> {
                            Text(text = current.text, style = MaterialTheme.typography.bodySmall)
                            Button(onClick = { openLink(curseForgeUrl) }) {
                                Text(text = stringResource(R.string.crash_report_action_curseforge))
                            }
                        }
                        is InstallUi.Failed -> {
                            Text(
                                text = current.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = startInstall) {
                                    Text(text = stringResource(R.string.crash_report_action_download, mod.displayName))
                                }
                                TextButton(onClick = { openLink(curseForgeUrl) }) {
                                    Text(text = stringResource(R.string.crash_report_action_curseforge))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ColumnScope.CrashLogDetail(logTail: String) {
        var expanded by remember { mutableStateOf(false) }
        TextButton(onClick = { expanded = !expanded }) {
            Text(
                text = stringResource(
                    if (expanded) R.string.crash_report_log_hide else R.string.crash_report_log_show
                )
            )
        }
        if (expanded) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = logTail,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    modifier = Modifier
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(8.dp)
                )
            }
        }
    }

    @Composable
    private fun ColumnScope.CrashTipsSection(tips: List<CrashTip>) {
        val mainCrash = tips.filter { it.severity == Severity.ERROR }
        val foundErrors = tips.filter { it.severity != Severity.ERROR }

        if (mainCrash.isNotEmpty()) {
            Text(
                text = getString(R.string.crash_analysis_main_crash, mainCrash.size),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.error
            )
            mainCrash.forEach { tip ->
                CrashTipItem(tip)
            }
        }

        if (foundErrors.isNotEmpty()) {
            if (mainCrash.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            }
            Text(
                text = getString(R.string.crash_analysis_found_errors, foundErrors.size),
                style = MaterialTheme.typography.titleSmall
            )
            foundErrors.forEach { tip ->
                CrashTipItem(tip)
            }
        }
    }

    @Composable
    private fun ColumnScope.CrashTipItem(tip: CrashTip) {
        val severityColor = when (tip.severity) {
            Severity.ERROR -> MaterialTheme.colorScheme.error
            Severity.WARNING -> MaterialTheme.colorScheme.tertiary
            Severity.INFO -> MaterialTheme.colorScheme.primary
        }
        Text(
            text = tip.title,
            style = MaterialTheme.typography.labelLarge,
            color = severityColor
        )
        Text(
            text = tip.description,
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = "→ ${tip.solution}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * 崩溃类型
 */
enum class CrashType(val textRes: Int) {
    /**
     * 启动器崩溃
     */
    LAUNCHER_CRASH(R.string.crash_type_launcher),

    /**
     * 游戏运行崩溃
     */
    GAME_CRASH(R.string.crash_type_game)
}

/**
 * 启动软件崩溃信息页面
 */
fun showLauncherCrash(context: Context, throwable: Throwable, canRestart: Boolean = true) {
    OrityFocusMode.release()
    val intent = Intent(context, ErrorActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(BUNDLE_EXIT_TYPE, EXIT_LAUNCHER)
        putExtra(BUNDLE_THROWABLE, throwable)
        putExtra(BUNDLE_CAN_RESTART, canRestart)
    }
    context.startActivity(intent)
}