/*
 * Ority Launcher
 * Copyright (C) 2026 Natzxdev and Ority Team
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

package com.natzxdev.oritylauncher.ority.perf

import android.os.Process
import android.os.StrictMode
import com.natzxdev.oritylauncher.BuildConfig
import com.natzxdev.oritylauncher.game.account.AccountsManager
import com.natzxdev.oritylauncher.game.account.isLocalAccount
import com.natzxdev.oritylauncher.game.multirt.RuntimesManager
import com.natzxdev.oritylauncher.path.PathManager
import com.natzxdev.oritylauncher.setting.AllSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/*
 * Zero-risk / fail-silent optimizations. Rules for everything in this file:
 *  - nothing here touches saves, mods or the original game assets;
 *  - no risky JVM flags (no -noverify, no -Xshare:on, ...);
 *  - every entry point is wrapped in try/catch: if something goes wrong the launcher simply continues as before;
 *  - nothing blocks the main thread and nothing shows an error to the user.
 */

// -------------------------------------------------------------------------------------------------
// 3. Thread priority isolation
// -------------------------------------------------------------------------------------------------

object OrityThreads {
    @Volatile private var savedInputPriority: Int? = null

    private fun set(priority: Int) {
        try { Process.setThreadPriority(priority) } catch (_: Throwable) { /* not allowed on this device: ignore */ }
    }

    private fun current(): Int = try { Process.getThreadPriority(Process.myTid()) } catch (_: Throwable) { Process.THREAD_PRIORITY_DEFAULT }

    /** Touch / input thread: the most urgent priority a normal app may ask for. Call [restoreInput] when done. */
    fun boostInput() {
        if (savedInputPriority == null) savedInputPriority = current()
        set(Process.THREAD_PRIORITY_URGENT_DISPLAY)
    }

    fun restoreInput() {
        savedInputPriority?.let { set(it) }
        savedInputPriority = null
    }

    /** Runs [block] at [priority] on the calling thread and puts the old priority back afterwards. */
    inline fun <T> withPriority(priority: Int, block: () -> T): T {
        val old = try { Process.getThreadPriority(Process.myTid()) } catch (_: Throwable) { Process.THREAD_PRIORITY_DEFAULT }
        try { Process.setThreadPriority(priority) } catch (_: Throwable) { }
        try {
            return block()
        } finally {
            try { Process.setThreadPriority(old) } catch (_: Throwable) { }
        }
    }

    /** Shared lane for prefetch / cache / pre-warm work: two daemon threads at background priority. */
    val lowPriorityDispatcher: ExecutorCoroutineDispatcher by lazy {
        Executors.newFixedThreadPool(2) { runnable ->
            Thread({
                set(Process.THREAD_PRIORITY_LOWEST)
                runnable.run()
            }, "ority-low").apply { isDaemon = true }
        }.asCoroutineDispatcher()
    }
}

// -------------------------------------------------------------------------------------------------
// 1. Mojang endpoint pre-warm (read-only: DNS + one TCP connect, no request is sent)
// -------------------------------------------------------------------------------------------------

object OrityEndpointPreWarm {
    private val HOSTS = listOf(
        "api.minecraftservices.com",
        "sessionserver.mojang.com",
        "piston-meta.mojang.com"
    )
    private const val TIMEOUT_MS = 2500
    private const val MIN_INTERVAL_MS = 5 * 60_000L

    private val scope = CoroutineScope(SupervisorJob() + OrityThreads.lowPriorityDispatcher)
    private val lock = Any()
    @Volatile private var job: Job? = null
    @Volatile private var lastRun = 0L

    private fun isOnlineAccount(): Boolean = try {
        val account = AccountsManager.currentAccountFlow.value
        account != null && !account.isLocalAccount()
    } catch (_: Throwable) {
        false
    }

    /** Safe to call as often as you like: runs at most once every few minutes and only for online accounts. */
    fun start() {
        try {
            if (!isOnlineAccount() || OrityUiSuspend.isSuspended) return
            synchronized(lock) {
                val now = System.currentTimeMillis()
                if (job?.isActive == true || now - lastRun < MIN_INTERVAL_MS) return
                lastRun = now
                job = scope.launch {
                    for (host in HOSTS) {
                        if (!isActive) return@launch
                        warm(host)
                    }
                }
            }
        } catch (_: Throwable) {
            //ignore
        }
    }

