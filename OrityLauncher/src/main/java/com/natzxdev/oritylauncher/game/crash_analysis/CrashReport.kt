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

package com.natzxdev.oritylauncher.game.crash_analysis

/** Mod yang disarankan untuk diunduh. [modId] = id di log, [slug] = tebakan slug Modrinth. */
data class SuggestedMod(
    val modId: String,
    val slug: String,
    val displayName: String,
    val gameVersion: String?,
    val loader: String?,
    val constraint: String?
)

/** Penyebab crash terstruktur hasil [CrashPatternParser]. */
sealed class CrashReason {
    data class MissingDependency(val requester: String, val mod: SuggestedMod) : CrashReason()
    data class WrongVersion(val requester: String, val mod: SuggestedMod, val installed: String) : CrashReason()
    data class RendererError(val renderer: String, val detail: String) : CrashReason()
    data class OutOfMemory(val allocatedMb: Int) : CrashReason()
    data class JavaVersion(val required: Int?, val current: String) : CrashReason()
    data class ModResolution(val detail: String) : CrashReason()
}

/**
 * Laporan siap tampil. Teks memakai resource string (mengikuti bahasa launcher), bukan teks hardcode.
 * [actionMod] tidak null jika layar crash boleh menawarkan unduh otomatis.
 */
data class CrashReport(
    val reason: CrashReason,
    val titleRes: Int,
    val descriptionRes: Int,
    val descriptionArgs: List<Any> = emptyList(),
    val suggestionRes: Int,
    val suggestionArgs: List<Any> = emptyList(),
    val modBadge: String? = null,
    val actionMod: SuggestedMod? = null
)
