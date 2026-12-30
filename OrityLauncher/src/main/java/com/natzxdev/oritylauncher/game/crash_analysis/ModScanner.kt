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

package com.natzxdev.oritylauncher.game.crash_analysis

import java.io.File
import java.util.jar.JarFile

object ModScanner {
    private val QUILT_ID = Regex("\"id\"\\s*:\\s*\"([^\"]+)\"")
    private val QUILT_NAME = Regex("\"name\"\\s*:\\s*\"([^\"]+)\"")
    private val TOML_ID = Regex("modId\\s*=\\s*\"([^\"]+)\"")
    private val TOML_NAME = Regex("displayName\\s*=\\s*\"([^\"]+)\"")
    private val TOML_VERSION = Regex("version\\s*=\\s*\"([^\"]+)\"")
    private val keyPatterns = java.util.concurrent.ConcurrentHashMap<String, Regex>()

    fun scanMods(gameHome: String): List<ModInfo> {
        val modsDir = File(gameHome, "mods")
        if (!modsDir.exists() || !modsDir.isDirectory) return emptyList()

        return modsDir.listFiles { f -> f.extension == "jar" }
            ?.mapNotNull { f -> parseModJar(f) }
            ?: emptyList()
    }

    /** Jar di folder mods yang id modnya cocok dengan salah satu [modIds] (tanpa membedakan huruf besar/kecil). */
    fun findJarsForMod(gameHome: String, modIds: Set<String>): List<File> {
        val modsDir = File(gameHome, "mods")
        if (!modsDir.isDirectory) return emptyList()
        val wanted = modIds.map { it.lowercase() }.toSet()
        return modsDir.listFiles { f -> f.extension == "jar" }
            ?.filter { f -> parseModJar(f)?.id?.lowercase() in wanted }
            ?: emptyList()
    }

    private fun parseModJar(file: File): ModInfo? {
        return try {
            JarFile(file).use { jar ->
                val fabricEntry = jar.getJarEntry("fabric.mod.json")
                if (fabricEntry != null) {
                    val json = jar.getInputStream(fabricEntry).bufferedReader().readText()
                    parseFabricModJson(json)
                } else {
                    val quiltEntry = jar.getJarEntry("quilt.mod.json")
                    if (quiltEntry != null) {
                        val json = jar.getInputStream(quiltEntry).bufferedReader().readText()
                        parseQuiltModJson(json)
                    } else {
                        val forgeEntry = jar.getJarEntry("META-INF/mods.toml")
                        if (forgeEntry != null) {
                            val toml = jar.getInputStream(forgeEntry).bufferedReader().readText()
                            parseForgeModToml(toml)
                        } else {
                            val neoForgeEntry = jar.getJarEntry("META-INF/neoforge.mods.toml")
                            if (neoForgeEntry != null) {
                                val toml = jar.getInputStream(neoForgeEntry).bufferedReader().readText()
                                parseForgeModToml(toml)
                            } else null
                        }
                    }
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseFabricModJson(json: String): ModInfo? {
        val id = extractString(json, "\"id\"") ?: return null
        val name = extractString(json, "\"name\"") ?: id
        val version = extractString(json, "\"version\"") ?: "unknown"
        return ModInfo(id, name, version)
    }

    private fun parseQuiltModJson(json: String): ModInfo? {
        val idMatch = QUILT_ID.find(json)
        val id = idMatch?.groupValues?.get(1) ?: return null
        val nameMatch = QUILT_NAME.find(json)
        val name = nameMatch?.groupValues?.get(1) ?: id
        val version = extractString(json, "\"version\"") ?: "unknown"
        return ModInfo(id, name, version)
    }

    private fun parseForgeModToml(toml: String): ModInfo? {
        val modIdMatch = TOML_ID.find(toml)
        val id = modIdMatch?.groupValues?.get(1) ?: return null
        val nameMatch = TOML_NAME.find(toml)
        val name = nameMatch?.groupValues?.get(1) ?: id
        val versionMatch = TOML_VERSION.find(toml)
        val version = versionMatch?.groupValues?.get(1) ?: "unknown"
        return ModInfo(id, name, version)
    }

    private fun extractString(text: String, key: String): String? {
        val regex = keyPatterns.getOrPut(key) {
            Regex("$key\\s*:\\s*\"([^\"]+)\"".replace("\"", "\\\""))
        }
        return regex.find(text)?.groupValues?.get(1)
    }
}
