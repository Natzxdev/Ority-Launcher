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
import android.content.Context
import android.os.Process
import com.natzxdev.oritylauncher.game.path.getAssetsHome
import com.natzxdev.oritylauncher.game.path.getLibrariesHome
import com.natzxdev.oritylauncher.game.version.installed.Version
import com.natzxdev.oritylauncher.game.version.installed.VersionFolders
import com.natzxdev.oritylauncher.game.version.mod.AllModReader
import com.natzxdev.oritylauncher.path.PathManager
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.setting.launcherMMKV
import com.natzxdev.oritylauncher.utils.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.util.zip.ZipFile

private const val TAG = "ExperimentalMode"

/**
 * Experimental Mode: "Turbo Performance & Fast Loading (Beta)".
 *
 * One switch ([AllSettings.experimentalMode], stored with the other launcher settings in MMKV, which is
 * shared across processes, so the game process and the crash screen read the same value). It is OFF until
 * the user turns it on, and every function here does nothing while it is OFF, so the standard launch path
 * stays exactly as it was.
 *
 * What it adds, and where it plugs in:
 *  - JVM flags      -> [applyJvmArgs], called from `GameLauncher.progressFinalUserArgs`
 *  - env variables  -> [applyEnv], called from `GameLauncher.initEnv`
 *  - thread boost   -> [boostCurrentThread], called right before the JVM starts
 *  - fast loading   -> [canSkipIntegrityCheck] / [markVerified] / [hasTouchController] / [prewarm],
 *                      used by `LaunchGame` and warmed from `MainActivity` while the user is on the dashboard
 *  - silent cleanup -> [silentCleanup], called by `LaunchGame` just before the game starts
 *  - safety net     -> [onGameFailed] + [disable] (the crash screen offers "turn off and try again")
 *
 * Everything is wrapped so that a problem here can never stop a launch: on any error the standard
 * behavior is used. Heap pre-allocation (-Xms equal to -Xmx) is already how this launcher always starts
 * the game (see `Launcher.progressFinalUserArgs`), so it is not repeated here.
 */
object ExperimentalModeManager {
    private const val KEY_VERIFIED_PREFIX = "experimental_verified_"
    private const val KEY_MODS_PREFIX = "experimental_mods_"
    private const val KEY_SAFE_ONCE = "experimental_safe_once"

    private const val DAY_MS = 24L * 60 * 60 * 1000
    private const val SHADER_CACHE_MAX_AGE_MS = 14 * DAY_MS
    private const val ROTATED_LOG_MAX_AGE_MS = 7 * DAY_MS
    private const val LOG_TAIL_BYTES = 64 * 1024L

    /**
     * User flags that are dropped while this mode is ON: they slow the game down or break its start.
     * G1 and a pause target stay, so the choice of the user (or of the AI arguments) is kept.
     */
    private val CONFLICTING_PREFIXES = listOf(
        "-XX:+UseSerialGC", "-XX:+UseParallelGC", "-XX:+UseParallelOldGC", "-XX:+UseConcMarkSweepGC",
        "-XX:+UseZGC", "-XX:+UseShenandoahGC", "-XX:+UseEpsilonGC", "-XX:-UseG1GC",
        "-XX:TieredStopAtLevel",
        "-XX:+AlwaysPreTouch", "-XX:-AlwaysPreTouch",
        "-XX:+UseCompressedOops", "-XX:-UseCompressedOops",
        "-XX:+BytecodeVerificationRemote", "-XX:-BytecodeVerificationRemote",
        "-Xshare:", "-Xverify", "-noverify",
        "-Dorg.lwjgl.opengl.Display.allowSoftwareOpenGL"
    )