    /** Called when the Play button is pressed: whatever is still running is dropped. */
    fun cancel() {
        try {
            synchronized(lock) { job?.cancel(); job = null }
        } catch (_: Throwable) {
            //ignore
        }
    }

    private suspend fun warm(host: String) {
        var socket: Socket? = null
        try {
            val address = withTimeoutOrNull(TIMEOUT_MS.toLong()) {
                runInterruptible { InetAddress.getByName(host) }
            } ?: return
            val s = Socket().also { socket = it }
            //A cancelled job closes the socket so the blocking connect ends right away
            currentCoroutineContext()[Job]?.invokeOnCompletion { runCatching { s.close() } }
            s.connect(InetSocketAddress(address, 443), TIMEOUT_MS)
        } catch (_: Throwable) {
            //offline, blocked, cancelled: ignore
        } finally {
            runCatching { socket?.close() }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 2. CDS archive (optional): built in the background, used only with -Xshare:auto
// -------------------------------------------------------------------------------------------------

object OrityCdsArchive {
    private const val MIN_ARCHIVE_BYTES = 1L * 1024 * 1024
    private const val DUMP_TIMEOUT_SEC = 240L
    private val building = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + OrityThreads.lowPriorityDispatcher)

    private fun dir() = File(PathManager.DIR_FILES_PRIVATE, "ority_cds").also { it.mkdirs() }

    /** One archive per runtime build: the name changes when libjvm.so changes, so a stale archive is never picked. */
    private fun archiveFor(runtimeHome: String): File {
        val libjvm = File(runtimeHome).walkTopDown().maxDepth(4).firstOrNull { it.name == "libjvm.so" }
        val stamp = "$runtimeHome|${libjvm?.length()}|${libjvm?.lastModified()}"
        return File(dir(), "cds_${stamp.hashCode().toUInt().toString(16)}.jsa")
    }

    /**
     * Arguments to add at launch: only when a valid archive exists. The JVM checks the archive itself with
     * -Xshare:auto and silently ignores it if it does not match, so this can never stop the game from starting.
     */
    fun launchArgs(runtimeHome: String, javaVersion: Int): List<String> = try {
        if (javaVersion < 17) emptyList()
        else archiveFor(runtimeHome).takeIf { it.isFile && it.length() >= MIN_ARCHIVE_BYTES }
            ?.let { listOf("-XX:SharedArchiveFile=${it.absolutePath}", "-Xshare:auto") }
            ?: emptyList()
    } catch (_: Throwable) {
        emptyList()
    }

    /** Builds the archive while the launcher is idle. Writes to a temp file, then renames it atomically. */
    fun buildInBackground() {
        try {
            if (OrityUiSuspend.isSuspended || !building.compareAndSet(false, true)) return
            scope.launch {
                try {
                    val name = AllSettings.javaRuntime.getValue()
                    val runtime = RuntimesManager.loadRuntime(name)
                    if (runtime.javaVersion < 17 || !runtime.isCompatible()) return@launch
                    val home = RuntimesManager.getRuntimeHome(name).absolutePath
                    val javaBin = File(home, "bin/java").takeIf { it.isFile } ?: return@launch

                    val target = archiveFor(home)
                    val failed = File(target.path + ".failed")
                    if ((target.isFile && target.length() >= MIN_ARCHIVE_BYTES) || failed.exists()) return@launch

                    val tmp = File(target.path + ".tmp")
                    tmp.delete()
                    val process = ProcessBuilder(javaBin.absolutePath, "-Xshare:dump", "-XX:SharedArchiveFile=${tmp.absolutePath}")
                        .redirectErrorStream(true) //one stream, one reader
                        .start()
                    //Drain the single stream so the child can never block on a full pipe
                    val drain = Thread {
                        OrityThreads.withPriority(Process.THREAD_PRIORITY_LOWEST) {
                            runCatching {
                                process.inputStream.use { input ->
                                    val buffer = ByteArray(64 * 1024)
                                    while (input.read(buffer) >= 0) { /* discard */ }
                                }
                            }
                        }
                    }.apply { isDaemon = true; start() }

                    val finished = process.waitFor(DUMP_TIMEOUT_SEC, TimeUnit.SECONDS)
                    if (!finished) process.destroyForcibly()
                    drain.join(2000)

                    if (finished && process.exitValue() == 0 && tmp.isFile && tmp.length() >= MIN_ARCHIVE_BYTES && tmp.renameTo(target)) {
                        return@launch
                    }
                    tmp.delete()
                    runCatching { failed.createNewFile() } //do not retry on every start
                } catch (_: Throwable) {
                    //not supported here (no exec permission, old JVM...): ignore
                } finally {
                    building.set(false)
                }
            }
        } catch (_: Throwable) {
            building.set(false)
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 4 + 6. Safe overhead trim and JVM argument de-duplication
// -------------------------------------------------------------------------------------------------

object OrityJvmArgs {
    /**
     * Applies the safe trims and CDS args, then removes duplicate / conflicting options.
     * [args] is the full command line: element 0 is the java binary and the main class and game arguments
     * stay exactly as they are. Any problem leaves the list unchanged.
     */
    fun optimize(args: MutableList<String>, runtimeHome: String, javaVersion: Int) {
        try {
            val work = ArrayList(args)
            trim(work)
            work.addAll(1, OrityCdsArchive.launchArgs(runtimeHome, javaVersion))
            dedupe(work)
            alignHeap(work)
            ensureShare(work)
            args.clear()
            args.addAll(work)
        } catch (_: Throwable) {
            //keep the original arguments
        }
    }

    /**
     * Properties that only switch off things the game never uses. Added right after the java binary so a
     * value typed by the user (which comes later) still wins. java.awt.headless is NOT touched: the launcher
     * runs AWT through Caciocavallo, which needs it to be false.
     */
    private fun trim(args: MutableList<String>) {
        val extra = ArrayList<String>()
        fun addProp(name: String, value: String) {
            if (args.none { it.startsWith("-D$name=") }) extra += "-D$name=$value"
        }
        addProp("log4j2.disableJmx", "true")
        addProp("com.sun.management.jmxremote", "false")
        val g1 = args.any { it == "-XX:+UseG1GC" }
        val dedupFlag = args.any { it.startsWith("-XX:+UseStringDeduplication") || it.startsWith("-XX:-UseStringDeduplication") }
        if (g1 && !dedupFlag) extra += "-XX:+UseStringDeduplication"
        args.addAll(1, extra)
    }

    /** Heap size in bytes of an -Xmx / -Xms style value ("2048M", "2g", "524288k", plain bytes), or null. */
    private fun heapBytes(arg: String, prefix: String): Long? = try {
        val v = arg.removePrefix(prefix).trim().lowercase()
        val unit = when (v.lastOrNull()) { 'k' -> 1L shl 10; 'm' -> 1L shl 20; 'g' -> 1L shl 30; else -> 1L }
        val num = (if (unit == 1L) v else v.dropLast(1)).toLong()
        num * unit
    } catch (_: Throwable) { null }

    /** If -Xms is smaller than -Xmx, raise it to -Xmx: no heap resizing pauses while the game runs. */
    private fun alignHeap(args: MutableList<String>) {
        try {
            val xmxIdx = args.indexOfLast { it.startsWith("-Xmx") }
            val xmsIdx = args.indexOfLast { it.startsWith("-Xms") }
            if (xmxIdx < 0 || xmsIdx < 0) return
            val xmx = heapBytes(args[xmxIdx], "-Xmx") ?: return
            val xms = heapBytes(args[xmsIdx], "-Xms") ?: return
            if (xms < xmx) args[xmsIdx] = "-Xms" + args[xmxIdx].removePrefix("-Xmx")
        } catch (_: Throwable) {
            //unchanged
        }
    }

    /** -Xshare:auto is the JVM default and the safe mode (falls back silently); add it only when no -Xshare option exists. */
    private fun ensureShare(args: MutableList<String>) {
        try {
            if (args.none { it.startsWith("-Xshare:") }) args.add(1, "-Xshare:auto")
        } catch (_: Throwable) {
            //unchanged
        }
    }

    /** Options that take the next token as their value. They are never touched, value and all. */
    private val VALUE_OPTIONS = setOf(
        "-cp", "-classpath", "--class-path", "-p", "--module-path", "--upgrade-module-path",
        "--add-modules", "--add-opens", "--add-exports", "--add-reads", "--patch-module",
        "--limit-modules", "-jar", "-m", "--module"
    )
    private val SIZE_OPTIONS = listOf("-Xmx", "-Xms", "-Xss", "-Xmn")

    /** Key that identifies "the same setting"; the last one wins. Null = keep as it is. */
    private fun keyOf(arg: String): String? = when {
        SIZE_OPTIONS.any { arg.startsWith(it) } -> arg.take(4)
        arg.startsWith("-Xshare:") -> "-Xshare"
        arg.startsWith("-Xverify") -> "-Xverify"
        arg.startsWith("-D") -> "-D" + arg.substring(2).substringBefore('=')
        arg.startsWith("-XX:+") || arg.startsWith("-XX:-") -> "-XX:" + arg.substring(5)
        arg.startsWith("-XX:") -> "-XX:" + arg.substring(4).substringBefore('=').substringBefore(':')
        arg.startsWith("-") -> arg //anything else: only exact copies are dropped
        else -> null
    }

    fun dedupe(args: MutableList<String>) {
        try {
            //JVM options end at the first token that is not an option (the main class)
            var end = 1
            var i = 1
            val protectedIdx = HashSet<Int>()
            while (i < args.size && args[i].startsWith("-")) {
                if (args[i] in VALUE_OPTIONS && i + 1 < args.size) {
                    protectedIdx += i; protectedIdx += i + 1
                    i += 2
                } else {
                    i++
                }
                end = i
            }

            val last = HashMap<String, Int>()
            for (j in 1 until end) {
                if (j in protectedIdx) continue
                keyOf(args[j])?.let { last[it] = j }
            }
            val result = ArrayList<String>(args.size)
            for (j in args.indices) {
                if (j in 1 until end && j !in protectedIdx) {
                    val key = keyOf(args[j])
                    if (key != null && last[key] != j) continue
                }
                result += args[j]
            }
            if (result.size != args.size) {
                args.clear()
                args.addAll(result)
            }
        } catch (_: Throwable) {
            //unchanged
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 5. Smart integrity cache: re-hash a file only when its size or modification time changed
// -------------------------------------------------------------------------------------------------

object OrityIntegrityCache {
    private const val MAX_ENTRIES = 80_000
    private val entries = ConcurrentHashMap<String, String>()
    private val loadLock = Any()
    @Volatile private var loaded = false
    private val dirty = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + OrityThreads.lowPriorityDispatcher)

    private fun cacheFile() = File(PathManager.DIR_FILES_PRIVATE, "ority_integrity.json")

    private fun signature(file: File, sha1: String) = "${file.length()}:${file.lastModified()}:${sha1.lowercase()}"

    private fun ensureLoaded() {
        if (loaded) return
        synchronized(loadLock) {
            if (loaded) return
            try {
                val f = cacheFile()
                if (f.isFile) {
                    val obj = JSONObject(f.readText())
                    obj.keys().forEach { key -> entries[key] = obj.getString(key) }
                }
            } catch (_: Throwable) {
                //damaged cache: forget it, everything is verified in full again
                entries.clear()
                runCatching { cacheFile().delete() }
            }
            loaded = true
        }
    }

    /** True only when this exact file (same size, same mtime) was already verified against this same SHA-1. */
    fun isUnchanged(file: File, expectedSha1: String): Boolean = try {
        ensureLoaded()
        entries[file.absolutePath] == signature(file, expectedSha1)
    } catch (_: Throwable) {
        false
    }

    fun remember(file: File, sha1: String) {
        try {
            ensureLoaded()
            entries[file.absolutePath] = signature(file, sha1)
            dirty.set(true)
        } catch (_: Throwable) {
            //ignore
        }
    }

    fun forget(file: File) {
        try {
            ensureLoaded()
            if (entries.remove(file.absolutePath) != null) dirty.set(true)
        } catch (_: Throwable) {
            //ignore
        }
    }

    /** Writes the cache in the background: temp file first, then an atomic rename. */
    fun flushAsync() {
        scope.launch {
            try {
                if (!dirty.compareAndSet(true, false)) return@launch
                if (entries.size > MAX_ENTRIES) {
                    entries.keys.filter { !File(it).exists() }.forEach { entries.remove(it) }
                }
                val obj = JSONObject()
                entries.forEach { (k, v) -> obj.put(k, v) }
                val target = cacheFile()
                val tmp = File(target.path + ".tmp")
                tmp.writeText(obj.toString())
                if (!tmp.renameTo(target)) {
                    tmp.delete()
                    dirty.set(true)
                }
            } catch (_: Throwable) {
                dirty.set(true)
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Release hygiene
// -------------------------------------------------------------------------------------------------

object OrityRelease {
    val isDebug: Boolean get() = BuildConfig.DEBUG

    /** Release builds never run StrictMode, even if a library switched it on. */
    fun ensureStrictModeOff() {
        if (isDebug) return
        try {
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX)
            StrictMode.setVmPolicy(StrictMode.VmPolicy.LAX)
        } catch (_: Throwable) {
            //ignore
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Page-cache warm-up: read-only, RAM only, lowest priority, cancelled on Play / leaving the dashboard
// -------------------------------------------------------------------------------------------------

object OrityPageWarmUp {
    private const val CHUNK = 64 * 1024
    private val scope = CoroutineScope(SupervisorJob() + OrityThreads.lowPriorityDispatcher)
    @Volatile private var job: Job? = null

    /** Reads the selected version's client jar and the LWJGL jars once, so the OS keeps them in its page cache. */
    fun start() {
        try {
            if (job?.isActive == true || OrityUiSuspend.isSuspended) return
            job = scope.launch {
                try {
                    val files = collect()
                    val buffer = ByteArray(CHUNK) //read into an empty buffer, the data is discarded
                    for (file in files) {
                        if (!isActive) return@launch
                        java.io.FileInputStream(file).use { input ->
                            while (isActive && input.read(buffer) >= 0) { /* page cache only */ }
                        }
                        kotlinx.coroutines.yield()
                    }
                } catch (_: Throwable) {
                    //ignore: it is only an optimization
                }
            }
        } catch (_: Throwable) {
            //ignore
        }
    }

    fun cancel() {
        try { job?.cancel(); job = null } catch (_: Throwable) { }
    }

    private fun collect(): List<File> {
        val result = ArrayList<File>()
        val version = com.natzxdev.oritylauncher.game.version.installed.VersionsManager.currentVersion.value
        version?.getClientJar()?.takeIf { it.isFile }?.let { result += it }
        val libs = File(com.natzxdev.oritylauncher.game.path.getLibrariesHome())
        if (libs.isDirectory) {
            val lwjgl = File(libs, "org/lwjgl")
            if (lwjgl.isDirectory) {
                lwjgl.walkTopDown().maxDepth(4)
                    .filter { it.isFile && it.extension == "jar" }
                    .take(40)
                    .forEach { result += it }
            }
        }
        return result
    }
}

/** Everything that is allowed to run while the launcher sits idle on the dashboard. */
object OrityIdleTasks {
    fun onDashboardIdle() {
        OrityEndpointPreWarm.start()
        OrityCdsArchive.buildInBackground()
        OrityPageWarmUp.start()
    }

    fun onPlayPressed() {
        OrityEndpointPreWarm.cancel()
        OrityPageWarmUp.cancel()
    }

    /** The dashboard is no longer in front: stop the warm-up work. */
    fun onDashboardLeft() {
        OrityPageWarmUp.cancel()
    }
}
