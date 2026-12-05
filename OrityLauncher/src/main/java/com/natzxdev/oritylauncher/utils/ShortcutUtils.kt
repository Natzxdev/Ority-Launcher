package com.natzxdev.oritylauncher.utils

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import com.natzxdev.oritylauncher.R
import com.natzxdev.oritylauncher.game.version.installed.Version
import com.natzxdev.oritylauncher.ui.activities.EXTRA_LAUNCH_VERSION
import com.natzxdev.oritylauncher.ui.activities.SplashActivity

object ShortcutUtils {
    fun pinVersion(context: Context, version: Version) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return
        if (!manager.isRequestPinShortcutSupported) return

        val intent = Intent(context, SplashActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(EXTRA_LAUNCH_VERSION, version.getVersionName())
        }

        val shortcut = ShortcutInfo.Builder(context, "version_${version.getVersionName()}")
            .setShortLabel(version.getVersionName())
            .setLongLabel(version.getVersionName())
            .setIcon(Icon.createWithResource(context, R.drawable.ic_rocket_launch_filled))
            .setIntent(intent)
            .build()

        manager.requestPinShortcut(shortcut, null)
    }
}
