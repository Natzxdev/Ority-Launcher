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

package com.natzxdev.oritylauncher.setting.enums

/** Resolusi keluaran perekam layar. [height] = sisi pendek video; 0 = ikuti ukuran layar game. */
enum class RecorderResolution(val height: Int) {
    NATIVE(0), P480(480), P720(720), P1080(1080), P1440(1440)
}

enum class RecorderFps(val fps: Int) {
    F24(24), F30(30), F60(60)
}

/** [bitsPerPixel] = bit per piksel per frame, dipakai untuk menghitung bitrate video. */
enum class RecorderQuality(val bitsPerPixel: Double) {
    LOW(0.06), MEDIUM(0.10), HIGH(0.18)
}

enum class RecorderAudio {
    OFF, MIC, GAME
}
