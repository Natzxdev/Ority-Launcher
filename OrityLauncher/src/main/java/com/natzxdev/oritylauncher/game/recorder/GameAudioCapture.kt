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

package com.natzxdev.oritylauncher.game.recorder

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Process
import android.util.Log
import androidx.annotation.RequiresApi
import java.io.File
import java.io.FileDescriptor
import java.nio.ByteBuffer

private const val TAG = "GameAudioCapture"
private const val SAMPLE_RATE = 48_000
private const val CHANNELS = 2
private const val BYTES_PER_FRAME = CHANNELS * 2
private const val AUDIO_BIT_RATE = 128_000

/**
 * Menangkap audio game (hanya dari UID aplikasi ini) lewat AudioPlaybackCapture,
 * lalu meng-encode ke AAC dan menulisnya ke [outFile] (m4a).
 * Timestamp dihitung dari jumlah sampel, jadi bagian yang di-pause tidak masuk ke timeline.
 */
@RequiresApi(Build.VERSION_CODES.Q)
internal class GameAudioCapture(
    private val projection: MediaProjection,
    private val outFile: File
) {
    @Volatile var paused = false
    @Volatile private var running = false

    private var record: AudioRecord? = null
    private var codec: MediaCodec? = null
    private var muxer: MediaMuxer? = null
    private var thread: Thread? = null
    private var trackIndex = -1
    @Volatile private var muxerStarted = false

    @Suppress("MissingPermission")
    fun start(): Boolean {
        return try {
            val config = AudioPlaybackCaptureConfiguration.Builder(projection)
                .addMatchingUsage(AudioAttributes.USAGE_GAME)
                .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                .addMatchingUid(Process.myUid())
                .build()
            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
                .build()
            val minBuffer = AudioRecord.getMinBufferSize(
                SAMPLE_RATE, AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuffer <= 0) return false

            val rec = AudioRecord.Builder()
                .setAudioFormat(format)
                .setAudioPlaybackCaptureConfig(config)
                .setBufferSizeInBytes(minBuffer * 4)
                .build()
            if (rec.state != AudioRecord.STATE_INITIALIZED) {
                rec.release()
                return false
            }
            //kept right away, so release() in the catch below also covers a half-finished setup
            record = rec

            val mediaFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, SAMPLE_RATE, CHANNELS).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BIT_RATE)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16 * 1024)
            }
            val enc = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            codec = enc
            enc.configure(mediaFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)

            muxer = MediaMuxer(outFile.path, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            enc.start()
            rec.startRecording()
            running = true
            thread = Thread({ loop() }, "GameRecorder-Audio").also { it.start() }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start game audio capture: ${e.message}")
            release()
            false
        }
    }

    /** Menghentikan penangkapan. Mengembalikan true jika file audio berisi track yang valid. */
    fun stop(): Boolean {
        running = false
        runCatching { thread?.join(5000) }
        thread = null
        val ok = muxerStarted
        release()
        return ok
    }

    private fun loop() {
        val rec = record ?: return
        val buffer = ByteArray(8192)
        var totalFrames = 0L
        try {
            while (running) {
                val n = rec.read(buffer, 0, buffer.size)
                if (n < 0) break
                if (n == 0 || paused) continue
                val pts = totalFrames * 1_000_000L / SAMPLE_RATE
                if (!feed(buffer, n, pts)) break
                totalFrames += n / BYTES_PER_FRAME
                drain(false)
            }
            // EOS
            val enc = codec
            if (enc != null) {
                val idx = enc.dequeueInputBuffer(20_000)
                if (idx >= 0) {
                    enc.queueInputBuffer(idx, 0, 0, totalFrames * 1_000_000L / SAMPLE_RATE, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    drain(true)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Audio loop error: ${e.message}")
        }
    }

    private fun feed(data: ByteArray, size: Int, ptsUs: Long): Boolean {
        val enc = codec ?: return false
        var offset = 0
        var pts = ptsUs
        while (offset < size) {
            var idx = enc.dequeueInputBuffer(10_000)
            var tries = 0
            while (idx < 0 && tries < 5) {
                drain(false)
                idx = enc.dequeueInputBuffer(10_000)
                tries++
            }
            if (idx < 0) return false
            val input = enc.getInputBuffer(idx) ?: return false
            input.clear()
            val chunk = minOf(size - offset, input.remaining())
            input.put(data, offset, chunk)
            enc.queueInputBuffer(idx, 0, chunk, pts, 0)
            offset += chunk
            pts += (chunk / BYTES_PER_FRAME) * 1_000_000L / SAMPLE_RATE
        }
        return true
    }

    private fun drain(eos: Boolean) {
        val enc = codec ?: return
        val mux = muxer ?: return
        val info = MediaCodec.BufferInfo()
        var emptyTries = 0
        while (true) {
            val idx = enc.dequeueOutputBuffer(info, if (eos) 10_000 else 0)
            when {
                idx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!eos || ++emptyTries >= 100) return
                }
                idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (!muxerStarted) {
                        trackIndex = mux.addTrack(enc.outputFormat)
                        mux.start()
                        muxerStarted = true
                    }
                }
                idx >= 0 -> {
                    val out = enc.getOutputBuffer(idx)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) info.size = 0
                    if (out != null && info.size > 0 && muxerStarted) {
                        out.position(info.offset)
                        out.limit(info.offset + info.size)
                        mux.writeSampleData(trackIndex, out, info)
                    }
                    enc.releaseOutputBuffer(idx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                }
            }
        }
    }

    private fun release() {
        runCatching { record?.stop() }
        runCatching { record?.release() }
        record = null
        runCatching { codec?.stop() }
        runCatching { codec?.release() }
        codec = null
        runCatching { if (muxerStarted) muxer?.stop() }
        runCatching { muxer?.release() }
        muxer = null
    }
}

