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

import android.content.Context
import coil3.SingletonImageLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/*
 * Zero-risk performance helpers. Rules for every piece in this file:
 *  - never touch saves, mods or assets;
 *  - no experimental JVM flags;
 *  - everything is wrapped in try/catch and fails silently: if something goes wrong the launcher just continues normally.
 */

/**
 * 1 + 6. Log pipeline: a fixed-size ring buffer (last [CAPACITY] lines) with a spam filter, drained to the
 * listeners at most once every [FLUSH_MS] ms on a dedicated IO coroutine. The native side keeps writing the
 * full log file by itself, so nothing is lost on disk and the game never waits for the UI.
 */
object OrityLogPipeline {
    const val CAPACITY = 300
    const val FLUSH_MS = 1500L

    private val ring = arrayOfNulls<String>(CAPACITY)
    private var head = 0       // next write position
    private var size = 0
    private var last: String? = null
    private val lock = Any()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var job: Job? = null

    /** Called from the native log thread: cheap checks first, no allocation besides the line itself. */
    fun offer(line: String) {
        try {
            if (isSpam(line)) return
            synchronized(lock) {
                if (line == last) return        // consecutive duplicate
                last = line
                ring[head] = line
                head = (head + 1) % CAPACITY
                if (size < CAPACITY) size++
            }
        } catch (_: Throwable) {
            //ignore
        }
    }

    private fun isSpam(line: String): Boolean =
        line.isEmpty() || line.contains("/DEBUG]") || line.contains("[DEBUG]")

    /** Oldest-to-newest copy of the buffer; empties it. */
    private fun drain(): List<String> = synchronized(lock) {
        if (size == 0) return emptyList()
        val out = ArrayList<String>(size)
        val start = if (size < CAPACITY) 0 else head
        for (i in 0 until size) ring[(start + i) % CAPACITY]?.let { out.add(it) }
        java.util.Arrays.fill(ring, null)
        head = 0; size = 0
        out
    }

    /** Starts the periodic delivery. [deliver] receives a whole batch, off the native thread. */
    fun start(deliver: (List<String>) -> Unit) {
        if (job?.isActive == true) return
        job = scope.launch {
            while (isActive) {
                delay(FLUSH_MS)
                try {
                    //Log drainer runs at background priority so it never competes with the game or the touch thread
                    OrityThreads.withPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND) {
                        val batch = drain()
                        if (batch.isNotEmpty()) deliver(batch)
                    }
                } catch (_: Throwable) {
                    //keep draining; a failing listener must never stop the pipeline
                }
            }
        }
    }

    fun stop() {
        job?.cancel(); job = null
        drain()
    }
}

/**
 * 2. Zero-allocation touch buffer (skeleton). Events are stored in pre-allocated primitive arrays,
 * no boxing (no Integer / PointF / Object[]), and are replayed in the exact order they arrived
 * (ACTION_DOWN, ACTION_MOVE, ACTION_UP stay in sequence). A full buffer drops the oldest MOVE
 * first so DOWN/UP are never lost.
 *
 * Use: the producer calls [push] from the input callback, the consumer calls [drain] once per frame.
 */
class OrityTouchBuffer(private val capacity: Int = 256) {
    private val actions = IntArray(capacity)
    private val pointers = IntArray(capacity)
    private val xs = FloatArray(capacity)
    private val ys = FloatArray(capacity)
    private var head = 0
    private var count = 0

    fun interface Sink { fun onTouch(action: Int, pointerId: Int, x: Float, y: Float) }

    @Synchronized
    fun push(action: Int, pointerId: Int, x: Float, y: Float) {
        try {
            if (count == capacity && !dropOldestMove()) return
            val i = (head + count) % capacity
            actions[i] = action; pointers[i] = pointerId; xs[i] = x; ys[i] = y
            count++
        } catch (_: Throwable) {
            //ignore
        }
    }

    @Synchronized
    fun drain(sink: Sink) {
        try {
            while (count > 0) {
                val i = head
                head = (head + 1) % capacity
                count--
                sink.onTouch(actions[i], pointers[i], xs[i], ys[i])
            }
        } catch (_: Throwable) {
            count = 0; head = 0
        }
    }

    /** ACTION_MOVE == 2 in Android's MotionEvent; removes the oldest one while keeping the order of the rest. */
    private fun dropOldestMove(): Boolean {
        for (k in 0 until count) {
            val i = (head + k) % capacity
            if (actions[i] == 2) {
                for (j in k until count - 1) {
                    val a = (head + j) % capacity
                    val b = (head + j + 1) % capacity
                    actions[a] = actions[b]; pointers[a] = pointers[b]; xs[a] = xs[b]; ys[a] = ys[b]
                }
                count--
                return true
            }
        }
        return false
    }
}

/**
 * 3. Silent UI suspend. While a game is running the launcher UI should not spend CPU/GPU:
 * animations, timers and background polling check [suspended] (or collect it) and idle until it is false again.
 */
object OrityUiSuspend {
    private val _suspended = MutableStateFlow(false)
    val suspended: StateFlow<Boolean> = _suspended.asStateFlow()

    val isSuspended: Boolean get() = _suspended.value

    fun enter() { try { _suspended.value = true } catch (_: Throwable) { } }
    fun leave() { try { _suspended.value = false } catch (_: Throwable) { } }
}

/**
 * 4. Release heavy UI bitmaps (wallpaper, previews) before the game starts. Only the in-memory image cache
 * is cleared; the files stay on disk and are decoded again when the launcher is back on screen.
 * If decoding fails later the UI simply shows its normal background colour.
 */
object OrityMemory {
    fun releaseUiBitmaps(context: Context) {
        try {
            val loader = SingletonImageLoader.get(context.applicationContext)
            loader.memoryCache?.clear()
        } catch (_: Throwable) {
            //silently continue
        }
    }
}

/**
 * 5. Serialized IO queue. All file/cache/mod scanning goes through one single-threaded lane so that
 * they never pile up next to each other while the JVM is starting.
 */
@OptIn(ExperimentalCoroutinesApi::class)
object OrityIoQueue {
    val dispatcher = Dispatchers.IO.limitedParallelism(1)

    suspend fun <T> run(block: suspend () -> T): T = withContext(dispatcher) { block() }
}
