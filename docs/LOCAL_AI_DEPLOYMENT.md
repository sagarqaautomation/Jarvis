# Jarvis: fully local Android deployment

## Target
- Android app in Kotlin/Jetpack Compose.
- Offline wake-word detection for “Hey Jarvis” using sherpa-onnx keyword spotting.
- Offline speech recognition using a sherpa-onnx Android model; do not fall back to Android SpeechRecognizer network services.
- Local LLM inference using llama.cpp and a compatible quantized GGUF model.
- Local conversation memory using Room/SQLite.
- Spoken responses using an offline Android TTS voice where available.

## Runtime design
1. User opens Jarvis and explicitly starts listening.
2. A microphone foreground service displays a persistent notification and runs keyword spotting.
3. On “Hey Jarvis”, the app records a short command and transcribes it locally.
4. The local LLM generates a response; the app speaks it with TTS.
5. Optional memory is stored only in the app's local database.

## Android constraints
- Start microphone listening while the app is visible and the user has granted microphone permission.
- Keep a foreground-service notification with a stop action while listening.
- Do not promise microphone listening after force-stop, and test screen-off and OEM battery management behavior.
- No cloud inference API, remote speech recognition fallback, or server-side conversation storage.

## Build and validation sequence
1. Implement and test offline wake-word detection and service lifecycle.
2. Add offline speech recognition and verify airplane-mode operation.
3. Integrate llama.cpp and begin with a small quantized GGUF model; benchmark memory, latency, heat, and battery on the target phone.
4. Add local memory and offline voice output.
5. Run Android CI, install the debug APK, and validate every feature with network disabled.

## Acceptance tests
- Wake word is detected with network disabled.
- Speech is transcribed with network disabled.
- LLM answers with network disabled.
- Conversation memory survives app restart and remains on-device.
- Listening is clearly indicated and can be stopped from the app/notification.
- No cloud speech or LLM endpoint is called.
