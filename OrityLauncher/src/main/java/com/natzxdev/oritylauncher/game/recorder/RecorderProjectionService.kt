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

package com.natzxdev.oritylauncher.game.recorder

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.notification.NOTIFICATION_ID_RECORDER
import com.natzxdev.oritylauncher.notification.NotificationChannelData

/**
 * Foreground service bertipe mediaProjection (wajib sejak Android 14) yang memegang
 * MediaProjection untuk menangkap audio game. Berjalan di proses ":game", sama dengan GameRecorder.
 */
class RecorderProjectionService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        @Suppress("DEPRECATION")
        val data: Intent? = intent?.getParcelableExtra(EXTRA_DATA)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || data == null) {
            failAndStop()
            return START_NOT_STICKY
        }

        try {
            val channel = NotificationChannelData.RECORDER_CHANNEL
            val notification: Notification = NotificationCompat.Builder(this, channel.channelId)
                .setContentTitle(getString(R.string.recorder_notification_title))
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setSmallIcon(R.mipmap.ic_launcher)
                .build()
            startForeground(
                NOTIFICATION_ID_RECORDER,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )

            val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val projection = manager.getMediaProjection(resultCode, data)
                ?: throw IllegalStateException("MediaProjection unavailable")
            projection.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    GameRecorder.onProjectionStopped(applicationContext)
                }
            }, Handler(Looper.getMainLooper()))
            GameRecorder.onProjectionReady(applicationContext, projection)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create MediaProjection: ${e.message}")
            failAndStop()
        }
        return START_NOT_STICKY
    }

    private fun failAndStop() {
        GameRecorder.onProjectionFailed(applicationContext)
        stopSelf()
    }

    companion object {
        private const val TAG = "RecorderProjection"
        private const val EXTRA_RESULT_CODE = "result_code"
        private const val EXTRA_DATA = "data"

        fun start(context: Context, resultCode: Int, data: Intent) {
            val intent = Intent(context, RecorderProjectionService::class.java)
                .putExtra(EXTRA_RESULT_CODE, resultCode)
                .putExtra(EXTRA_DATA, data)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, RecorderProjectionService::class.java))
        }
    }
}
