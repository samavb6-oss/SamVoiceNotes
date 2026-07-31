package com.sams.voicenotes.ui.recording

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Owns the platform recorder and writes AAC/MPEG-4 files to app-specific storage. */
class AudioRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun start(): File {
        check(recorder == null) { "A recording is already active." }
        val file = createOutputFile()
        val mediaRecorder = createMediaRecorder()
        try {
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mediaRecorder.setAudioEncodingBitRate(128_000)
            mediaRecorder.setAudioSamplingRate(44_100)
            mediaRecorder.setOutputFile(file.absolutePath)
            mediaRecorder.prepare()
            mediaRecorder.start()
            recorder = mediaRecorder
            outputFile = file
            return file
        } catch (error: Exception) {
            mediaRecorder.release()
            file.delete()
            throw error
        }
    }

    fun pause() {
        checkNotNull(recorder) { "No active recording." }.pause()
    }

    fun resume() {
        checkNotNull(recorder) { "No active recording." }.resume()
    }

    fun stop(): File? {
        val mediaRecorder = recorder ?: return null
        val file = outputFile
        return try {
            mediaRecorder.stop()
            file
        } catch (error: RuntimeException) {
            file?.delete()
            throw error
        } finally {
            mediaRecorder.release()
            recorder = null
            outputFile = null
        }
    }

    fun cancel() {
        val mediaRecorder = recorder ?: return
        try {
            mediaRecorder.reset()
        } finally {
            mediaRecorder.release()
            outputFile?.delete()
            outputFile = null
            recorder = null
        }
    }

    private fun createOutputFile(): File {
        val directory = File(
            context.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: context.filesDir,
            "recordings"
        )
        check(directory.exists() || directory.mkdirs()) {
            "Unable to create the recordings directory."
        }

        // Milliseconds make back-to-back recordings distinct; the suffix is a final guard
        // against collisions on devices whose clock resolution is lower.
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        var candidate = File(directory, "voice_note_$timestamp.m4a")
        var suffix = 1
        while (candidate.exists()) {
            candidate = File(directory, "voice_note_${timestamp}_$suffix.m4a")
            suffix++
        }
        return candidate
    }

    @Suppress("DEPRECATION")
    private fun createMediaRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
}
