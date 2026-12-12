/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.natzxdev.oritylauncher.ui.components.BackgroundCard
import com.natzxdev.oritylauncher.ority.ui.orityPill
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.base.BaseScreen
import com.natzxdev.oritylauncher.ui.components.WarningCard
import com.natzxdev.oritylauncher.ui.components.fadeEdge
import com.natzxdev.oritylauncher.ui.screens.NestedNavKey
import com.natzxdev.oritylauncher.ui.screens.NormalNavKey
import com.natzxdev.oritylauncher.ui.screens.TitledNavKey
import com.natzxdev.oritylauncher.ui.screens.content.elements.CategoryIcon
import com.natzxdev.oritylauncher.ui.screens.content.elements.CategoryItem
import com.natzxdev.oritylauncher.ui.screens.content.settings.AboutInfoScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.ControlManageScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.ControlSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.GameSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.GamepadSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.JavaManageScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.LauncherSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.RendererSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.TurnipDriversScreen
import com.natzxdev.oritylauncher.ui.screens.navigateOnce
import com.natzxdev.oritylauncher.ui.screens.onBack
import com.natzxdev.oritylauncher.ui.screens.rememberTransitionSpec
import com.natzxdev.oritylauncher.utils.animation.swapAnimateDpAsState
import com.natzxdev.oritylauncher.viewmodel.ErrorViewModel
import com.natzxdev.oritylauncher.viewmodel.EventViewModel
import com.natzxdev.oritylauncher.viewmodel.ScreenBackStackViewModel

