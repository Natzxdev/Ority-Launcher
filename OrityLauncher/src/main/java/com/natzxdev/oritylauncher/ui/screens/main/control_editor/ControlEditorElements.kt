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

package com.natzxdev.oritylauncher.ui.screens.main.control_editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import com.natzxdev.oritylauncher.utils.animation.getAnimateTweenJellyBounce
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.natzxdev.layer_controller.data.HideLayerWhen
import com.natzxdev.layer_controller.data.VisibilityType
import com.natzxdev.layer_controller.event.ClickEvent
import com.natzxdev.layer_controller.observable.ObservableButtonStyle
import com.natzxdev.layer_controller.observable.ObservableControlLayer
import com.natzxdev.layer_controller.observable.ObservableNormalData
import com.natzxdev.layer_controller.observable.ObservableTranslatableString
import com.natzxdev.layer_controller.observable.ObservableWidget
import com.natzxdev.layer_controller.utils.snap.SnapMode
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.bridge.CURSOR_DISABLED
import com.natzxdev.oritylauncher.bridge.CURSOR_ENABLED
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.ui.components.FloatingBall
import com.natzxdev.oritylauncher.ui.components.MarqueeText
import com.natzxdev.oritylauncher.ui.components.MenuListLayout
import com.natzxdev.oritylauncher.ui.components.MenuState
import com.natzxdev.oritylauncher.ui.components.MenuSwitchButton
import com.natzxdev.oritylauncher.ui.components.MenuTextButton
import com.natzxdev.oritylauncher.ui.components.ScalingActionButton
import com.natzxdev.oritylauncher.ui.components.lazyScrollWithBar
import com.natzxdev.oritylauncher.ui.theme.cardColor
import com.natzxdev.oritylauncher.ui.theme.onCardColor
import com.natzxdev.oritylauncher.ui.theme.onBackgroundColor
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/**
 * 控制布局编辑器操作状态
 */
sealed interface EditorOperation {
    data object None : EditorOperation
    /** 选择了一个控件进行编辑 */
    data object SelectButton : EditorOperation
    /** 编辑控件层属性 */
    data class EditLayer(val layer: ObservableControlLayer) : EditorOperation
    /** 删除控件层 */
    data class DeleteLayer(val layer: ObservableControlLayer) : EditorOperation
    /** 打开控件外观列表 */
    data object OpenStyleList : EditorOperation
    /** 创建控件外观 */
    data object CreateStyle : EditorOperation
    /** 编辑控件外观 */
    data object EditButtonStyle : EditorOperation
    /** 删除控件外观 */
    data class DeleteButtonStyle(val style: ObservableButtonStyle) : EditorOperation
    /** 创建摇杆样式独立设定 */
    data object CreateJoystickStyle : EditorOperation
    /** 关于摇杆的提醒 */
    data object TipJoystick : EditorOperation
    /** 打开摇杆样式独立设定页面 */
    data object EditJoystickStyle : EditorOperation
    /** 删除摇杆样式独立设定 */
    data object DeleteJoystickStyle : EditorOperation
    /** 控制布局正在保存中 */
    data object Saving : EditorOperation
    /** 控制布局保存失败 */
    data class SaveFailed(val error: Throwable) : EditorOperation
}

/**
 * 控制布局编辑器对控件的操作状态
 */
sealed interface EditorWidgetOperation {
    data object None : EditorWidgetOperation
    /** 选择了一个控件, 并询问用户将其复制到哪些控制层 */
    data class CloneButton(val data: ObservableWidget, val layer: ObservableControlLayer) : EditorWidgetOperation
    /** 删除一个控件 */
    data class DeleteButton(val data: ObservableWidget, val layer: ObservableControlLayer) : EditorWidgetOperation
    /** 编辑控件的显示文本 */
    data class EditWidgetText(val string: ObservableTranslatableString) : EditorWidgetOperation
    /** 编辑切换控件层可见性事件 */
    data class SwitchLayersVisibility(val data: ObservableNormalData, val type: ClickEvent.Type) : EditorWidgetOperation
    /** 编辑发送的文本 */
    data class SendText(val data: ObservableNormalData) : EditorWidgetOperation
}

/**
 * 控制布局编辑器的一些警告的操作状态
 */
