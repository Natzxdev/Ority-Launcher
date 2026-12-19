/*
 * Ority Launcher
 * Copyright (C) 2026 NatzxDev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.natzxdev.oritylauncher.ority.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.natzxdev.oritylauncher.game.account.Account
import com.natzxdev.oritylauncher.ui.components.ModelAnimation
import com.natzxdev.oritylauncher.ui.components.PlayerSkin

/**
 * The player's skin as an animated 3D doll for the home screen: no card, no background, just the
 * model standing on the wallpaper. It uses the same viewer as the account screen.
 */
@Composable
fun OrityHomeDoll(
    account: Account?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playerSkin = remember { PlayerSkin(context) }
    var pageFinished by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { playerSkin.destroy() }
    }

    val skinFile = remember(account) { account?.getSkinFile()?.takeIf { it.exists() } }
    val capeFile = remember(account) { account?.getCapeFile()?.takeIf { it.exists() } }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                playerSkin.loadWebView(
                    context = ctx,
                    onPageFinished = {
                        pageFinished = true
                        playerSkin.startAnim(ModelAnimation.NewIdle)
                        //closer camera than the account screen so the doll fills its box
                        playerSkin.setAzimuthAndPitch(-35, 10, 40)
                    }
                )
            },
            update = {
                if (pageFinished) {
                    runCatching {
                        skinFile?.inputStream().use { playerSkin.loadSkin(it, account?.skinModelType) }
                    }
                    runCatching {
                        capeFile?.inputStream().use { playerSkin.loadCape(it) }
                    }
                }
            }
        )
    }
}
