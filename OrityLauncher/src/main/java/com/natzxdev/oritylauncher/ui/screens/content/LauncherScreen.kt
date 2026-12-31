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
import com.natzxdev.oritylauncher.ority.ui.OrityRoundButton
import com.natzxdev.oritylauncher.ority.ui.OrityHomeDoll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.natzxdev.oritylauncher.game.account.Account
import kotlin.math.roundToInt
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import com.natzxdev.oritylauncher.ority.ui.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.natzxdev.oritylauncher.BuildConfig
import com.natzxdev.oritylauncher.BuildKeys
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.account.AccountsManager
import com.natzxdev.oritylauncher.game.version.installed.Version
import com.natzxdev.oritylauncher.game.version.installed.VersionsManager
import com.natzxdev.oritylauncher.ui.base.BaseScreen
import com.natzxdev.oritylauncher.ui.components.BackgroundCard
import com.natzxdev.oritylauncher.ority.ui.OrityAccountPill
import com.natzxdev.oritylauncher.ority.ui.OrityInfoButton
import com.natzxdev.oritylauncher.ority.ui.OrityLatestLogChip
import com.natzxdev.oritylauncher.ui.screens.navigateOnce
import com.natzxdev.oritylauncher.ui.components.MarkdownView
import com.natzxdev.oritylauncher.ui.components.MarqueeText
import com.natzxdev.oritylauncher.ui.components.ScalingActionButton
import com.natzxdev.oritylauncher.ui.components.defaultMarkdownConfig
import com.iffly.compose.markdown.config.MarkdownRenderConfig
import com.iffly.compose.markdown.style.ListTheme
import com.iffly.compose.markdown.style.MarkdownTheme
import com.natzxdev.oritylauncher.ui.screens.NestedNavKey
import com.natzxdev.oritylauncher.ui.screens.NormalNavKey
import com.natzxdev.oritylauncher.ui.screens.TitledNavKey
import com.natzxdev.oritylauncher.ui.screens.content.elements.AccountAvatar
import com.natzxdev.oritylauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.natzxdev.oritylauncher.ui.screens.content.elements.AboutDialog
import com.natzxdev.oritylauncher.ui.screens.content.elements.SideBar
import com.natzxdev.oritylauncher.ui.screens.content.elements.VersionIconImage
import com.natzxdev.oritylauncher.ui.screens.game.elements.PerformanceSettingsDialog
import com.natzxdev.oritylauncher.ui.screens.game.elements.PerformanceSettingsOperation
import com.natzxdev.oritylauncher.ui.screens.main.custom_home.MarkdownBlock
import com.natzxdev.oritylauncher.ui.screens.main.custom_home.customHomePage
import com.natzxdev.oritylauncher.ui.theme.cardColor
import com.natzxdev.oritylauncher.ui.screens.navigateTo
import com.natzxdev.oritylauncher.ui.screens.removeAndNavigateTo
import com.natzxdev.oritylauncher.utils.animation.swapAnimateDpAsState
import com.natzxdev.oritylauncher.viewmodel.HomePageState
import com.natzxdev.oritylauncher.viewmodel.LocalHomePageViewModel
import com.natzxdev.oritylauncher.viewmodel.ScreenBackStackViewModel

