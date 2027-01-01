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

package com.natzxdev.oritylauncher.game.recorder

import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.graphics.Paint
import android.graphics.Rect
import android.os.ParcelFileDescriptor
import com.natzxdev.oritylauncher.setting.AllSettings
import com.natzxdev.oritylauncher.setting.enums.RecorderAudio
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.provider.MediaStore
import android.util.Log
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.TextureView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "GameRecorder"
private const val MIN_VIDEO_BIT_RATE = 1_000_000L
private const val MAX_VIDEO_BIT_RATE = 60_000_000L

object GameRecorder {
    private val _state = MutableStateFlow(RecordingState.IDLE)
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    private val _elapsedMs = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    private val timerScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null
    @Volatile private var accumulatedMs = 0L
    @Volatile private var resumeTimeMs = 0L

    @Volatile private var recorder: MediaRecorder? = null
    @Volatile private var inputSurface: android.view.Surface? = null
    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null
    private val isCapturing = AtomicBoolean(false)
    @Volatile private var pendingUri: android.net.Uri? = null
    @Volatile private var pendingFile: File? = null

    // Opsi sesi rekaman (dibaca dari pengaturan saat start)
    @Volatile private var frameIntervalNs = 33_333_333L
    @Volatile private var nextFrameAtNs = 0L
    @Volatile private var outWidth = 0
    @Volatile private var outHeight = 0
    private var frameBitmap: Bitmap? = null
    //The game frame carries leftover alpha (sky, leaves, translucent HUD) that the screen ignores. Blending it
    //into the encoder surface piles those pixels up frame after frame until they turn white, so overwrite instead.
    private val scalePaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
    }
    private val outRect = Rect()
    @Volatile private var outputPfd: ParcelFileDescriptor? = null
    @Volatile private var appContext: Context? = null

    // Audio game (AudioPlaybackCapture via MediaProjection)
    @Volatile private var projection: MediaProjection? = null
    @Volatile private var pendingStartAfterProjection = false
    @Volatile private var audioCapture: GameAudioCapture? = null
    @Volatile private var videoTempFile: File? = null
    @Volatile private var audioTempFile: File? = null

    /** Dipanggil UI sebelum meminta izin proyeksi; rekaman otomatis mulai di [onProjectionReady]. */
    fun markPendingStartAfterProjection() {
        pendingStartAfterProjection = true
    }

    internal fun onProjectionReady(context: Context, mp: MediaProjection) {
        projection = mp
        if (pendingStartAfterProjection) {
            pendingStartAfterProjection = false
            start(context, RecorderAudio.GAME)
        } else {
            releaseProjection(context)
        }
    }

    internal fun onProjectionFailed(context: Context) {
        if (pendingStartAfterProjection) {
            pendingStartAfterProjection = false
            start(context, RecorderAudio.OFF)
        }
    }

    internal fun onProjectionStopped(context: Context) {
        projection = null
        RecorderProjectionService.stop(context)
    }

    private fun releaseProjection(context: Context) {
        val mp = projection
        projection = null
        runCatching { mp?.stop() }
        RecorderProjectionService.stop(context)
    }

    private fun computeOutputSize(viewW: Int, viewH: Int): Pair<Int, Int> {
        val target = AllSettings.recorderResolution.getValue().height
        var w = viewW
        var h = viewH
        if (target > 0) {
            h = target
            w = (viewW.toLong() * target / viewH).toInt()
        }
        return Pair((w.coerceAtLeast(2) / 2) * 2, (h.coerceAtLeast(2) / 2) * 2)
    }

    fun start(context: Context, audio: RecorderAudio = AllSettings.recorderAudio.getValue()) {
        if (_state.value != RecordingState.IDLE) return
        appContext = context.applicationContext

        val view = GameSurfaceRegistry.getView()
        if (view == null) {
            Log.e(TAG, "No game surface registered — cannot start recording")
            releaseProjection(context)
            return
        }

        val (w, h) = computeOutputSize(view.width.coerceAtLeast(2), view.height.coerceAtLeast(2))
        val fps = AllSettings.recorderFps.getValue().fps
        val bitRate = (w.toLong() * h * fps * AllSettings.recorderQuality.getValue().bitsPerPixel)
            .toLong().coerceIn(MIN_VIDEO_BIT_RATE, MAX_VIDEO_BIT_RATE).toInt()

        val mp = projection
        val useGameAudio = audio == RecorderAudio.GAME &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && mp != null
        val withMic = audio == RecorderAudio.MIC

        try {
            val (uri, file) = createOutputEntry(context)
            pendingUri = uri
            pendingFile = file
            outWidth = w
            outHeight = h
            frameIntervalNs = 1_000_000_000L / fps
            nextFrameAtNs = 0L

            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            //kept right away, so a failure while preparing still releases it
            recorder = rec
            rec.apply {
                if (withMic) setAudioSource(MediaRecorder.AudioSource.MIC)
                setVideoSource(MediaRecorder.VideoSource.SURFACE)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                if (withMic) {
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setAudioEncodingBitRate(128_000)
                    setAudioSamplingRate(44_100)
                }
                setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                setVideoSize(w, h)
                setVideoFrameRate(fps)
                setVideoEncodingBitRate(bitRate)
                if (useGameAudio) {
                    // Video direkam ke file sementara; audio game digabung saat berhenti.
                    val vf = File(context.cacheDir, "rec_video_tmp.mp4").also { it.delete() }
                    videoTempFile = vf
                    audioTempFile = File(context.cacheDir, "rec_audio_tmp.m4a").also { it.delete() }
                    setOutputFile(vf.path)
                } else {
                    val pfd = context.contentResolver.openFileDescriptor(uri, "w")
                        ?: throw IOException("Cannot open output for recording")
                    outputPfd = pfd
                    setOutputFile(pfd.fileDescriptor)
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaRecorder error what=$what extra=$extra")
                    cleanup()
                }
                prepare()
            }

            inputSurface = rec.surface
            rec.start()

            if (useGameAudio && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val capture = GameAudioCapture(mp!!, audioTempFile!!)
                if (capture.start()) audioCapture = capture
                else Log.w(TAG, "Game audio capture unavailable, recording video only")
            }

            // Prioritas rendah supaya perekaman tidak menyaingi thread render game (FPS game tetap terjaga).
            captureThread = HandlerThread("GameRecorder-Capture", android.os.Process.THREAD_PRIORITY_BACKGROUND).also { it.start() }
            captureHandler = Handler(captureThread!!.looper)

            isCapturing.set(true)
            _state.value = RecordingState.RECORDING

            accumulatedMs = 0L
            resumeTimeMs = System.currentTimeMillis()
            _elapsedMs.value = 0L
            startTimerTick()

            scheduleNextFrame()

            Log.i(TAG, "Recording started ${w}x${h}@$fps ${bitRate / 1000}kbps audio=$audio")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start recording: ${e.message}")
            cleanup()
        }
    }

    fun pause() {
        if (_state.value != RecordingState.RECORDING) return
        try {
            recorder?.pause()
            audioCapture?.paused = true
            accumulatedMs += System.currentTimeMillis() - resumeTimeMs
            timerJob?.cancel()
            timerJob = null
            _state.value = RecordingState.PAUSED
            Log.i(TAG, "Recording paused at ${accumulatedMs}ms")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to pause: ${e.message}")
        }
    }

    fun resume() {
        if (_state.value != RecordingState.PAUSED) return
        try {
            recorder?.resume()
            audioCapture?.paused = false
            nextFrameAtNs = 0L
            resumeTimeMs = System.currentTimeMillis()
            startTimerTick()
            _state.value = RecordingState.RECORDING
            scheduleNextFrame()
            Log.i(TAG, "Recording resumed")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resume: ${e.message}")
        }
    }

    fun stopAndSave(context: Context) {
        val current = _state.value
        if (current == RecordingState.IDLE || current == RecordingState.STOPPING) return
        _state.value = RecordingState.STOPPING
        isCapturing.set(false)

        timerJob?.cancel()
        timerJob = null

        captureHandler?.post { finalise(context) }
            ?: run { finalise(context) }
    }

    private fun scheduleNextFrame() {
        if (!isCapturing.get() || _state.value != RecordingState.RECORDING) return
        val now = System.nanoTime()
        if (nextFrameAtNs == 0L) nextFrameAtNs = now
        nextFrameAtNs += frameIntervalNs
        if (nextFrameAtNs < now) nextFrameAtNs = now // tertinggal: jangan kejar dengan burst
        captureHandler?.postDelayed({ captureFrame() }, (nextFrameAtNs - now) / 1_000_000L)
    }

    private fun captureFrame() {
        if (!isCapturing.get()) return
        if (_state.value != RecordingState.RECORDING) return

        val view = GameSurfaceRegistry.getView()
        val surface = inputSurface
        if (view == null || surface == null) { scheduleNextFrame(); return }

        when (view) {
            is SurfaceView -> captureFromSurfaceView(view, surface)
            is TextureView -> captureFromTextureView(view, surface)
            else           -> scheduleNextFrame()
        }
    }

    private fun captureFromSurfaceView(sv: SurfaceView, out: android.view.Surface) {
        val handler = captureHandler ?: return
        // PixelCopy langsung menskalakan ke ukuran keluaran, jadi resolusi rendah = kerja salin lebih ringan.
        val bmp = obtainFrameBitmap(outWidth.coerceAtLeast(2), outHeight.coerceAtLeast(2))
        PixelCopy.request(sv, bmp, { result ->
            if (result == PixelCopy.SUCCESS) drawToSurface(bmp, out)
            scheduleNextFrame()
        }, handler)
    }

    private fun captureFromTextureView(tv: TextureView, out: android.view.Surface) {
        val bmp = obtainFrameBitmap(tv.width.coerceAtLeast(1), tv.height.coerceAtLeast(1))
        if (tv.getBitmap(bmp) != null) drawToSurface(bmp, out)
        scheduleNextFrame()
    }

    /** Bitmap dipakai ulang antar frame (hanya diakses dari thread capture). */
    private fun obtainFrameBitmap(w: Int, h: Int): Bitmap {
        val cur = frameBitmap
        if (cur != null && cur.width == w && cur.height == h && !cur.isRecycled) return cur
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { frameBitmap = it }
    }

    @Suppress("DEPRECATION")
    private fun drawToSurface(bmp: Bitmap, surface: android.view.Surface) {
        runCatching {
            val canvas = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) surface.lockHardwareCanvas()
                else surface.lockCanvas(null)
            } catch (_: Exception) {
                surface.lockCanvas(null)
            }
            bmp.setHasAlpha(false)
            outRect.set(0, 0, canvas.width, canvas.height)
            canvas.drawBitmap(bmp, null, outRect, scalePaint)
            surface.unlockCanvasAndPost(canvas)
        }.onFailure { Log.w(TAG, "drawToSurface failed: ${it.message}") }
    }

    private fun startTimerTick() {
        timerJob?.cancel()
        timerJob = timerScope.launch {
            while (isActive) {
                _elapsedMs.value = accumulatedMs + (System.currentTimeMillis() - resumeTimeMs)
                delay(250L)
            }
        }
    }

    private fun finalise(context: Context) {
        try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            inputSurface?.release()
            inputSurface = null

            mergeGameAudioIfNeeded(context)

            pendingUri?.let { uri ->
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }
                try {
                    context.contentResolver.update(uri, values, null, null)
                    Log.i(TAG, "Recording saved: $uri")
                } catch (e: Exception) {
                    Log.e(TAG, "MediaStore update failed: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Finalise error: ${e.message}")
        } finally {
            //stop() throws on a very short recording, which skips the releases above
            runCatching { recorder?.release() }
            recorder = null
            runCatching { inputSurface?.release() }
            inputSurface = null
            releaseGameAudioResources(context)
            captureThread?.quit()
            captureThread = null
            captureHandler = null
            frameBitmap = null
            pendingUri = null
            pendingFile = null
            timerJob?.cancel()
            timerJob = null
            _elapsedMs.value = 0L
            accumulatedMs = 0L
            _state.value = RecordingState.IDLE
        }
    }

    /**
     * Mode audio game: hentikan penangkap audio, lalu gabungkan video + audio ke entri MediaStore.
     * Jika audio/penggabungan gagal, video tanpa audio tetap disimpan agar rekaman tidak hilang.
     */
    @SuppressLint("NewApi")
    private fun mergeGameAudioIfNeeded(context: Context) {
        val videoFile = videoTempFile ?: return
        val uri = pendingUri ?: return
        val audioFile = audioTempFile
        val capture = audioCapture
        audioCapture = null

        val hasAudio = capture?.stop() == true && audioFile != null && audioFile.length() > 0
        var merged = false
        if (hasAudio) {
            merged = runCatching {
                context.contentResolver.openFileDescriptor(uri, "rw")?.use {
                    RecordingMuxer.merge(videoFile, audioFile!!, it.fileDescriptor)
                } == true
            }.getOrDefault(false)
        }
        if (!merged) {
            Log.w(TAG, "Saving video without game audio")
            context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                videoFile.inputStream().use { it.copyTo(out) }
            }
        }
    }

    @SuppressLint("NewApi")
    private fun releaseGameAudioResources(context: Context) {
        runCatching { audioCapture?.stop() }
        audioCapture = null
        videoTempFile?.delete()
        audioTempFile?.delete()
        videoTempFile = null
        audioTempFile = null
        runCatching { outputPfd?.close() }
        outputPfd = null
        releaseProjection(context)
    }

    private fun cleanup() {
        isCapturing.set(false)
        appContext?.let { releaseGameAudioResources(it) }
        frameBitmap = null
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        runCatching { inputSurface?.release() }
        inputSurface = null
        captureThread?.quit()
        captureThread = null
        captureHandler = null
        timerJob?.cancel()
        timerJob = null
        _elapsedMs.value = 0L
        accumulatedMs = 0L
        _state.value = RecordingState.IDLE
    }

    private fun createOutputEntry(context: Context): Pair<android.net.Uri, File> {
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "OrityRec_$ts.mp4"
        val relPath = "Movies/Ority Recordings"

        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, relPath)
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }
        val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Failed to create MediaStore entry for recording")

        val publicMovies = android.os.Environment.getExternalStoragePublicDirectory(
            android.os.Environment.DIRECTORY_MOVIES
        )
        val file = File(publicMovies, "Ority Recordings/$fileName")
        return Pair(uri, file)
    }
}
