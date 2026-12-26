/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Modifications Copyright (C) 2026 Natzxdev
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

package com.natzxdev.oritylauncher.library

import com.natzxdev.oritylauncher.R

/**
 * Android Open Source Project
 * @see <a href="https://developer.android.com/topic/libraries/support-library">Android Open Source Project</a>
 */
private const val COPYRIGHT_AOSP = "Copyright © The Android Open Source Project"

/**
 * Ktor
 * @see <a href="https://ktor.io">Ktor</a>
 */
private const val COPYRIGHT_KTOR = "Copyright © 2000-2023 JetBrains s.r.o."

private const val LICENSE_MIT = "MIT License"
private const val LICENSE_OFL = "SIL Open Font License 1.1"
private const val LICENSE_LGPL_3 = "LGPL-3.0 License"
private const val LICENSE_AGPL_3 = "AGPL-3.0 License"
private const val LICENSE_BSD_3_CLAUSE = "BSD 3-Clause License"

private const val URL_KTOR = "https://ktor.io"

val libraryData = listOf(
    LibraryInfo("androidx-activity-compose", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/activity"),
    LibraryInfo("androidx-appcompat", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/appcompat"),
    LibraryInfo("androidx-compose-material3", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/compose-material3"),
    LibraryInfo("androidx-compose-ui", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/compose-ui"),
    LibraryInfo("androidx-constraintlayout-compose", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/develop/ui/compose/layouts/constraintlayout"),
    LibraryInfo("androidx-core-ktx", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/core"),
    LibraryInfo("androidx-core-splashscreen", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/core"),
    LibraryInfo("androidx-hilt-navigation-compose", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/hilt"),
    LibraryInfo("androidx-lifecycle", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/lifecycle"),
    LibraryInfo("androidx-material-icons-core", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/compose-material"),
    LibraryInfo("androidx-material-icons-extended", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/compose-material"),
    LibraryInfo("androidx-room", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/room"),
    LibraryInfo("androidx-webkit", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/webkit"),
    LibraryInfo("ANGLE", "Copyright 2018 The ANGLE Project Authors", License(LICENSE_BSD_3_CLAUSE, R.raw.angle_license), "http://angleproject.org/"),
    LibraryInfo("Apache Commons Codec", null, LICENSE_APACHE_2, "https://commons.apache.org/proper/commons-codec"),
    LibraryInfo("Apache Commons Compress", null, LICENSE_APACHE_2, "https://commons.apache.org/proper/commons-compress"),
    LibraryInfo("Apache Commons IO", null, LICENSE_APACHE_2, "https://commons.apache.org/proper/commons-io"),
    LibraryInfo("ASM", "Copyright © 2000-2011 INRIA, France Telecom", License(LICENSE_BSD_3_CLAUSE, R.raw.bsd_3_license), "https://asm.ow2.io/"),
    LibraryInfo("authlib-injector", "Copyright © yushijinhun and contributors", License(LICENSE_AGPL_3, net.burningtnt.terracotta.R.raw.terracotta_license), "https://github.com/yushijinhun/authlib-injector"),
    LibraryInfo("Caciocavallo", null, License("GPL-2.0 with Classpath Exception", R.raw.gpl_2_ce_license), "https://github.com/CaciocavalloSilano/caciocavallo"),
    LibraryInfo("Chakra Petch", "Copyright © 2018 The Chakra Petch Project Authors (https://github.com/m4rc1e/ChakraPetch), designed by Cadson Demak", License(LICENSE_OFL, R.raw.chakra_petch_license), "https://fonts.google.com/specimen/Chakra+Petch"),
    LibraryInfo("ByteHook", "Copyright © 2020-2024 ByteDance, Inc.", License(LICENSE_MIT, R.raw.bhook_license), "https://github.com/bytedance/bhook"),
    LibraryInfo("BuildKeys", "Copyright © 2026 MovTery", LICENSE_APACHE_2, "https://github.com/MovTery/BuildKeys"),
    LibraryInfo("Coil Compose", "Copyright © 2025 Coil Contributors", LICENSE_APACHE_2, "https://github.com/coil-kt/coil"),
    LibraryInfo("Coil Gifs", "Copyright © 2025 Coil Contributors", LICENSE_APACHE_2, "https://github.com/coil-kt/coil"),
    LibraryInfo("Coil Network Ktor", "Copyright © 2025 Coil Contributors", LICENSE_APACHE_2, "https://github.com/coil-kt/coil"),
    LibraryInfo("Coil SVG", "Copyright © 2025 Coil Contributors", LICENSE_APACHE_2, "https://github.com/coil-kt/coil"),
    LibraryInfo("compose-markdown", "Copyright © feiyin0719", License(LICENSE_MIT, R.raw.mit_license), "https://github.com/feiyin0719/ComposeMarkdown"),
    LibraryInfo("Dagger Hilt", "Copyright © The Dagger Authors", LICENSE_APACHE_2, "https://github.com/google/dagger"),
    LibraryInfo("Dear ImGui", "Copyright © 2014-2026 Omar Cornut", License(LICENSE_MIT, R.raw.mit_license), "https://github.com/ocornut/imgui"),
    LibraryInfo("FFmpeg", "Copyright © The FFmpeg developers", License("GPL-3.0 License", R.raw.gpl_3_license), "https://ffmpeg.org/"),
    LibraryInfo("Fishnet", "Copyright © 2025 Kyant", LICENSE_APACHE_2, "https://github.com/Kyant0/Fishnet"),
    LibraryInfo("gl4es_extra_extra", "Copyright © 2016-2018 Sebastien Chevalier; Copyright © 2013-2016 Ryan Hileman", License(LICENSE_MIT, R.raw.gl4es_license), "https://github.com/PojavLauncherTeam/gl4es_extra_extra"),
    LibraryInfo("Gson", "Copyright © 2008 Google Inc.", LICENSE_APACHE_2, "https://github.com/google/gson"),
    LibraryInfo("Haze", "Copyright © Chris Banes", LICENSE_APACHE_2, "https://github.com/chrisbanes/haze"),
    LibraryInfo("imgui-java", "Copyright © SpaiR and contributors", License(LICENSE_MIT, R.raw.mit_license), "https://github.com/SpaiR/imgui-java"),
    LibraryInfo("JNA", "Copyright © Timothy Wall and contributors", LICENSE_APACHE_2, "https://github.com/java-native-access/jna"),
    LibraryInfo("json-simple", null, LICENSE_APACHE_2, "https://github.com/fangyidong/json-simple"),
    LibraryInfo("kotlinx.coroutines", "Copyright © 2000-2020 JetBrains s.r.o.", LICENSE_APACHE_2, "https://github.com/Kotlin/kotlinx.coroutines"),
    LibraryInfo("ktor-client-cio", COPYRIGHT_KTOR, LICENSE_APACHE_2, URL_KTOR),
    LibraryInfo("ktor-client-content-negotiation", COPYRIGHT_KTOR, LICENSE_APACHE_2, URL_KTOR),
    LibraryInfo("ktor-client-core", COPYRIGHT_KTOR, LICENSE_APACHE_2, URL_KTOR),
    LibraryInfo("ktor-client-okhttp", COPYRIGHT_KTOR, LICENSE_APACHE_2, "https://ktor.io"),
    LibraryInfo("ktor-http", COPYRIGHT_KTOR, LICENSE_APACHE_2, URL_KTOR),
    LibraryInfo("ktor-serialization-kotlinx-json", COPYRIGHT_KTOR, LICENSE_APACHE_2, URL_KTOR),
    LibraryInfo("ktor-server-cio", COPYRIGHT_KTOR, LICENSE_APACHE_2, "https://ktor.io"),
    LibraryInfo("ktor-server-content-negotiation", COPYRIGHT_KTOR, LICENSE_APACHE_2, "https://ktor.io"),
    LibraryInfo("ktor-server-core", COPYRIGHT_KTOR, LICENSE_APACHE_2, "https://ktor.io"),
    LibraryInfo("libepoxy", "Copyright © 2013-2014 Intel Corporation and contributors", License(LICENSE_MIT, R.raw.mit_license), "https://github.com/anholt/libepoxy"),
    LibraryInfo("LunarCalendar", "Copyright © XhinLiang", LICENSE_APACHE_2, "https://github.com/XhinLiang/LunarCalendar"),
    LibraryInfo("LWJGL - Lightweight Java Game Library", "Copyright © 2012-present Lightweight Java Game Library All rights reserved.", License(LICENSE_BSD_3_CLAUSE, R.raw.lwjgl_license), "https://github.com/LWJGL/lwjgl3"),
    LibraryInfo("Material Components for Android", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://github.com/material-components/material-components-android"),
    LibraryInfo("material-color-utilities", "Copyright 2021 Google LLC", LICENSE_APACHE_2, "https://github.com/material-foundation/material-color-utilities"),
    LibraryInfo("MaterialKolor", null, License(LICENSE_MIT, R.raw.mit_license), "https://github.com/jordond/MaterialKolor"),
    LibraryInfo("Maven Artifact", "Copyright © The Apache Software Foundation", LICENSE_APACHE_2, "https://github.com/apache/maven/tree/maven-3.9.9/maven-artifact"),
    LibraryInfo("Media3", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/media3"),
    LibraryInfo("Mesa", "Copyright © The Mesa Authors", License(LICENSE_MIT, R.raw.mesa_license), "https://mesa3d.org/"),
    LibraryInfo("MiniDNS", null, LICENSE_APACHE_2, "https://github.com/minidns/minidns"),
    LibraryInfo("MMKV", "Copyright © 2018 THL A29 Limited, a Tencent company.", License(LICENSE_BSD_3_CLAUSE, R.raw.mmkv_license), "https://github.com/Tencent/MMKV"),
    LibraryInfo("NanoHTTPD", "Copyright © 2012-2016 nanohttpd", License(LICENSE_BSD_3_CLAUSE, R.raw.bsd_3_license), "https://github.com/NanoHttpd/nanohttpd"),
    LibraryInfo("Navigation 3", COPYRIGHT_AOSP, LICENSE_APACHE_2, "https://developer.android.com/jetpack/androidx/releases/navigation3"),
    LibraryInfo("NG-GL4ES", "Copyright © 2016-2018 Sebastien Chevalier; Copyright © 2013-2016 Ryan Hileman; Copyright © 2025-2026 BZLZHH", License(LICENSE_MIT, R.raw.ng_gl4es_license), "https://github.com/BZLZHH/NG-GL4ES"),
    LibraryInfo("OkHttp", "Copyright © 2019 Square, Inc.", LICENSE_APACHE_2, "https://github.com/square/okhttp"),
    LibraryInfo("Okio", "Copyright © 2013 Square, Inc.", LICENSE_APACHE_2, "https://square.github.io/okio/"),
    LibraryInfo("OpenAL Soft", "Copyright © OpenAL Soft contributors", License("LGPL-2.0-or-later", R.raw.sora_editor_license), "https://openal-soft.org/"),
    LibraryInfo("OpenJDK", "Copyright © Oracle and/or its affiliates", License("GPL-2.0 with Classpath Exception", R.raw.gpl_2_ce_license), "https://openjdk.org/"),
    LibraryInfo("OpenNBT", "Copyright © 2013-2021 Steveice10.", License(LICENSE_MIT, R.raw.opennbt_license), "https://github.com/GeyserMC/OpenNBT"),
    LibraryInfo("Process Phoenix", "Copyright © 2015 Jake Wharton", LICENSE_APACHE_2, "https://github.com/JakeWharton/ProcessPhoenix"),
    LibraryInfo("proxy-client-android", null, License(LICENSE_LGPL_3, R.raw.lgpl_3_license), "https://github.com/TouchController/TouchController"),
    LibraryInfo("Reorderable", "Copyright © 2023 Calvin Liang", LICENSE_APACHE_2, "https://github.com/Calvin-LL/Reorderable"),
    LibraryInfo("SDL3", "Copyright © 1997-2026 Sam Lantinga", License("zlib License", R.raw.zlib_license), "https://www.libsdl.org/"),
    LibraryInfo("shaderc", "Copyright © Google Inc.", LICENSE_APACHE_2, "https://github.com/google/shaderc"),
    LibraryInfo("skinview3d", "Copyright © 2014-2018 Kent Rasmussen; Copyright © 2017-2022 Haowei Wen, Sean Boult and contributors", License(LICENSE_MIT, R.raw.skinview3d_license), "https://github.com/bs-community/skinview3d"),
    LibraryInfo("sora-editor", "Copyright © 1991, 1999 Free Software Foundation, Inc.", License("LGPL-2.1 License", R.raw.sora_editor_license), "https://github.com/Rosemoe/sora-editor"),
    LibraryInfo("SPIRV-Cross", null, LICENSE_APACHE_2, "https://github.com/KhronosGroup/SPIRV-Cross"),
    LibraryInfo("SQLCipher", "Copyright © Zetetic LLC", License(LICENSE_BSD_3_CLAUSE, R.raw.bsd_3_license), "https://www.zetetic.net/sqlcipher/"),
    LibraryInfo("Terracotta", "Copyright © 2025 Burning_TNT", License(LICENSE_AGPL_3, net.burningtnt.terracotta.R.raw.terracotta_license), "https://github.com/burningtnt/Terracotta"),
    LibraryInfo("toml4j", "Copyright © 2013-2015 Moandji Ezana", License(LICENSE_MIT, R.raw.mit_license), "https://github.com/mwanji/toml4j"),
    LibraryInfo("virglrenderer", null, License(LICENSE_MIT, R.raw.mit_license), "https://gitlab.freedesktop.org/virgl/virglrenderer"),
    LibraryInfo("XZ for Java", "Copyright © The XZ for Java authors and contributors", License("0BSD License", R.raw.xz_java_license), "https://tukaani.org/xz/java.html"),
    LibraryInfo("zstd-jni", "Copyright © Luben Karavelov", License("BSD 2-Clause License", R.raw.bsd_2_license), "https://github.com/luben/zstd-jni")
)
