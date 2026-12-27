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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.lerp
import androidx.compose.runtime.getValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.ui.screens.content.elements.CategoryItem

/**
 * Ority's category switcher: a scrollable bar of pills above the page, which then gets the full width.
 * Replaces the original vertical tab column.
 */
@Composable
fun OrityCategoryBar(
    items: List<CategoryItem>,
    selectedIndex: Int,
    onSelect: (CategoryItem) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (CategoryItem) -> String = { stringResource(it.textRes) }
) {
    val gradient = LocalOrityGradient.current
    val listState = rememberLazyListState()

    //keep the open category in view, without moving the bar when it already is
    LaunchedEffect(selectedIndex) {
        if (selectedIndex < 0) return@LaunchedEffect
        val info = listState.layoutInfo
        val fullyVisible = info.visibleItemsInfo.any {
            it.index == selectedIndex && it.offset >= 0 && it.offset + it.size <= info.viewportEndOffset
        }
        if (!fullyVisible) listState.animateScrollToItem(selectedIndex)
    }

    LazyRow(
        modifier = modifier,
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(items) { index, item ->
            val selected = index == selectedIndex
            val fill by animateFloatAsState(if (selected) 1f else 0f, label = "category_fill")
            val tint = lerp(MaterialTheme.colorScheme.onSurface, gradient.onGradient, fill)
            Row(
                modifier = Modifier
                    .height(38.dp)
                    .clip(CircleShape)
                    .orityPill(CircleShape)
                    .drawBehind { if (fill > 0f) drawRect(gradient.horizontal(), alpha = fill) }
                    .clickable { onSelect(item) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompositionLocalProvider(LocalContentColor provides tint) {
                    item.icon()
                    Text(
                        text = label(item),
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