@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onOpenLink: (String) -> Unit,
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit,
    onNavigateToLog: (String) -> Unit = {},
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
        val toAccountManageScreen: () -> Unit = {
            backStackViewModel.mainScreen.navigateTo(
                screenKey = NormalNavKey.AccountManager(FirstLoginMenu.NONE)
            )
        }
        val toVersionManageScreen: () -> Unit = {
            backStackViewModel.mainScreen.removeAndNavigateTo(
                remove = NestedNavKey.VersionSettings::class,
                screenKey = NormalNavKey.VersionsManager
            )
        }
        val toVersionSettingsScreen: () -> Unit = {
            VersionsManager.currentVersion.value?.let { version ->
                navigateToVersions(version)
            }
        }
        val toMultiplayerScreen: () -> Unit = {
            backStackViewModel.mainScreen.removeAndNavigateTo(
                removes = backStackViewModel.clearBeforeNavKeys,
                screenKey = NormalNavKey.Multiplayer
            )
        }
        val toAboutScreen: () -> Unit = {
            backStackViewModel.settingsScreen.navigateOnce(NormalNavKey.Settings.AboutInfo)
            backStackViewModel.settingsScreen.currentKey = NormalNavKey.Settings.AboutInfo
            backStackViewModel.mainScreen.removeAndNavigateTo(
                removes = backStackViewModel.clearBeforeNavKeys,
                screenKey = backStackViewModel.settingsScreen
            )
        }

        var showAboutDialog by remember { mutableStateOf(false) }
        var performanceSettingsState by remember { mutableStateOf<PerformanceSettingsOperation>(PerformanceSettingsOperation.None) }

        if (showAboutDialog) {
            AboutDialog(onDismissRequest = { showAboutDialog = false })
        }

        PerformanceSettingsDialog(
            operation = performanceSettingsState,
            onDismissRequest = { performanceSettingsState = PerformanceSettingsOperation.None }
        )

        Box(modifier = Modifier.fillMaxSize()) {
            //collapsible side panel, exactly where it was (below the 40dp top bar area)
            SideBar(
                modifier = Modifier
                    .padding(start = 12.dp, top = 52.dp, bottom = 12.dp),
                isVisible = isVisible,
                onFpsClick = {
                    performanceSettingsState = PerformanceSettingsOperation.Fps
                },
                onVersionsClick = toVersionManageScreen,
                onInfoClick = {
                    showAboutDialog = true
                }
            )

            HomeOverlay(
                account = account,
                onLaunchGame = onLaunchGame,
                onOpenLink = onOpenLink,
                onHomePageEvent = onHomePageEvent,
                onNavigateToLog = onNavigateToLog,
                toAccountManageScreen = toAccountManageScreen,
                toVersionManageScreen = toVersionManageScreen,
                toVersionSettingsScreen = toVersionSettingsScreen,
                toAboutScreen = toAboutScreen,
                toMultiplayerScreen = toMultiplayerScreen,
                toInstallScreen = { backStackViewModel.navigateToDownload() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContentMenu(
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    val homePageViewModel = LocalHomePageViewModel.current
    val pageState by homePageViewModel.pageState.collectAsStateWithLifecycle()
    val config = defaultMarkdownConfig()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(all = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (BuildConfig.DEBUG) {
            //debug版本关不掉的警告，防止有人把测试版当正式版用 XD
            BackgroundCard(shape = MaterialTheme.shapes.extraLarge) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.generic_warning),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.launcher_version_debug_warning, BuildKeys.LAUNCHER_NAME),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        modifier = Modifier
                            .alpha(0.8f)
                            .align(Alignment.End),
                        text = stringResource(R.string.launcher_version_debug_warning_cant_close),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Home page content below (only shown when configured)
        when (val state = pageState) {
            is HomePageState.Blank -> {}
            is HomePageState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LoadingIndicator()
                        Text(
                            text = stringResource(R.string.settings_launcher_home_page_loading),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            is HomePageState.None -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    customHomePage(
                        blocks = state.page,
                        config = config,
                        onEvent = onHomePageEvent
                    )
                }
            }
        }
    }
}

private const val CHANGELOGS_URL = "https://raw.githubusercontent.com/Natzxdev/Ority-Launcher/refs/heads/main/CHANGELOGS_UPDATE.md"
private const val CHANGELOGS_UPDATE_TR = "https://raw.githubusercontent.com/Natzxdev/Ority-Launcher/refs/heads/main/CHANGELOGS_UPDATE_TR.md"

/**
 * Home overlay, adaptive. The proportions come from the reference design (762 px tall): one unit [u] is
 * "dp per reference pixel", derived from the real screen height, so the same layout scales to any phone or
 * tablet. Everything is anchored to the edges (never to absolute coordinates), respects the system bars and
 * cutouts, and keeps a minimum size so touch targets and text stay usable on small screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeOverlay(
    account: Account?,
    onLaunchGame: (Version?) -> Unit,
    onOpenLink: (String) -> Unit,
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit,
    onNavigateToLog: (String) -> Unit,
    toAccountManageScreen: () -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit,
    toAboutScreen: () -> Unit,
    toMultiplayerScreen: () -> Unit,
    toInstallScreen: () -> Unit,
) {
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val u = (config.screenHeightDp / 762f).coerceIn(0.35f, 1.1f)
    val screenW = config.screenWidthDp.dp
    val screenH = config.screenHeightDp.dp
    fun r(v: Float, min: Dp = 0.dp): Dp = maxOf((v * u).dp, min)
    fun rs(v: Float, minSp: Float): TextUnit = with(density) { maxOf((v * u).dp, minSp.dp).toSp() }

    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()
    var showList by remember { mutableStateOf(false) }
    val hasVersion = version != null
    val versionValid = version?.isValid() == true

    //soft shadow keeps the white text readable on bright wallpapers
    val shadow = Shadow(
        color = Color.Black.copy(alpha = 0.7f),
        offset = Offset(0f, 3f),
        blurRadius = 12f
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom
                )
            )
    ) {
        //custom home page blocks (only shown when configured)
        CompositionLocalProvider(
            LocalUriHandler provides object : UriHandler {
                override fun openUri(uri: String) {
                    onOpenLink(uri)
                }
            }
        ) {
            ContentMenu(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = r(240f), top = r(100f))
                    .size(
                        width = minOf(r(820f), screenW * 0.5f),
                        height = minOf(r(360f), screenH * 0.45f)
                    ),
                onHomePageEvent = onHomePageEvent
            )
        }

        //top left: account pill
        OrityAccountPill(
            account = account,
            onClick = toAccountManageScreen,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = r(75f), top = r(12f))
                .height(r(70f, 40.dp))
                .widthIn(min = r(205f, 120.dp)),
            avatarSize = r(52f, 28.dp),
            textSize = rs(24f, 12f),
            arrowSize = r(30f, 18.dp)
        )

        //top right: Latest log + About
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = r(16f), top = r(8f)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(r(24f, 8.dp))
        ) {
            //Terracotta multiplayer, moved here from the side rail to give the rail more room
            OrityRoundButton(
                iconRes = R.drawable.ic_group_filled,
                contentDescription = stringResource(R.string.terracotta),
                onClick = toMultiplayerScreen,
                modifier = Modifier.size(r(60f, 36.dp)),
                iconSize = r(34f, 20.dp)
            )
            OrityLatestLogChip(
                onNavigateToLog = onNavigateToLog,
                modifier = Modifier.size(width = r(175f, 104.dp), height = r(59f, 36.dp)),
                iconSize = r(28f, 16.dp),
                textSize = rs(22f, 12f)
            )
            OrityInfoButton(
                onClick = toAboutScreen,
                modifier = Modifier.size(r(60f, 36.dp)),
                iconSize = r(34f, 20.dp)
            )
        }

        //the player's skin doll: big, upper right, above the active instance (transparent, animated)
        OrityHomeDoll(
            account = account,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = screenW * 0.05f, top = screenH * 0.16f)
                .size(width = screenW * 0.24f, height = screenH * 0.52f)
        )

        //bottom right: active instance + settings gear + Launch
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = r(64f), bottom = r(20f))
                .width(minOf(r(505f), screenW * 0.5f)),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(r(12f)))
                    .combinedClickable(
                        role = Role.Button,
                        onClick = if (hasVersion) toVersionManageScreen else toInstallScreen,
                        onLongClick = { if (hasVersion) showList = true }
                    )
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.ority_active_instance),
                        style = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, 
                            fontSize = rs(19f, 10f),
                            letterSpacing = rs(4f, 1.5f),
                            fontWeight = FontWeight.Medium,
                            shadow = shadow
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(r(8f)))
                    Text(
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                        text = when {
                            isRefreshing -> ""
                            version == null -> stringResource(R.string.versions_manage_no_versions)
                            else -> version!!.getVersionName()
                        },
                        style = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, 
                            fontSize = if (hasVersion) rs(80f, 26f) else rs(44f, 18f),
                            fontWeight = FontWeight.Medium,
                            shadow = shadow
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    if (versionValid) {
                        Text(
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                            text = version!!.getVersionSummary()
                                .replace(", ", "   ")
                                .replace(" - ", "   "),
                            style = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, 
                                fontSize = rs(25f, 12f),
                                fontWeight = FontWeight.SemiBold,
                                shadow = shadow
                            ),
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                }
                OrityDropdownMenu(
                    expanded = showList,
                    onDismissRequest = { showList = false },
                    modifier = Modifier.width(260.dp),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
                    versions.forEach { version0 ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CommonVersionInfoLayout(
                                        modifier = Modifier.weight(1f),
                                        version = version0,
                                        iconSize = 28.dp
                                    )
                                    IconButton(
                                        onClick = {
                                            onLaunchGame(version0)
                                            showList = false
                                        }
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_play_arrow_filled),
                                            contentDescription = stringResource(R.string.main_launch_game),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            },
                            onClick = {
                                if (version == version0) return@DropdownMenuItem
                                VersionsManager.saveVersion(version0)
                                showList = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(r(22f)))

            Row(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = r(10f)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(r(14f, 6.dp))
            ) {
                //settings gear (only for a valid version)
                if (versionValid && !isRefreshing) {
                    IconButton(
                        onClick = toVersionSettingsScreen,
                        modifier = Modifier.size(r(74f, 44.dp))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings_filled),
                            contentDescription = stringResource(R.string.versions_manage_settings),
                            modifier = Modifier.size(r(58f, 24.dp))
                        )
                    }
                }
                //Launch pill. Without any installed version it leads to the install page instead of launching.
                ScalingActionButton(
                    modifier = Modifier.size(width = r(287f, 132.dp), height = r(72f, 44.dp)),
                    onClick = {
                        if (hasVersion) onLaunchGame(null) else toInstallScreen()
                    },
                    enabled = !isRefreshing && (!hasVersion || versionValid),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = stringResource(if (hasVersion) R.string.main_launch_game else R.string.ority_install_version),
                        style = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, fontSize = rs(34f, 15f), fontWeight = FontWeight.Medium),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun Modifier.bottomFade(edgeHeight: androidx.compose.ui.unit.Dp, targetColor: Color = Color.Transparent): Modifier = this
    .graphicsLayer(clip = true)
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    targetColor
                ),
                startY = size.height - edgeHeight.toPx(),
                endY = size.height
            ),
            size = size
        )
    }