sealed interface EditorWarningOperation {
    data object None : EditorWarningOperation
    /** 没有控件层，提醒用户添加 */
    data object WarningNoLayers : EditorWarningOperation
    /** 没有选择控件层，提醒用户选择 */
    data object WarningNoSelectLayer : EditorWarningOperation
}

/**
 * 预览控制布局的场景
 */
enum class PreviewScenario(
    val textRes: Int,
    val cursorMode: Int,
    val isCursorGrabbing: Boolean = cursorMode == CURSOR_DISABLED
) {
    InGame(R.string.control_editor_menu_preview_mode_in_game, cursorMode = CURSOR_DISABLED),
    InMenu(R.string.control_editor_menu_preview_mode_in_menu, cursorMode = CURSOR_ENABLED)
}

@Composable
fun VisibilityType.getVisibilityText(): String {
    val textRes = when (this) {
        VisibilityType.ALWAYS -> R.string.control_editor_edit_visibility_always
        VisibilityType.IN_GAME -> R.string.control_editor_edit_visibility_in_game
        VisibilityType.IN_MENU -> R.string.control_editor_edit_visibility_in_menu
    }
    return stringResource(textRes)
}

@Composable
fun MenuBox(
    position: Offset,
    onPositionChanged: (Offset) -> Unit,
    opened: Boolean,
    onClick: () -> Unit
) {
    FloatingBall(
        position = position,
        onPositionChanged = onPositionChanged,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .padding(all = 2.dp)
                .size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            //Ority ring in place of the plain menu icon; it turns a quarter when the menu is open
            val turn by animateFloatAsState(
                targetValue = if (opened) 90f else 0f,
                animationSpec = tween(durationMillis = 220),
                label = "editor_ring_turn"
            )
            Image(
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer { rotationZ = turn },
                painter = painterResource(R.drawable.ic_ority_ring),
                colorFilter = ColorFilter.tint(LocalOrityGradient.current.primary),
                contentDescription = null
            )
        }
    }
}

@Composable
fun EditorMenu(
    state: MenuState,
    closeScreen: () -> Unit,
    layers: List<ObservableControlLayer>,
    onReorder: (from: Int, to: Int) -> Unit,
    selectedLayer: ObservableControlLayer?,
    onLayerSelected: (ObservableControlLayer?) -> Unit,
    createLayer: () -> Unit,
    onAttribute: (ObservableControlLayer) -> Unit,
    onHideSwitch: (ObservableControlLayer) -> Unit,
    addNewButton: () -> Unit,
    addNewText: () -> Unit,
    openStyleList: () -> Unit,
    onEditJoystickStyle: () -> Unit,
    isLayerFocus: Boolean,
    onLayerFocusChanged: (Boolean) -> Unit,
    isPreviewMode: Boolean,
    onPreviewChanged: (Boolean) -> Unit,
    previewScenario: PreviewScenario,
    onPreviewScenarioChanged: (PreviewScenario) -> Unit,
    previewHideLayerWhen: HideLayerWhen,
    onPreviewHideLayerChanged: (HideLayerWhen) -> Unit,
    enableJoystick: Boolean,
    onJoystickSwitch: (Boolean) -> Unit,
    onJoystickTip: () -> Unit,
    onSave: () -> Unit,
    saveAndExit: () -> Unit,
    onExit: () -> Unit
) {
    EditorPanel(
        state = state,
        closeScreen = closeScreen,
        title = stringResource(R.string.control_editor_menu_title),
        headerActions = {
            FilledTonalButton(onClick = onSave) {
                Text(text = stringResource(R.string.generic_save), maxLines = 1)
            }
            FilledTonalButton(onClick = saveAndExit) {
                Text(text = stringResource(R.string.control_editor_menu_save_and_exit), maxLines = 1)
            }
            FilledTonalButton(onClick = onExit) {
                Text(text = stringResource(R.string.control_editor_exit_confirm), maxLines = 1)
            }
        },
        options = { contentColor ->
            EditorMenuContent(
                modifier = Modifier.weight(1f),
                closeScreen = closeScreen,
                addNewButton = addNewButton,
                addNewText = addNewText,
                openStyleList = openStyleList,
                onEditJoystickStyle = onEditJoystickStyle,
                isPreviewMode = isPreviewMode,
                onPreviewChanged = onPreviewChanged,
                previewScenario = previewScenario,
                onPreviewScenarioChanged = onPreviewScenarioChanged,
                previewHideLayerWhen = previewHideLayerWhen,
                onPreviewHideLayerChanged = onPreviewHideLayerChanged,
                enableJoystick = enableJoystick,
                onJoystickSwitch = onJoystickSwitch,
                onJoystickTip = onJoystickTip,
                contentColor = contentColor
            )
        },
        layersHeader = {
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.control_editor_layers_title),
                style = MaterialTheme.typography.titleSmall
            )
            //切换控件层聚焦
            IconButton(
                onClick = {
                    onLayerFocusChanged(isLayerFocus.not())
                },
                enabled = isPreviewMode.not() && selectedLayer != null
            ) {
                Crossfade(
                    targetState = isLayerFocus
                ) { isFocus ->
                    Icon(
                        painter = painterResource(
                            if (isFocus) {
                                R.drawable.ic_center_focus_strong_filled
                            } else {
                                R.drawable.ic_center_focus_strong_outlined
                            }
                        ),
                        contentDescription = null
                    )
                }
            }
        },
        layersContent = { contentColor ->
            ControlLayerMenu(
                layers = layers,
                onReorder = onReorder,
                selectedLayer = selectedLayer,
                onLayerSelected = onLayerSelected,
                createLayer = createLayer,
                onAttribute = onAttribute,
                onHideSwitch = onHideSwitch,
                enabled = isPreviewMode.not(),
                contentColor = contentColor
            )
        }
    )
}

