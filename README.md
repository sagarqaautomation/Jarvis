# Jarvis Android MVP

A starter Android app for the OnePlus 15. This first milestone is a tap-to-talk voice shell.

## Included
- Kotlin + Jetpack Compose interface
- Text-to-Speech responses
- Android speech recognition (uses on-device recognition when Android reports it is available; otherwise falls back to the configured speech service)
- Basic commands: tell time; open Settings, YouTube, WhatsApp, Chrome, and Camera
- GitHub Actions workflow to build a debug APK in the cloud

## Not included yet
- Always-on "Hey Jarvis" wake-word detection
- A bundled on-device LLM
- Autonomous WhatsApp sending or unrestricted device control
- A signed Play Store release

## Build on GitHub using only your phone
1. Open this repository: https://github.com/sagarqaautomation/Jarvis
2. Open the repository's **Actions** tab.
3. Select **Build Jarvis APK** and tap **Run workflow**, or wait for the push build.
4. Open the completed run and download the `jarvis-debug-apk` artifact.
5. Extract the artifact ZIP and install `app-debug.apk`. Allow installation from your browser/files app when Android prompts.

## First run
Grant microphone permission. Tap **TALK TO JARVIS** and try:
- "What time is it?"
- "Open settings"
- "Open YouTube"
- "Open WhatsApp"
- "Open camera"

## Local AI next step
The OnePlus 15's 16 GB RAM is promising for quantized local inference. We will benchmark a small GGUF model using an Android-compatible llama.cpp build before bundling or integrating it. Do not assume this MVP already contains an LLM.