@Composable
fun SettingsScreen(
    key: NestedNavKey.Settings,
    backStackViewModel: ScreenBackStackViewModel,
    openLicenseScreen: (raw: Int) -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    BaseScreen(
        screenKey = key,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->

        //categories on the left as a calm side panel, the page on the right
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
        ) {
            SettingsSidebar(
                modifier = Modifier
                    .width(196.dp)
                    .fillMaxHeight(),
                isVisible = isVisible,
                settingsScreenKey = backStackViewModel.settingsScreen.currentKey,
                navigateTo = { settingKey ->
                    key.backStack.navigateOnce(settingKey)
                }
            )
            Spacer(modifier = Modifier.width(12.dp))
            NavigationUI(
                key = key,
                mainScreenKey = backStackViewModel.mainScreen.currentKey,
                settingsScreenKey = backStackViewModel.settingsScreen.currentKey,
                onCurrentKeyChange = { newKey ->
                    backStackViewModel.settingsScreen.currentKey = newKey
                },
                openLicenseScreen = openLicenseScreen,
                toHomePageEditor = {
                    backStackViewModel.mainScreen.navigateTo(NormalNavKey.HomePageEditor)
                },
                eventViewModel = eventViewModel,
                submitError = submitError,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

private val settingItems = listOf(
    CategoryItem(NormalNavKey.Settings.Renderer, { CategoryIcon(R.drawable.ic_video_settings, R.string.settings_tab_renderer) }, R.string.settings_tab_renderer),
    CategoryItem(NormalNavKey.Settings.Game, { CategoryIcon(R.drawable.ic_rocket_launch_filled, R.string.settings_tab_game) }, R.string.settings_tab_game),
    CategoryItem(NormalNavKey.Settings.Control, { CategoryIcon(R.drawable.ic_videogame_asset_outlined, R.string.settings_tab_control) }, R.string.settings_tab_control),
    CategoryItem(NormalNavKey.Settings.Gamepad, { CategoryIcon(R.drawable.ic_sports_esports_outlined, R.string.settings_tab_gamepad) }, R.string.settings_tab_gamepad),
    CategoryItem(NormalNavKey.Settings.Launcher, { CategoryIcon(R.drawable.ic_setting_launcher, R.string.settings_tab_launcher) }, R.string.settings_tab_launcher),
    CategoryItem(NormalNavKey.Settings.JavaManager, { CategoryIcon(R.drawable.ic_java, R.string.settings_tab_java_manage) }, R.string.settings_tab_java_manage, division = true),
    CategoryItem(NormalNavKey.Settings.ControlManager, { CategoryIcon(R.drawable.ic_videogame_asset_outlined, R.string.settings_tab_control_manage) }, R.string.settings_tab_control_manage),
    CategoryItem(NormalNavKey.Settings.AboutInfo, { CategoryIcon(R.drawable.ic_info_outlined, R.string.settings_tab_info_about) }, R.string.settings_tab_info_about, division = true)
)

@Composable
private fun SettingsSidebar(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    settingsScreenKey: TitledNavKey?,
    navigateTo: (TitledNavKey) -> Unit
) {
    val xOffset by swapAnimateDpAsState(
        targetValue = (-24).dp,
        swapIn = isVisible,
        isHorizontal = true
    )
    val gradient = LocalOrityGradient.current
    val rowShape = RoundedCornerShape(14.dp)
    val wash = remember(gradient) {
        Brush.horizontalGradient(gradient.colors.map { it.copy(alpha = 0.18f) })
    }

    BackgroundCard(
        modifier = modifier.offset { IntOffset(x = xOffset.roundToPx(), y = 0) },
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            settingItems.forEach { item ->
                if (item.division) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    )
                }
                val selected = settingsScreenKey == item.key
                val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(rowShape)
                        .then(if (selected) Modifier.background(wash, rowShape) else Modifier)
                        .clickable { navigateTo(item.key) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    //gradient edge marks the open category
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .width(3.dp)
                            .height(22.dp)
                            .clip(CircleShape)
                            .then(if (selected) Modifier.background(gradient.vertical()) else Modifier)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    CompositionLocalProvider(LocalContentColor provides tint) {
                        item.icon()
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            modifier = Modifier.weight(1f),
                            text = stringResource(item.textRes),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationUI(
    key: NestedNavKey.Settings,
    mainScreenKey: TitledNavKey?,
    settingsScreenKey: TitledNavKey?,
    onCurrentKeyChange: (TitledNavKey?) -> Unit,
    openLicenseScreen: (raw: Int) -> Unit,
    toHomePageEditor: () -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = key.backStack
    val currentKey = backStack.lastOrNull()
    LaunchedEffect(currentKey) {
        onCurrentKeyChange(currentKey)
    }

    Column(modifier = modifier) {
        if (AllSettings.showSettingsTip.state) {
            WarningCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                title = stringResource(R.string.generic_info),
                text = { Text(stringResource(R.string.settings_tip_import_export)) },
                onDismiss = { AllSettings.showSettingsTip.save(false) }
            )
        }

        if (backStack.isNotEmpty()) {
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.weight(1f),
                onBack = {
                    onBack(backStack)
                },
                transitionSpec = rememberTransitionSpec(),
                popTransitionSpec = rememberTransitionSpec(),
                entryProvider = entryProvider {
                    entry<NormalNavKey.Settings.Renderer> {
                        RendererSettingsScreen(key, settingsScreenKey, mainScreenKey, eventViewModel)
                    }
                    entry<NormalNavKey.Settings.TurnipDrivers> {
                        TurnipDriversScreen(key, settingsScreenKey, mainScreenKey)
                    }
                    entry<NormalNavKey.Settings.Game> {
                        GameSettingsScreen(key, settingsScreenKey, mainScreenKey, eventViewModel)
                    }
                    entry<NormalNavKey.Settings.Control> {
                        ControlSettingsScreen(key, settingsScreenKey, mainScreenKey, eventViewModel, submitError)
                    }
                    entry<NormalNavKey.Settings.Gamepad> {
                        GamepadSettingsScreen(key, settingsScreenKey, mainScreenKey, eventViewModel)
                    }
                    entry<NormalNavKey.Settings.Launcher> {
                        LauncherSettingsScreen(
                            key = key,
                            settingsScreenKey = settingsScreenKey,
                            mainScreenKey = mainScreenKey,
                            eventViewModel = eventViewModel,
                            toHomePageEditor = toHomePageEditor,
                            submitError = submitError,
                        )
                    }
                    entry<NormalNavKey.Settings.JavaManager> {
                        JavaManageScreen(key, settingsScreenKey, mainScreenKey, eventViewModel, submitError)
                    }
                    entry<NormalNavKey.Settings.ControlManager> {
                        ControlManageScreen(key, settingsScreenKey, mainScreenKey, eventViewModel, submitError)
                    }
                    entry<NormalNavKey.Settings.AboutInfo> {
                        AboutInfoScreen(
                            key = key,
                            settingsScreenKey = settingsScreenKey,
                            mainScreenKey = mainScreenKey,
                            checkUpdate = {
                                eventViewModel.sendEvent(EventViewModel.Event.CheckUpdate)
                            },
                            openLicense = openLicenseScreen,
                            openLink = { url ->
                                eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url))
                            }
                        )
                    }
                }
            )
        } else {
            Box(Modifier.weight(1f))
        }
    }
}