/**
 * Ority editor menu: one centered, nearly opaque sheet that rises from the bottom.
 * Actions sit in the header, options in a two column grid and the layers beside them.
 */
@Composable
private fun EditorPanel(
    state: MenuState,
    closeScreen: () -> Unit,
    title: String,
    headerActions: @Composable RowScope.() -> Unit,
    options: @Composable ColumnScope.(Color) -> Unit,
    layersHeader: @Composable RowScope.() -> Unit,
    layersContent: @Composable ColumnScope.(Color) -> Unit
) {
    val visible = state == MenuState.SHOW
    //mostly solid, so the labels stay readable over the buttons of the layout
    val container = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f)
    val contentColor = MaterialTheme.colorScheme.onSurface

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.Black.copy(alpha = 0.35f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = closeScreen
                    )
            )
        }

        AnimatedVisibility(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.88f)
                .fillMaxHeight()
                .padding(all = 12.dp),
            visible = visible,
            enter = fadeIn() + slideInVertically(animationSpec = getAnimateTweenJellyBounce()) { 60 },
            exit = fadeOut() + slideOutVertically { 60 }
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = MaterialTheme.shapes.extraLarge,
                color = container,
                contentColor = contentColor,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MarqueeText(
                            modifier = Modifier.weight(1f),
                            text = title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        headerActions()
                    }
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(LocalOrityGradient.current.horizontal(), RoundedCornerShape(1.dp))
                    )
                    Row(modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier
                                .weight(0.62f)
                                .fillMaxHeight()
                        ) {
                            options(contentColor)
                        }
                        Column(
                            modifier = Modifier
                                .weight(0.38f)
                                .fillMaxHeight()
                        ) {
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .padding(start = 16.dp, end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                content = layersHeader
                            )
                            layersContent(contentColor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorMenuContent(
    closeScreen: () -> Unit,
    addNewButton: () -> Unit,
    addNewText: () -> Unit,
    openStyleList: () -> Unit,
    onEditJoystickStyle: () -> Unit,
    isPreviewMode: Boolean,
    onPreviewChanged: (Boolean) -> Unit,
    previewScenario: PreviewScenario,
    onPreviewScenarioChanged: (PreviewScenario) -> Unit,
    previewHideLayerWhen: HideLayerWhen,
    onPreviewHideLayerChanged: (HideLayerWhen) -> Unit,
    enableJoystick: Boolean,
    onJoystickSwitch: (Boolean) -> Unit,
    onJoystickTip: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = onBackgroundColor(),
    color: Color = contentColor.copy(alpha = 0.10f)
) {
    val listState = rememberLazyListState()
    LazyColumn(
        modifier = modifier.lazyScrollWithBar(listState),
        state = listState,
        contentPadding = PaddingValues(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MenuTextButton(
                    modifier = Modifier.weight(1f),
                    enabled = isPreviewMode.not(),
                    text = stringResource(R.string.control_editor_menu_new_widget_button),
                    onClick = addNewButton,
                    color = color,
                    contentColor = contentColor,
                )
                MenuTextButton(
                    modifier = Modifier.weight(1f),
                    enabled = isPreviewMode.not(),
                    text = stringResource(R.string.control_editor_menu_new_widget_text),
                    onClick = addNewText,
                    color = color,
                    contentColor = contentColor,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MenuSwitchButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.game_styles_joystick_enable),
                    switch = enableJoystick,
                    onSwitch = { value ->
                        onJoystickSwitch(value)
                    },
                    color = color,
                    contentColor = contentColor,
                    enabled = true
                )
                MenuTextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.control_editor_special_joystick_style),
                    enabled = isPreviewMode.not(),
                    appendLayout = {
                        //摇杆提示弹窗
                        IconButton(
                            onClick = {
                                onJoystickTip()
                                closeScreen()
                            },
                            enabled = isPreviewMode.not()
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_help_outlined),
                                contentDescription = stringResource(R.string.generic_tip)
                            )
                        }
                    },
                    onClick = {
                        onEditJoystickStyle()
                        closeScreen()
                    },
                    color = color,
                    contentColor = contentColor,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MenuTextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.control_editor_edit_style_config),
                    enabled = isPreviewMode.not(),
                    onClick = {
                        openStyleList()
                        closeScreen()
                    },
                    color = color,
                    contentColor = contentColor,
                )
                MenuSwitchButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.control_editor_menu_preview_mode),
                    switch = isPreviewMode,
                    onSwitch = { onPreviewChanged(it) },
                    color = color,
                    contentColor = contentColor,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MenuListLayout(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.control_editor_menu_preview_mode_scenario),
                    items = PreviewScenario.entries,
                    currentItem = previewScenario,
                    onItemChange = onPreviewScenarioChanged,
                    getItemText = { scenario ->
                        stringResource(scenario.textRes)
                    },
                    color = color,
                    contentColor = contentColor,
                    enabled = isPreviewMode
                )
                MenuSwitchButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.control_editor_menu_preview_is_mouse),
                    switch = previewHideLayerWhen == HideLayerWhen.WhenMouse,
                    onSwitch = { value ->
                        onPreviewHideLayerChanged(
                            if (value) HideLayerWhen.WhenMouse
                            else HideLayerWhen.None
                        )
                    },
                    color = color,
                    contentColor = contentColor,
                    enabled = isPreviewMode
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MenuSwitchButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.control_editor_menu_preview_is_gamepad),
                    switch = previewHideLayerWhen == HideLayerWhen.WhenGamepad,
                    onSwitch = { value ->
                        onPreviewHideLayerChanged(
                            if (value) HideLayerWhen.WhenGamepad
                            else HideLayerWhen.None
                        )
                    },
                    color = color,
                    contentColor = contentColor,
                    enabled = isPreviewMode
                )
                MenuSwitchButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.control_editor_menu_widget_snap),
                    switch = AllSettings.editorEnableWidgetSnap.state,
                    onSwitch = { AllSettings.editorEnableWidgetSnap.save(it) },
                    color = color,
                    contentColor = contentColor,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MenuSwitchButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.control_editor_menu_widget_snap_all_layers),
                    switch = AllSettings.editorSnapInAllLayers.state,
                    onSwitch = { AllSettings.editorSnapInAllLayers.save(it) },
                    color = color,
                    contentColor = contentColor,
                )
                MenuListLayout(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.control_editor_menu_widget_snap_mode),
                    items = SnapMode.entries,
                    currentItem = AllSettings.editorWidgetSnapMode.state,
                    onItemChange = { AllSettings.editorWidgetSnapMode.save(it) },
                    getItemText = { mode ->
                        val textRes = when (mode) {
                            SnapMode.FullScreen -> R.string.control_editor_menu_widget_snap_mode_fullscreen
                            SnapMode.Local -> R.string.control_editor_menu_widget_snap_mode_local
                        }
                        stringResource(textRes)
                    },
                    color = color,
                    contentColor = contentColor,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.ControlLayerMenu(
    layers: List<ObservableControlLayer>,
    onReorder: (from: Int, to: Int) -> Unit,
    selectedLayer: ObservableControlLayer?,
    onLayerSelected: (ObservableControlLayer?) -> Unit,
    createLayer: () -> Unit,
    onAttribute: (ObservableControlLayer) -> Unit,
    onHideSwitch: (ObservableControlLayer) -> Unit,
    contentColor: Color = onBackgroundColor(),
    color: Color = contentColor.copy(alpha = 0.10f),
    enabled: Boolean = true
) {
    val lazyListState = rememberLazyListState()
    val reorderableLazyListState = rememberReorderableLazyListState(
        lazyListState = lazyListState,
        onMove = { from, to ->
            onReorder(from.index, to.index)
        }
    )

    LaunchedEffect(Unit) {
        runCatching {
            val index = layers.indexOfFirst { it == selectedLayer }
            if (index >= 0 && index < layers.size) {
                lazyListState.animateScrollToItem(index)
            }
        }
    }

    //检查列表新增情况，自动滚动到顶部
    var previousSize by remember { mutableIntStateOf(0) }
    val currentSize = layers.size
    LaunchedEffect(currentSize) {
        if (currentSize != previousSize) {
            if (currentSize - previousSize > 0) {
                runCatching {
                    lazyListState.animateScrollToItem(0)
                }
            }
            previousSize = currentSize
        }
    }

    LazyColumn(
        modifier = Modifier
            .weight(1f)
            .lazyScrollWithBar(lazyListState),
        state = lazyListState,
        contentPadding = PaddingValues(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(layers, { it.uuid }) { layer ->
            ReorderableItem(
                state = reorderableLazyListState,
                key = layer.uuid,
                enabled = enabled,
            ) { isDragging ->
                val shadowElevation by animateDpAsState(if (isDragging) 4.dp else 0.dp)
                ControlLayerItem(
                    modifier = Modifier.fillMaxWidth(),
                    layer = layer,
                    dragButtonModifier = Modifier.draggableHandle(),
                    selected = selectedLayer == layer,
                    shadowElevation = shadowElevation,
                    onSelected = {
                        onLayerSelected(layer)
                    },
                    onUnSelected = {
                        onLayerSelected(null)
                    },
                    onAttribute = {
                        onAttribute(layer)
                    },
                    onHideSwitch = {
                        onHideSwitch(layer)
                    },
                    color = color,
                    contentColor = contentColor,
                    enabled = enabled
                )
            }
        }
    }
    ScalingActionButton(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .padding(bottom = 4.dp)
            .fillMaxWidth(),
        onClick = createLayer
    ) {
        MarqueeText(text = stringResource(R.string.control_editor_layers_create))
    }
}

@Composable
private fun ControlLayerItem(
    modifier: Modifier = Modifier,
    layer: ObservableControlLayer,
    dragButtonModifier: Modifier,
    selected: Boolean,
    onSelected: () -> Unit,
    onUnSelected: () -> Unit,
    onAttribute: () -> Unit,
    onHideSwitch: () -> Unit,
    color: Color,
    contentColor: Color,
    borderColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = MaterialTheme.shapes.large,
    shadowElevation: Dp = 0.dp,
    enabled: Boolean = true
) {
    val borderWidth by animateDpAsState(
        if (selected && enabled) 4.dp
        else (-1).dp
    )

    Surface(
        modifier = modifier.border(
            width = borderWidth,
            color = borderColor,
            shape = shape
        ),
        color = color,
        contentColor = contentColor,
        shape = shape,
        shadowElevation = shadowElevation,
        onClick = {
            if (selected) onUnSelected()
            else onSelected()
        },
        enabled = enabled
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape = MaterialTheme.shapes.large)
                .padding(all = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onHideSwitch,
                enabled = enabled
            ) {
                Crossfade(
                    targetState = layer.editorHide
                ) { isHide ->
                    Icon(
                        painter = painterResource(
                            if (isHide) {
                                R.drawable.ic_visibility_off_outlined
                            } else {
                                R.drawable.ic_visibility_outlined
                            }
                        ),
                        contentDescription = null
                    )
                }
            }
            MarqueeText(
                modifier = Modifier.weight(1f),
                text = layer.name,
                style = MaterialTheme.typography.bodyMedium
            )
            IconButton(
                onClick = onAttribute,
                enabled = enabled
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_more_horiz),
                    contentDescription = stringResource(R.string.control_editor_layers_attribute)
                )
            }
            Row(
                modifier = dragButtonModifier
                    .fillMaxHeight()
                    .clip(CircleShape),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier.padding(all = 4.dp),
                    painter = painterResource(R.drawable.ic_drag_handle),
                    contentDescription = null
                )
            }
        }
    }
}
