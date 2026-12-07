package com.jarvis.assistant

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.app.NotificationCompat
import java.util.Locale

/** Visible, user-started wake phrase listener. Android/provider support varies. */
class WakeWordService : Service() {
    private var recognizer: SpeechRecognizer? = null
    private var listening = false
    private val channelId = "jarvis_wake_listener"

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val stopIntent = PendingIntent.getService(this, 2,
            Intent(this, WakeWordService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("J.A.R.V.I.S. is listening")
            .setContentText("Say “Hey JARVIS” to open your assistant. Tap Stop to disable.")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop listening", stopIntent)
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(41, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        } else startForeground(41, notification)
        beginRecognition()
    }

    private fun beginRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { stopSelf(); return }
        if (recognizer == null) recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { sr ->
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { listening = true }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { listening = false }
                override fun onError(error: Int) { listening = false; if (recognizer != null) sr.postRestart() }
                override fun onResults(results: Bundle?) { handle(results); listening = false; if (recognizer != null) sr.postRestart() }
                override fun onPartialResults(partialResults: Bundle?) { handle(partialResults) }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        startListeningNow()
    }

    private fun SpeechRecognizer.postRestart() {
        android.os.Handler(mainLooper).postDelayed({ if (recognizer != null && !listening) startListeningNow() }, 700)
    }

    private fun startListeningNow() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-GB")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        try { recognizer?.startListening(intent) } catch (_: Exception) { stopSelf() }
    }

    private fun handle(bundle: Bundle?) {
        val phrases = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
        if (phrases.any { it.lowercase(Locale.UK).contains("hey jarvis") || it.lowercase(Locale.UK).contains("hey, jarvis") }) {
            val open = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra("WAKE_WORD_TRIGGERED", true)
            startActivity(open)
            stopSelf()
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "JARVIS wake-word listener", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) stopSelf()
        return START_NOT_STICKY
    }
    override fun onDestroy() { recognizer?.destroy(); recognizer = null; super.onDestroy() }
    override fun onBind(intent: Intent?) = null
    companion object { const val ACTION_STOP = "com.jarvis.assistant.STOP_WAKE" }
}