    /** Text the JVM prints when it refuses to start because of a bad option. */
    private val FLAG_FAILURE_MARKERS = listOf(
        "Unrecognized VM option", "Unrecognized option", "Invalid VM option",
        "Improperly specified VM option", "Conflicting collector combinations",
        "Could not create the Java Virtual Machine", "Error occurred during initialization of VM"
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var prewarmJob: Job? = null

    // ---------------------------------------------------------------------------------------------
    // State
    // ---------------------------------------------------------------------------------------------

    /** True only after the user switched it on. Any problem reading the setting counts as OFF. */
    fun isEnabled(): Boolean = try {
        AllSettings.experimentalMode.getValue()
    } catch (_: Throwable) {
        false
    }

    /** Turns the mode off (used by the crash screen) and forgets everything it cached. */
    fun disable() {
        try {
            AllSettings.experimentalMode.save(false)
        } catch (t: Throwable) {
            Logger.warning(TAG, "Could not save the OFF state", t)
        }
        clearAllCaches()
        runCatching { launcherMMKV().removeValueForKey(KEY_SAFE_ONCE) }
    }

    // ---------------------------------------------------------------------------------------------
    // JVM arguments
    // ---------------------------------------------------------------------------------------------

    /**
     * The JVM arguments of this mode. A flag already present in [current] is skipped, so the value chosen by
     * the user or by the AI arguments always wins. After a launch that was killed or rejected a flag, the next
     * one gets only the baseline flags.
     */
    private fun jvmArgs(current: List<String>, heapMb: Int, javaVersion: Int): List<String> {
        val base = listOf(
            //Unknown flags on this particular JVM are skipped instead of aborting its start
            "-XX:+IgnoreUnrecognizedVMOptions",
            "-Xshare:auto"
        )
        if (consumeSafeLaunch()) return base

        //Earlier 1.2.0 builds forced the C1-only compiler, no bytecode verification, another collector and
        //heap pre-touch, which crashed the game on many devices. None of that may come back here.
        val turbo = mutableListOf(
            //no statistics file that the kernel can stall the game on
            "-XX:+PerfDisableSharedMem",
            //fewer full collections while mods are loading
            "-XX:MetaspaceSize=128M",
            //temporary native buffers are not kept forever
            "-Djdk.nio.maxCachedBufferSize=262144"
        )
        //G1 is the default from Java 11 on, older runtimes only get its tuning when G1 was chosen
        if (javaVersion >= 11 || "-XX:+UseG1GC" in current) {
            turbo += "-XX:MaxGCPauseMillis=50"
            turbo += "-XX:+ParallelRefProcEnabled"
            turbo += "-XX:+ExplicitGCInvokesConcurrent"
            turbo += "-XX:G1ReservePercent=20"
            if (heapMb >= 1024) {
                //a bigger young generation means fewer short-lived objects reach the old one
                turbo += "-XX:+UnlockExperimentalVMOptions"
                turbo += "-XX:G1NewSizePercent=20"
            }
        }
        val taken = current.mapTo(HashSet()) { flagName(it) }
        return base + turbo.filter { flagName(it) !in taken }
    }

    /** "-XX:+Foo", "-XX:-Foo" and "-XX:Foo=1" all name Foo, "-Dkey=value" names -Dkey. */
    private fun flagName(arg: String): String =
        arg.removePrefix("-XX:").removePrefix("+").let { if (arg.startsWith("-XX:-")) it.removePrefix("-") else it }
            .substringBefore('=')

    /** True once after a launch that ended in a way these flags could have caused. */
    private fun consumeSafeLaunch(): Boolean = try {
        val kv = launcherMMKV()
        kv.decodeBool(KEY_SAFE_ONCE, false).also { if (it) kv.removeValueForKey(KEY_SAFE_ONCE) }
    } catch (_: Throwable) {
        false
    }

    /**
     * Adds [jvmArgs] to [args] (which must still be in front of the main class).
     *
     * @param keepUserFlags true for locked AI arguments, which were already checked for this device
     */
    fun applyJvmArgs(args: MutableList<String>, heapMb: Int, javaVersion: Int, keepUserFlags: Boolean) {
        if (!isEnabled()) return
        try {
            if (!keepUserFlags) args.removeAll { arg -> CONFLICTING_PREFIXES.any { prefix -> arg.startsWith(prefix) } }
            args.addAll(jvmArgs(args, heapMb, javaVersion))
        } catch (t: Throwable) {
            Logger.warning(TAG, "Could not apply the experimental JVM arguments", t)
        }
    }

    /**
     * Pre-touching commits the whole heap before the game starts. On a phone that is only safe when the
     * heap is a modest share of the device memory, otherwise Android may kill the game for using too much.
     */
    private fun canPreTouch(context: Context, heapMb: Int): Boolean = try {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
        val totalMb = info.totalMem / (1024L * 1024L)
        heapMb > 0 && heapMb * 2L <= totalMb
    } catch (_: Throwable) {
        false
    }

    // ---------------------------------------------------------------------------------------------
    // Environment variables and CPU
    // ---------------------------------------------------------------------------------------------

    /**
     * Adds the render environment variables. A variable the renderer already chose is left alone, so a
     * renderer plugin keeps its own settings. Variables the driver does not know are simply ignored.
     */
    fun applyEnv(envMap: MutableMap<String, String>) {
        if (!isEnabled()) return
        try {
            val experimental = listOf(
                //Forcing a GL version or present mode made several renderers fail at start, so only
                //the threaded GL dispatch is set
                "mesa_glthread" to "true"
            )
            for ((key, value) in experimental) {
                if (!envMap.containsKey(key)) envMap[key] = value
            }
            //The native side pins the game to the big/performance cores when this is set
            envMap["POJAV_BIG_CORE_AFFINITY"] = "1"
        } catch (t: Throwable) {
            Logger.warning(TAG, "Could not apply the experimental environment variables", t)
        }
    }

    /**
     * Raises the priority of the calling thread. Threads the JVM creates afterwards inherit it, so call this
     * on the thread that is about to start the JVM. Some ROMs refuse the highest level, so it steps down once.
     */
    fun boostCurrentThread() {
        if (!isEnabled()) return
        for (priority in intArrayOf(Process.THREAD_PRIORITY_URGENT_DISPLAY, Process.THREAD_PRIORITY_DISPLAY)) {
            try {
                Process.setThreadPriority(priority)
                return
            } catch (t: Throwable) {
                Logger.warning(TAG, "Could not set the thread priority to $priority", t)
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Fast loading
    // ---------------------------------------------------------------------------------------------

    /**
     * True when this version was fully verified before and nothing relevant changed since: same version
     * json, same client jar, same libraries and asset index folders (size and last-modified). Then the
     * launcher skips re-checking every library file. Changing the game version changes the fingerprint.
     */
    fun canSkipIntegrityCheck(version: Version): Boolean {
        if (!isEnabled()) return false
        return try {
            val fingerprint = integrityFingerprint(version)
            fingerprint.isNotEmpty() && launcherMMKV().decodeString(integrityKey(version)) == fingerprint
        } catch (t: Throwable) {
            Logger.warning(TAG, "Integrity fingerprint check failed, the normal check will run", t)
            false
        }
    }

    /** Remembers that this version is in a verified state. */
    fun markVerified(version: Version) {
        if (!isEnabled()) return
        try {
            val fingerprint = integrityFingerprint(version)
            if (fingerprint.isNotEmpty()) launcherMMKV().encode(integrityKey(version), fingerprint)
        } catch (t: Throwable) {
            Logger.warning(TAG, "Could not store the integrity fingerprint", t)
        }
    }

    /**
     * Whether the mods folder holds TouchController. The answer is cached against a cheap fingerprint of the
     * folder (file names, sizes and last-modified), so the mod jars are only opened again when something in
     * the folder changed. With the mode OFF, [compute] runs every time, as before.
     */
    suspend fun hasTouchController(modsDir: File, compute: suspend () -> Boolean): Boolean {
        if (!isEnabled()) return compute()

        val key = KEY_MODS_PREFIX + sha256(modsDir.absolutePath).take(24)
        val fingerprint = modsFingerprint(modsDir)
        try {
            val cached = launcherMMKV().decodeString(key)
            if (cached != null && fingerprint.isNotEmpty()) {
                val parts = cached.split('|')
                if (parts.size == 2 && parts[0] == fingerprint) return parts[1] == "1"
            }
        } catch (t: Throwable) {
            Logger.warning(TAG, "Could not read the mods cache", t)
        }

        val result = compute()
        try {
            if (fingerprint.isNotEmpty()) {
                launcherMMKV().encode(key, "$fingerprint|${if (result) "1" else "0"}")
            }
        } catch (t: Throwable) {
            Logger.warning(TAG, "Could not store the mods cache", t)
        }
        return result
    }

    /**
     * Background pre-warming, started while the user is still on the dashboard: fills the mods cache and
     * reads the version json and the client jar index so they are in the system file cache at launch time.
     */
    fun prewarm(version: Version) {
        if (!isEnabled()) return
        prewarmJob?.cancel()
        prewarmJob = scope.launch {
            try {
                val modsDir = VersionFolders.MOD.getDir(version.getGameDir())
                hasTouchController(modsDir) {
                    AllModReader(modsDir).readAllLocals().any { it.id == "touchcontroller" }
                }
                File(version.getVersionPath(), "${version.getVersionName()}.json")
                    .takeIf { it.isFile }
                    ?.readBytes()
                version.getClientJar()
                    .takeIf { it.isFile }
                    ?.let { jar -> ZipFile(jar).use { zip -> zip.size() } }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Logger.warning(TAG, "Pre-warm skipped", t)
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Silent cleanup
    // ---------------------------------------------------------------------------------------------

    /**
     * Before the JVM starts: removes old shader caches from the launcher cache and old rotated game logs.
     * It never touches the `saves` or `mods` folders, `latest.log` or crash reports.
     */
    suspend fun silentCleanup(gameDir: File) {
        if (!isEnabled()) return
        withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()

                //Only the shader cache folders, never the whole cache dir (it is also java.io.tmpdir)
                PathManager.DIR_CACHE.listFiles()?.forEach { entry ->
                    val name = entry.name.lowercase()
                    val isShaderCache = name.startsWith("mesa_shader_cache") || name == "shader_cache" || name == "shadercache"
                    if (isShaderCache && !isProtected(entry) && now - newestModified(entry) > SHADER_CACHE_MAX_AGE_MS) {
                        entry.deleteRecursively()
                    }
                }

                File(gameDir, "logs")
                    .takeIf { it.isDirectory && !isProtected(it) }
                    ?.listFiles { file -> file.isFile && file.name.endsWith(".log.gz") }
                    ?.forEach { file ->
                        if (now - file.lastModified() > ROTATED_LOG_MAX_AGE_MS) file.delete()
                    }
            } catch (t: Throwable) {
                Logger.warning(TAG, "Silent cleanup skipped", t)
            }
        }
    }

    private fun newestModified(entry: File): Long =
        entry.walkTopDown().maxOfOrNull { it.lastModified() } ?: entry.lastModified()

    /** Never operate on (or inside) a saves or mods folder. */
    private fun isProtected(file: File): Boolean = try {
        file.canonicalFile.invariantSeparatorsPath.split("/").any {
            it.equals("saves", ignoreCase = true) || it.equals("mods", ignoreCase = true)
        }
    } catch (_: Throwable) {
        true
    }

    // ---------------------------------------------------------------------------------------------
    // Failure handling
    // ---------------------------------------------------------------------------------------------

    /**
     * The game ended with a non-zero code while the mode was ON: write it to the launcher log (internal,
     * nothing is shown here) and drop the fast-path caches so the next launch checks everything again.
     */
    fun onGameFailed(exitCode: Int, isSignal: Boolean, logPath: String?) {
        if (!isEnabled()) return
        try {
            val flagRejected = looksLikeFlagFailure(readLogTail(logPath))
            Logger.warning(
                TAG,
                "Game exited with code $exitCode (signal=$isSignal) while Experimental Mode was ON. " +
                    "Probable cause: ${if (flagRejected) "a JVM flag was rejected" else "not clear from the log"}. " +
                    "Fast-path caches were dropped."
            )
            //killed (often out of memory) or a flag was rejected: start the next launch without the turbo flags
            if (isSignal || flagRejected) launcherMMKV().encode(KEY_SAFE_ONCE, true)
        } catch (t: Throwable) {
            Logger.warning(TAG, "Could not record the failed launch", t)
        }
        clearAllCaches()
    }

    /** Forget every fast-path cache this mode keeps (not the standard classpath cache, see [OrityClasspathCache]). */
    fun clearAllCaches() {
        try {
            val kv = launcherMMKV()
            kv.allKeys()
                ?.filter { it.startsWith(KEY_VERIFIED_PREFIX) || it.startsWith(KEY_MODS_PREFIX) }
                ?.forEach { kv.removeValueForKey(it) }
        } catch (t: Throwable) {
            Logger.warning(TAG, "Could not clear the caches", t)
        }
    }

    private fun looksLikeFlagFailure(log: String): Boolean =
        log.isNotEmpty() && FLAG_FAILURE_MARKERS.any { log.contains(it, ignoreCase = true) }

    private fun readLogTail(path: String?): String {
        if (path.isNullOrEmpty()) return ""
        return try {
            val file = File(path)
            if (!file.isFile) return ""
            RandomAccessFile(file, "r").use { raf ->
                val length = raf.length()
                val start = maxOf(0L, length - LOG_TAIL_BYTES)
                raf.seek(start)
                val buffer = ByteArray((length - start).toInt())
                raf.readFully(buffer)
                String(buffer, Charsets.UTF_8)
            }
        } catch (_: Throwable) {
            ""
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Fingerprints
    // ---------------------------------------------------------------------------------------------

    private fun integrityKey(version: Version): String =
        KEY_VERIFIED_PREFIX + sha256(version.getVersionName()).take(24)

    private fun integrityFingerprint(version: Version): String = try {
        val parts = listOf(
            File(version.getVersionPath(), "${version.getVersionName()}.json"),
            version.getClientJar(),
            File(getLibrariesHome()),
            File(getAssetsHome(), "indexes")
        )
        sha256(parts.joinToString("#") { "${it.absolutePath}:${it.length()}:${it.lastModified()}" })
    } catch (_: Throwable) {
        ""
    }

    private fun modsFingerprint(modsDir: File): String = try {
        val files = modsDir.listFiles { file -> file.isFile } ?: emptyArray<File>()
        val lines = files.map { "${it.name}:${it.length()}:${it.lastModified()}" }.sorted()
        sha256(lines.joinToString("\n") + "#" + modsDir.lastModified())
    } catch (_: Throwable) {
        ""
    }

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
