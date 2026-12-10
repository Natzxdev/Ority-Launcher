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

package com.natzxdev.oritylauncher.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.natzxdev.oritylauncher.context.copyLocalFile
import com.natzxdev.oritylauncher.path.PathManager
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.utils.image.isImageFile
import com.natzxdev.oritylauncher.utils.video.isVideoFile
import dev.chrisbanes.haze.HazePositionStrategy
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.commons.io.FileUtils
import java.io.File

/**
 * 启动器背景管理
 */
class BackgroundViewModel: ViewModel() {
    val hazeState = HazeState().apply {
        this.positionStrategy = HazePositionStrategy.Auto
    }

    val backgroundFile: File = PathManager.FILE_LAUNCHER_BACKGROUND

    /**
     * 背景文件是否有效（存在，且是有效的视频或图片）
     */
    var isValid by mutableStateOf(false)
        private set

    /**
     * 背景文件是一个视频
     */
    var isVideo by mutableStateOf(false)
        private set

    /**
     * 背景文件是一个图片
     */
    var isImage by mutableStateOf(false)
        private set

    var refreshTrigger by mutableStateOf(false)
        private set

    private suspend fun updateState() {
        val (isImage0, isVideo0) = withContext(Dispatchers.IO) {
            val isImage = backgroundFile.isImageFile()
            //如果文件是图片，则不检查是否为视频
            val isVideo = if (!isImage) backgroundFile.isVideoFile() else false
            isImage to isVideo
        }
        //更新状态
        withContext(Dispatchers.Main) {
            isImage = isImage0
            isVideo = isVideo0
            isValid = backgroundFile.exists() && (isImage0 || isVideo0)
            refreshTrigger = !refreshTrigger
        }
    }

    init {
        viewModelScope.launch(Dispatchers.Main) {
            updateState()
        }
    }

    /**
     * Installs the bundled Ority wallpaper once, on first run.
     * If the user later removes the background it is not installed again.
     */
    suspend fun ensureDefaultWallpaper(context: Context) {
        if (AllSettings.orityDefaultWallpaperInstalled.state) return
        withContext(Dispatchers.IO) {
            runCatching {
                if (!backgroundFile.exists()) {
                    backgroundFile.parentFile?.mkdirs()
                    context.assets.open("ority_default_wallpaper.jpg").use { input ->
                        backgroundFile.outputStream().use { input.copyTo(it) }
                    }
                    updateState()
                }
            }
        }
        withContext(Dispatchers.Main) { AllSettings.orityDefaultWallpaperInstalled.save(true) }
    }

    suspend fun delete() {
        withContext(Dispatchers.IO) {
            FileUtils.deleteQuietly(backgroundFile)
            updateState()
        }
    }

    suspend fun import(context: Context, result: Uri) {
        withContext(Dispatchers.IO) {
            val temp = File(backgroundFile.parentFile, backgroundFile.name + ".new")
            try {
                temp.parentFile?.mkdirs()
                FileUtils.deleteQuietly(temp)
                context.copyLocalFile(result, temp)
                if (!temp.isImageFile() && !temp.isVideoFile()) {
                    //不是媒体类文件
                    error("The selected file is not an image or a video!")
                }
                //Only replace the current wallpaper once the new file is known to be good
                FileUtils.deleteQuietly(backgroundFile)
                if (!temp.renameTo(backgroundFile)) {
                    FileUtils.copyFile(temp, backgroundFile)
                }
                backgroundFile.setLastModified(System.currentTimeMillis())
                //Never reinstall the bundled default after the user picked their own
                AllSettings.orityDefaultWallpaperInstalled.save(true)
                updateState()
            } finally {
                FileUtils.deleteQuietly(temp)
            }
        }
    }
}

/**
 * 本地随时可以使用的背景图片管理 ViewModel
 * 由 MainActivity 的主题提供
 */
val LocalBackgroundViewModel = compositionLocalOf<BackgroundViewModel?> {
    error("No BackgroundViewModel provided")
}

@Composable
fun <E> influencedByBackground(
    value: E,
    influenced: E,
    enabled: Boolean = true
): E {
    return if (enabled) {
        if (LocalBackgroundViewModel.current?.isValid == true) {
            influenced
        } else {
            value
        }
    } else {
        value
    }
}