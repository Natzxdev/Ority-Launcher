/*
 * Ority Launcher
 * Copyright (C) 2026 Natzxdev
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

package com.natzxdev.oritylauncher.ority.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties
import com.natzxdev.oritylauncher.ui.theme.OrityPaneTheme

/*
 * Popups with the dense liquid glass of the game menu.
 * With glass mode off every one of them is the plain Material component.
 */

/** Menus have no sheen behind their items, so they need a slightly denser fill than the panels. */
private val MENU_FILL = Color(0xE60A0E1A)

private fun Modifier.orityPaneBackground(pane: OrityPane, shape: Shape): Modifier =
    background(pane.container, shape).background(pane.sheen, shape)

/** The body of a popup, used like [Surface]. */
@Composable
fun OrityPopupSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val pane = orityGlassPane()
    if (pane == null) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            border = border,
            content = content
        )
    } else {
        OrityPaneTheme {
            //no shadow: it would show through the see-through fill
            Surface(
                modifier = modifier.orityPaneBackground(pane, shape),
                shape = shape,
                color = Color.Transparent,
                contentColor = pane.contentColor,
                border = pane.border,
                content = content
            )
        }
    }
}

/** For popups that are a card when glass is off: [plain] draws that card. */
@Composable
fun OrityPopupCard(
    modifier: Modifier,
    shape: Shape,
    plain: @Composable (@Composable ColumnScope.() -> Unit) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    if (orityGlassPane() == null) {
        plain(content)
    } else {
        OrityPopupSurface(modifier = modifier, shape = shape) {
            Column(content = content)
        }
    }
}

/** Used like [AlertDialog]. */
@Composable
fun OrityAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties()
) {
    val pane = orityGlassPane()
    if (pane == null) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier,
            dismissButton = dismissButton,
            icon = icon,
            title = title,
            text = text,
            properties = properties
        )
    } else {
        OrityPaneTheme {
            val shape = AlertDialogDefaults.shape
            AlertDialog(
                onDismissRequest = onDismissRequest,
                confirmButton = confirmButton,
                modifier = modifier
                    .orityPaneBackground(pane, shape)
                    .border(pane.border, shape),
                dismissButton = dismissButton,
                icon = icon,
                title = title,
                text = text,
                shape = shape,
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                properties = properties
            )
        }
    }
}

/** Used like [DropdownMenu]. */
@Composable
fun OrityDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    scrollState: ScrollState = rememberScrollState(),
    properties: PopupProperties = PopupProperties(focusable = true),
    shape: Shape = MenuDefaults.shape,
    shadowElevation: Dp = MenuDefaults.ShadowElevation,
    content: @Composable ColumnScope.() -> Unit
) {
    val pane = orityGlassPane()
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = offset,
        scrollState = scrollState,
        properties = properties,
        shape = shape,
        containerColor = if (pane != null) MENU_FILL else MenuDefaults.containerColor,
        tonalElevation = if (pane != null) 0.dp else MenuDefaults.TonalElevation,
        shadowElevation = if (pane != null) 0.dp else shadowElevation,
        border = pane?.border,
        content = glassMenuContent(pane, content)
    )
}

/** Used like the menu of an exposed dropdown box. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExposedDropdownMenuBoxScope.OrityExposedDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MenuDefaults.shape,
    content: @Composable ColumnScope.() -> Unit
) {
    val pane = orityGlassPane()
    ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = shape,
        containerColor = if (pane != null) MENU_FILL else MenuDefaults.containerColor,
        tonalElevation = if (pane != null) 0.dp else MenuDefaults.TonalElevation,
        shadowElevation = if (pane != null) 0.dp else MenuDefaults.ShadowElevation,
        border = pane?.border,
        content = glassMenuContent(pane, content)
    )
}

/** Dark colors for the items only, so a closed menu costs nothing extra. */
private fun glassMenuContent(
    pane: OrityPane?,
    content: @Composable ColumnScope.() -> Unit
): @Composable ColumnScope.() -> Unit =
    if (pane == null) content else {
        {
            val column = this
            OrityPaneTheme {
                CompositionLocalProvider(LocalContentColor provides pane.contentColor) {
                    column.content()
                }
            }
        }
    }
