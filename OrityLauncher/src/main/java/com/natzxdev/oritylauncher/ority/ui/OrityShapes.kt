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

import androidx.compose.ui.unit.Dp
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Ority's "blade" corner: two opposite corners stay sharp, the other two are cut round. */
fun orityBlade(round: Dp, sharp: Dp = 4.dp) = RoundedCornerShape(
    topStart = sharp,
    topEnd = round,
    bottomEnd = sharp,
    bottomStart = round
)

val OrityShapes = Shapes(
    extraSmall = orityBlade(10.dp, 3.dp),
    small = orityBlade(12.dp, 3.dp),
    medium = orityBlade(16.dp),
    large = orityBlade(20.dp, 5.dp),
    extraLarge = orityBlade(30.dp, 6.dp)
)
