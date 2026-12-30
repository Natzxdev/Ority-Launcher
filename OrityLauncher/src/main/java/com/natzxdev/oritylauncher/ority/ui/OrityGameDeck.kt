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
import androidx.compose.runtime.getValue
import androidx.compose.ui.layout.layout
import com.natzxdev.oritylauncher.R
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.natzxdev.oritylauncher.ority.theme.LocalOrityGradient
import com.natzxdev.oritylauncher.ui.components.BackgroundCard
import com.natzxdev.oritylauncher.ui.theme.onCardColor
import com.natzxdev.oritylauncher.ui.theme.cardColor
import androidx.compose.material3.CardDefaults
import com.natzxdev.oritylauncher.ui.components.MenuState

/** One page of the in-game menu: an icon and a short name, shown on the left rail. */
data class DeckTab(@DrawableRes val icon: Int, val label: String)

/**
 * The in-game menu as two cards side by side: a slim navigation card on the left (title, tabs,
 * quick actions at the bottom) and a wide content card on the right. It is deliberately cheap to draw:
 * no blur, no crossfade, no infinite animation, and nothing stays composed while the menu is closed,
 * so the game keeps its frame rate. Tapping outside the cards closes it.
 */
@Composable
fun OrityGameDeck(
    state: MenuState,
    closeScreen: () -> Unit,
    title: String,
    tabs: List<DeckTab>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    quickActions: @Composable ColumnScope.() -> Unit,
    topActions: @Composable RowScope.() -> Unit = {},
    content: @Composable (tab: Int) -> Unit
) {
    val visible = state == MenuState.SHOW
    val gradient = LocalOrityGradient.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    val hairline = BorderStroke(1.dp, onSurface.copy(alpha = 0.14f))

    //the same liquid glass as the editor menu
    val pane = orityGlassPane()
    val cardColors = CardDefaults.cardColors(
        containerColor = pane?.container ?: cardColor(false),
        contentColor = pane?.contentColor ?: onCardColor()
    )
    val cardBorder = pane?.border ?: hairline
    val cardSheen = if (pane != null) Modifier.background(pane.sheen) else Modifier

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(visible = visible, enter = fadeIn(tween(120)), exit = fadeOut(tween(100))) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = closeScreen
                    )
            )
        }

        //Building the cards takes a few hundred ms on a weak phone, so it is done once, together with the game
        //screen itself (before anything is animating), and they stay composed. While closed they are measured but
        //not placed: nothing is drawn and no touch reaches them.
        val cardsAlpha = animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = tween(if (visible) 120 else 100),
            label = "ority_deck_alpha"
        )
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.9f)
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) {
                        if (visible || cardsAlpha.value > 0f) {
                            placeable.placeWithLayer(0, 0) { alpha = cardsAlpha.value }
                        }
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //Navigation card
            BackgroundCard(
                modifier = Modifier
                    .width(176.dp)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(26.dp),
                influencedByBackground = false,
                colors = cardColors,
                border = cardBorder
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(cardSheen)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(
                            brush = gradient.horizontal(),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            DeckRow(tab = tab, selected = index == selectedTab) { onSelectTab(index) }
                        }
                    }
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(onSurface.copy(alpha = 0.10f))
                    )
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) { quickActions() }
                }
            }

            //Content card
            BackgroundCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(26.dp),
                influencedByBackground = false,
                colors = cardColors,
                border = cardBorder
            ) {
                Column(modifier = Modifier.fillMaxSize().then(cardSheen)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(16.dp)
                                .background(gradient.vertical(), CircleShape)
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = tabs.getOrNull(selectedTab)?.label.orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        //top right corner: Force Close and Log
                        topActions()
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        content(selectedTab)
                    }
                }
            }
        }
    }
}

/** A tab row: the selected one gets a gradient edge and a soft fill, nothing animated. */
@Composable
private fun DeckRow(tab: DeckTab, selected: Boolean, onClick: () -> Unit) {
    val gradient = LocalOrityGradient.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) onSurface.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(28.dp)
                .background(
                    if (selected) gradient.vertical() else androidx.compose.ui.graphics.SolidColor(Color.Transparent),
                    RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
                )
        )
        Icon(
            painter = painterResource(tab.icon),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = if (selected) gradient.primary else onSurface.copy(alpha = 0.75f)
        )
        Text(
            modifier = Modifier.padding(vertical = 11.dp),
            text = tab.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        )
    }
}

/** A rounded pill used for the quick actions in the deck's top bar. */
/** Round icon-only close button used in the deck header. */
@Composable
fun DeckCloseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(34.dp),
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f),
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun DeckPill(
    @DrawableRes icon: Int,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false
) {
    val container = if (danger) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f)
    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
    val content = if (danger) MaterialTheme.colorScheme.onErrorContainer
    else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = CircleShape,
        color = container,
        contentColor = content
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
