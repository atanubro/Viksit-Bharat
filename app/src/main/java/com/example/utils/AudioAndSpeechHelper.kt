package com.example.utils

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.data.content.MultilingualRepository
import java.io.File

class TtsManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = (status == TextToSpeech.SUCCESS)
        }
    }

    fun speak(text: String, languageCode: String) {
        if (!ready || text.isBlank()) return
        val locale = MultilingualRepository.localeFor(languageCode)
        val res = tts?.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(MultilingualRepository.localeFor("en"))
        }
        tts?.speak(text.take(3500), TextToSpeech.QUEUE_FLUSH, null, "vb_tts_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}

class ConsentAudioRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    var activeFilePath: String? = null
        private set

    fun startRecording(): Result<String> {
        return try {
            stopRecording()
            val dir = File(context.filesDir, "recordings")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "gd_recording_${System.currentTimeMillis()}.m4a")
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(96000)
            r.setAudioSamplingRate(44100)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            activeFilePath = file.absolutePath
            Result.success(file.absolutePath)
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Failed to start audio recording", e)
            stopRecording()
            Result.failure(e)
        }
    }

    fun stopRecording(): String? {
        val path = activeFilePath
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            recorder = null
        }
        return path
    }

    fun playRecording(path: String, onComplete: () -> Unit): Result<Unit> {
        return try {
            stopPlayback()
            val p = MediaPlayer().apply {
                setDataSource(path)
                setOnCompletionListener {
                    onComplete()
                    stopPlayback()
                }
                prepare()
                start()
            }
            player = p
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Playback failed", e)
            Result.failure(e)
        }
    }

    fun stopPlayback() {
        try {
            player?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            player = null
        }
    }

    fun deleteRecording(path: String): Boolean {
        stopPlayback()
        return try {
            File(path).delete()
        } catch (_: Exception) {
            false
        }
    }

    fun deleteAllRecordings(): Int {
        stopPlayback()
        stopRecording()
        val dir = File(context.filesDir, "recordings")
        var count = 0
        dir.listFiles()?.forEach { f ->
            if (f.delete()) count++
        }
        return count
    }
}
