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

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontWeight
import com.natzxdev.oritylauncher.ority.ui.orityPill
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.clip
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.base.BaseScreen
import com.natzxdev.oritylauncher.ui.components.WarningCard
import com.natzxdev.oritylauncher.ui.screens.NestedNavKey
import com.natzxdev.oritylauncher.ui.screens.NormalNavKey
import com.natzxdev.oritylauncher.ui.screens.TitledNavKey
import com.natzxdev.oritylauncher.ui.screens.content.elements.CategoryIcon
import com.natzxdev.oritylauncher.ui.screens.content.elements.CategoryItem
import com.natzxdev.oritylauncher.ui.screens.content.settings.AboutInfoScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.ControlManageScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.ControlSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.ExperimentalSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.GameSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.GamepadSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.JavaManageScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.LauncherSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.RendererSettingsScreen
import com.natzxdev.oritylauncher.ui.screens.content.settings.TurnipDriversScreen
import com.natzxdev.oritylauncher.ui.screens.navigateOnce
import com.natzxdev.oritylauncher.ui.screens.onBack
import com.natzxdev.oritylauncher.ui.screens.rememberTransitionSpec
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
    ) {

        //categories as a scrollable bar on top, the page below uses the full width
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
        ) {
            SettingsTopBar(
                modifier = Modifier.fillMaxWidth(),
                settingsScreenKey = backStackViewModel.settingsScreen.currentKey,
                navigateTo = { settingKey ->
                    key.backStack.navigateOnce(settingKey)
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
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
                    .fillMaxWidth()
            )
        }
    }
}

//ordered by how often they are used: what you play with first, system tools last
private val settingItems = listOf(
    CategoryItem(NormalNavKey.Settings.Game, { CategoryIcon(R.drawable.ic_o_game, R.string.settings_tab_game) }, R.string.settings_tab_game),
    CategoryItem(NormalNavKey.Settings.Renderer, { CategoryIcon(R.drawable.ic_o_renderer, R.string.settings_tab_renderer) }, R.string.settings_tab_renderer),
    CategoryItem(NormalNavKey.Settings.Control, { CategoryIcon(R.drawable.ic_o_control, R.string.settings_tab_control) }, R.string.settings_tab_control),
    CategoryItem(NormalNavKey.Settings.Gamepad, { CategoryIcon(R.drawable.ic_o_gamepad, R.string.settings_tab_gamepad) }, R.string.settings_tab_gamepad),
    CategoryItem(NormalNavKey.Settings.ControlManager, { CategoryIcon(R.drawable.ic_o_layout, R.string.settings_tab_control_manage) }, R.string.settings_tab_control_manage),
    CategoryItem(NormalNavKey.Settings.JavaManager, { CategoryIcon(R.drawable.ic_o_java, R.string.settings_tab_java_manage) }, R.string.settings_tab_java_manage, division = true),
    CategoryItem(NormalNavKey.Settings.Launcher, { CategoryIcon(R.drawable.ic_o_launcher, R.string.settings_tab_launcher) }, R.string.settings_tab_launcher),
    CategoryItem(NormalNavKey.Settings.Experimental, { CategoryIcon(R.drawable.ic_o_experimental, R.string.settings_tab_experimental) }, R.string.settings_tab_experimental),
    CategoryItem(NormalNavKey.Settings.AboutInfo, { CategoryIcon(R.drawable.ic_o_info, R.string.settings_tab_info_about) }, R.string.settings_tab_info_about, division = true)
)

@Composable
private fun SettingsTopBar(
    modifier: Modifier = Modifier,
    settingsScreenKey: TitledNavKey?,
    navigateTo: (TitledNavKey) -> Unit
) {
    val gradient = LocalOrityGradient.current
    val pillShape = CircleShape
    val listState = rememberLazyListState()
    val selectedIndex = settingItems.indexOfFirst { it.key == settingsScreenKey }.let { index ->
        //the Turnip driver page is opened from Renderer, so keep Renderer marked
        if (index < 0 && settingsScreenKey is NormalNavKey.Settings.TurnipDrivers) settingItems.indexOfFirst { it.key == NormalNavKey.Settings.Renderer } else index
    }

    //keep the open category in view when the bar is scrolled
    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) listState.animateScrollToItem(selectedIndex)
    }

    LazyRow(
        modifier = modifier,
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(settingItems) { index, item ->
            val selected = index == selectedIndex
            val tint = if (selected) gradient.onGradient else MaterialTheme.colorScheme.onSurface
            Row(
                modifier = Modifier
                    .height(38.dp)
                    .clip(pillShape)
                    .then(
                        if (selected) Modifier.background(gradient.horizontal(), pillShape)
                        else Modifier.orityPill(pillShape)
                    )
                    .clickable { navigateTo(item.key) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompositionLocalProvider(LocalContentColor provides tint) {
                    item.icon()
                    Text(
                        text = stringResource(item.textRes),
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = tint
                    )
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
                    entry<NormalNavKey.Settings.Experimental> {
                        ExperimentalSettingsScreen(key, settingsScreenKey, mainScreenKey)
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