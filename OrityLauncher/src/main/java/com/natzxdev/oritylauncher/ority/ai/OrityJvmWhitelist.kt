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

package com.natzxdev.oritylauncher.ority.ai

/**
 * Whitelist of the JVM options "AI Auto Custom JVM" may use. Everything else is dropped.
 * Pure Kotlin on purpose; worker-jvm/worker.js applies the same rules.
 */
object OrityJvmWhitelist {
    const val G1 = "G1"
    const val ZGC = "ZGC"
    const val SHENANDOAH = "Shenandoah"
    private const val MAX_FLAGS = 16

    data class Limits(
        val javaVersion: Int,
        val cores: Int,
        val minHeapMb: Int,
        val maxHeapMb: Int,
        val gcs: Set<String>
    )

    data class Arg(val flag: String, val reason: String)

    /** [heapMb] is 0 when no heap size was proposed. [args] never contains -Xms/-Xmx. */
    data class Plan(val heapMb: Int, val heapReason: String, val args: List<Arg>) {
        val isValid: Boolean get() = args.isNotEmpty() && args.size + (if (heapMb > 0) 1 else 0) >= 2
        fun argsLine(): String = args.joinToString(" ") { it.flag }
    }

    private val COLLECTORS = mapOf("UseG1GC" to G1, "UseZGC" to ZGC, "UseShenandoahGC" to SHENANDOAH)
    private val G1_ONLY = mapOf(
        "MaxGCPauseMillis" to 10..500,
        "G1ReservePercent" to 5..30,
        "InitiatingHeapOccupancyPercent" to 10..80,
        "G1HeapWastePercent" to 2..20,
        "G1MixedGCCountTarget" to 2..32
    )
    private val ANY_GC = mapOf(
        "MaxTenuringThreshold" to 1..15,
        "SurvivorRatio" to 2..64,
        "SoftRefLRUPolicyMSPerMB" to 0..2500
    )
    private val SIMPLE_BOOL = setOf("ParallelRefProcEnabled", "DisableExplicitGC", "PerfDisableSharedMem")

    private val XMX = Regex("-Xmx(\\d{1,7})([mMgG])")
    private val XSS = Regex("-Xss(\\d{1,6})([kKmM])")
    private val BOOL = Regex("-XX:\\+([A-Za-z0-9]+)")
    private val VALUE = Regex("-XX:([A-Za-z0-9]+)=(\\d{1,6})([mM]?)")

    fun sanitize(input: List<Arg>, limits: Limits): Plan {
        val items = input.map { it.copy(flag = it.flag.trim()) }.take(64)
        var gc = items.firstNotNullOfOrNull { arg ->
            BOOL.matchEntire(arg.flag)?.let { COLLECTORS[it.groupValues[1]] }?.takeIf { it in limits.gcs }
        }
        val wantsG1 = items.any { arg -> VALUE.matchEntire(arg.flag)?.groupValues?.get(1) in G1_ONLY }
        val out = LinkedHashMap<String, Arg>()
        if (gc == null && wantsG1 && G1 in limits.gcs) {
            gc = G1
            out["UseG1GC"] = Arg("-XX:+UseG1GC", "")
        }

        var heapMb = 0
        var heapReason = ""
        val parallel = items.firstNotNullOfOrNull { arg ->
            VALUE.matchEntire(arg.flag)?.takeIf { it.groupValues[1] == "ParallelGCThreads" && it.groupValues[3].isEmpty() }
                ?.groupValues?.get(2)?.toInt()?.takeIf { it in 1..limits.cores }
        }

        for (arg in items) {
            if (out.size >= MAX_FLAGS) break
            val flag = arg.flag
            val xmx = XMX.matchEntire(flag)
            val xss = XSS.matchEntire(flag)
            val bool = BOOL.matchEntire(flag)
            val value = VALUE.matchEntire(flag)
            if (xmx != null) {
                if (heapMb > 0) continue
                val raw = xmx.groupValues[1].toLong() * if (xmx.groupValues[2].lowercase() == "g") 1024L else 1L
                if (raw <= 0L) continue
                val top = maxOf(limits.minHeapMb, limits.maxHeapMb)
                heapMb = (raw.coerceIn(limits.minHeapMb.toLong(), top.toLong()).toInt() / 64 * 64).coerceAtLeast(limits.minHeapMb)
                heapReason = arg.reason
            } else if (xss != null) {
                val kb = xss.groupValues[1].toInt() * if (xss.groupValues[2].lowercase() == "m") 1024 else 1
                if (kb in 512..8192) out.putIfAbsent("Xss", arg)
            } else if (bool != null) {
                val name = bool.groupValues[1]
                val allowed = when {
                    name in COLLECTORS -> COLLECTORS[name] == gc
                    name == "UseStringDeduplication" -> gc == G1 || limits.javaVersion >= 18
                    name == "ZGenerational" -> gc == ZGC && limits.javaVersion in 21..23
                    else -> name in SIMPLE_BOOL
                }
                if (allowed) out.putIfAbsent(name, arg)
            } else if (value != null) {
                val name = value.groupValues[1]
                val number = value.groupValues[2].toInt()
                val megabytes = value.groupValues[3].isNotEmpty()
                val allowed = when {
                    name == "G1HeapRegionSize" -> gc == G1 && megabytes && number in 1..32 && number and (number - 1) == 0
                    name == "ReservedCodeCacheSize" -> megabytes && number in 64..512
                    megabytes -> false
                    name in G1_ONLY -> gc == G1 && number in G1_ONLY.getValue(name)
                    name in ANY_GC -> number in ANY_GC.getValue(name)
                    name == "ParallelGCThreads" -> number in 1..limits.cores
                    name == "ConcGCThreads" -> number >= 1 && number <= maxOf(1, limits.cores / 2) &&
                            (parallel == null || number <= parallel)
                    else -> false
                }
                if (allowed) out.putIfAbsent(name, arg)
            }
        }
        return Plan(heapMb, heapReason, out.values.toList())
    }
}
