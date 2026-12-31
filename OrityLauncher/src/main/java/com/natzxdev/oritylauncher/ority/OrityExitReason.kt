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

package com.natzxdev.oritylauncher.ority

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.natzxdev.oritylauncher.path.PathManager
import com.natzxdev.oritylauncher.ui.theme.showThemed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Test build only: shows why Android says the last game process ended. */
object OrityExitReason {
    suspend fun check(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val report = withContext(Dispatchers.IO) { runCatching { read(context) }.getOrNull() } ?: return
        MaterialAlertDialogBuilder(context)
            .setTitle("Game mati: kirim ini")
            .setMessage(report)
            .setPositiveButton("Salin") { _, _ ->
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("exit reason", report))
            }
            .setNegativeButton("Tutup", null)
            .showThemed()
    }

    /** A report for a game exit that was not shown yet, or null */
    @RequiresApi(Build.VERSION_CODES.R)
    private fun read(context: Context): String? {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = manager.getHistoricalProcessExitReasons(null, 0, 16)
            .firstOrNull { it.processName.endsWith(":game") } ?: return null
        if (info.reason == ApplicationExitInfo.REASON_EXIT_SELF && info.status == 0) return null

        val file = File(PathManager.DIR_LAUNCHER_LOGS, "exit_reason.txt")
        val stamp = info.timestamp.toString()
        if (file.exists() && file.useLines { it.firstOrNull() } == stamp) return null

        val memory = ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
        val time = SimpleDateFormat("dd/MM HH:mm:ss", Locale.US).format(Date(info.timestamp))
        val report = buildString {
            appendLine("waktu: $time")
            appendLine("alasan: ${reasonName(info.reason)} (${info.reason})")
            appendLine("status/sinyal: ${info.status}")
            appendLine("keterangan: ${info.description ?: "-"}")
            appendLine("RAM dipakai game: ${info.rss / 1024} MB")
            appendLine("RAM HP: ${memory.totalMem / 1048576} MB, kosong sekarang ${memory.availMem / 1048576} MB")
            append("HP: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}")
        }
        file.writeText("$stamp\n$report\n")
        //ANR traces are text, native tombstones are binary; both are kept next to the report
        runCatching {
            info.traceInputStream?.use { input ->
                File(PathManager.DIR_LAUNCHER_LOGS, "exit_trace.bin").outputStream().use { input.copyTo(it) }
            }
        }
        return report
    }

    private fun reasonName(reason: Int): String = when (reason) {
        ApplicationExitInfo.REASON_LOW_MEMORY -> "KEHABISAN RAM (dimatikan Android)"
        ApplicationExitInfo.REASON_CRASH_NATIVE -> "CRASH NATIVE"
        ApplicationExitInfo.REASON_CRASH -> "CRASH JAVA"
        ApplicationExitInfo.REASON_ANR -> "TIDAK MENANGGAPI (ANR)"
        ApplicationExitInfo.REASON_SIGNALED -> "DIMATIKAN SINYAL"
        ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "PAKAI SUMBER DAYA BERLEBIHAN"
        ApplicationExitInfo.REASON_EXIT_SELF -> "KELUAR SENDIRI"
        ApplicationExitInfo.REASON_USER_REQUESTED -> "DITUTUP PENGGUNA/SISTEM"
        else -> "LAINNYA"
    }
}
