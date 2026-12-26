package com.sagar.jarvis

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private var onTranscript: ((String) -> Unit)? = null
    private var onStatus: ((String) -> Unit)? = null
    private var ttsReady = false

    private val micPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening() else speak("Microphone permission is required.")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        setContent {
            var status by remember { mutableStateOf("Ready. Tap the microphone to speak.") }
            var transcript by remember { mutableStateOf("") }
            var reply by remember { mutableStateOf("Good morning. Jarvis is ready.") }
            onTranscript = { transcript = it; val result = handleCommand(it); reply = result; status = "Command completed."; speak(result) }
            onStatus = { status = it }

            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Spacer(Modifier.height(20.dp))
                        Text("J A R V I S", style = MaterialTheme.typography.headlineLarge)
                        Text("PERSONAL ANDROID ASSISTANT", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(18.dp))
                        Text("◉", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
                        Text(status, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { requestAndListen() }, modifier = Modifier.fillMaxWidth().height(58.dp)) {
                            Text("🎙  TALK TO JARVIS")
                        }
                        OutlinedButton(onClick = { speak("Hello. I am Jarvis, your personal assistant.") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Test voice")
                        }
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("YOU SAID", style = MaterialTheme.typography.labelSmall)
                                Text(transcript.ifBlank { "Your voice command will appear here." })
                                HorizontalDivider()
                                Text("JARVIS", style = MaterialTheme.typography.labelSmall)
                                Text(reply)
                            }
                        }
                        Text(
                            "Prototype 0.1 • Tap-to-talk • Basic offline command routing. Always-on wake word and on-device LLM are not included yet.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) tts?.language = Locale.getDefault()
    }

    private fun speak(text: String) {
        if (ttsReady) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    private fun requestAndListen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            micPermission.launch(Manifest.permission.RECORD_AUDIO)
        } else startListening()
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            onStatus?.invoke("Speech recognition service is unavailable.")
            speak("Speech recognition is unavailable on this device.")
            return
        }
        recognizer?.destroy()
        recognizer = if (Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
        } else {
            onStatus?.invoke("On-device recognition unavailable; using device speech service.")
            SpeechRecognizer.createSpeechRecognizer(this)
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { onStatus?.invoke("Listening…") }
            override fun onBeginningOfSpeech() { onStatus?.invoke("Hearing you…") }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { onStatus?.invoke("Processing voice…") }
            override fun onError(error: Int) { onStatus?.invoke("Couldn't recognize speech. Tap and try again.") }
            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (text.isNullOrBlank()) onStatus?.invoke("No speech detected.")
                else onTranscript?.invoke(text)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer?.startListening(intent)
    }

    private fun handleCommand(raw: String): String {
        val command = raw.lowercase(Locale.getDefault()).trim()
        return when {
            command.contains("time") -> "The time is ${java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date())}."
            command.contains("open settings") || command == "settings" -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)); "Opening Settings."
            }
            command.contains("open youtube") || command == "youtube" -> launchPackage("com.google.android.youtube", "Opening YouTube.")
            command.contains("open whatsapp") || command == "whatsapp" -> launchPackage("com.whatsapp", "Opening WhatsApp.")
            command.contains("open chrome") || command == "chrome" -> launchPackage("com.android.chrome", "Opening Chrome.")
            command.contains("open camera") || command == "camera" -> {
                val i = Intent("android.media.action.IMAGE_CAPTURE")
                if (i.resolveActivity(packageManager) != null) { startActivity(i); "Opening Camera." } else "Camera app not found."
            }
            command.contains("hello") || command.contains("hi jarvis") -> "Hello! I am online and ready."
            else -> "I heard: $raw. I can currently tell the time and open Settings, YouTube, WhatsApp, Chrome or Camera."
        }
    }

    private fun launchPackage(packageName: String, message: String): String {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        return if (launch != null) { startActivity(launch); message } else "$packageName is not installed."
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