/** Menggabungkan file video (tanpa audio) dan file audio AAC ke satu MP4 tanpa re-encode. */
internal object RecordingMuxer {
    fun merge(video: File, audio: File, out: FileDescriptor): Boolean {
        val videoEx = MediaExtractor()
        val audioEx = MediaExtractor()
        var muxer: MediaMuxer? = null
        var started = false
        return try {
            videoEx.setDataSource(video.path)
            audioEx.setDataSource(audio.path)
            val vi = findTrack(videoEx, "video/")
            val ai = findTrack(audioEx, "audio/")
            if (vi < 0 || ai < 0) return false

            muxer = MediaMuxer(out, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val vt = muxer.addTrack(videoEx.getTrackFormat(vi))
            val at = muxer.addTrack(audioEx.getTrackFormat(ai))
            muxer.start()
            started = true
            copy(videoEx, vi, muxer, vt)
            copy(audioEx, ai, muxer, at)
            muxer.stop()
            started = false
            true
        } catch (e: Exception) {
            Log.e(TAG, "Merge failed: ${e.message}")
            false
        } finally {
            runCatching { if (started) muxer?.stop() }
            runCatching { muxer?.release() }
            runCatching { videoEx.release() }
            runCatching { audioEx.release() }
        }
    }

    private fun findTrack(ex: MediaExtractor, prefix: String): Int {
        for (i in 0 until ex.trackCount) {
            if (ex.getTrackFormat(i).getString(MediaFormat.KEY_MIME)?.startsWith(prefix) == true) return i
        }
        return -1
    }

    private fun copy(ex: MediaExtractor, track: Int, muxer: MediaMuxer, outTrack: Int) {
        val fmt = ex.getTrackFormat(track)
        val size = maxOf(
            4 * 1024 * 1024,
            if (fmt.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) fmt.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) else 0
        )
        val buffer = ByteBuffer.allocateDirect(size)
        val info = MediaCodec.BufferInfo()
        ex.selectTrack(track)
        while (true) {
            buffer.clear()
            val n = ex.readSampleData(buffer, 0)
            if (n < 0) break
            val flags = if ((ex.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
            info.set(0, n, ex.sampleTime, flags)
            muxer.writeSampleData(outTrack, buffer, info)
            ex.advance()
        }
        ex.unselectTrack(track)
    }
}
