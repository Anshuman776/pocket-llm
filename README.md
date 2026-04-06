# ChatApp — Gemma3-1B On-Device AI Chat

A fully offline Android chat app powered by Google's Gemma3-1B model,
downloaded once from HuggingFace and running entirely on your device.

---
# Download Apk : https://drive.google.com/drive/folders/1q1o9EjPNIdth72SPAD_t4uEF5bSmiMGX
---
![WhatsApp Image 2026-04-06 at 23 43 07](https://github.com/user-attachments/assets/ff9d4601-1d47-4ea7-b9b3-533f63fb912b)

![WhatsApp Image 2026-04-06 at 23 43 07 (1)](https://github.com/user-attachments/assets/436f9506-ba44-4c4e-978c-9bee447895e3)


---

## 📋 Requirements

| Item | Requirement |
|------|-------------|
| Android Studio | Hedgehog (2023.1.1) or newer |
| Android Device | API 29+ (Android 10+) |
| RAM | 3GB+ recommended |
| Storage | 1.5GB free (for model) |
| First-launch internet | Yes (to download ~800MB model) |
| After download | 100% offline |

---

## 🚀 Setup Steps

### 1. Open in Android Studio
- Extract this zip
- Open Android Studio → File → Open → select the `ChatApp` folder
- Wait for Gradle sync to finish (first time may take 2–5 minutes)

### 2. Connect your phone
- Enable Developer Options on your Android phone
- Enable USB Debugging
- Connect via USB
- Select your device in the top toolbar

### 3. Run the app
- Press the ▶ Run button (or Shift+F10)
- Android Studio builds and installs the APK automatically

### 4. First launch on phone
- App shows a download screen
- Tap "Download Gemma3-1B"
- Wait for ~800MB download (keep Wi-Fi on)
- Model loads automatically
- Chat screen appears — start chatting!

---

## 📁 Project Structure

```
ChatApp/
├── app/src/main/
│   ├── java/com/chatapp/
│   │   ├── MainActivity.kt       ← UI logic, download flow, chat
│   │   ├── GemmaEngine.kt        ← Loads & runs Gemma3-1B via MediaPipe
│   │   ├── ModelDownloader.kt    ← Downloads model from HuggingFace
│   │   ├── MessageAdapter.kt     ← RecyclerView for chat bubbles
│   │   └── Message.kt            ← Data model
│   ├── res/layout/
│   │   ├── activity_main.xml     ← Download screen + chat screen
│   │   └── item_message.xml      ← Chat bubble layout
│   └── AndroidManifest.xml
├── app/build.gradle              ← MediaPipe dependency here
├── build.gradle
└── settings.gradle
```

---

## 🤖 Model Info

- **Model:** Gemma3-1B-IT (instruction tuned)
- **Source:** https://huggingface.co/litert-community/Gemma3-1B-IT
- **Format:** GGUF Q4_K_M (4-bit quantized)
- **Size:** ~800 MB
- **Inference:** Google MediaPipe LiteRT (tasks-genai)
- **Saved to:** `filesDir/models/gemma3-1b.gguf` on device

---

## 🔧 Key Dependency

In `app/build.gradle`:
```groovy
implementation 'com.google.mediapipe:tasks-genai:0.10.14'
```
This single library handles all on-device LLM inference.

---

## ⚡ Phase Roadmap

- ✅ Phase 1 — Chat UI (done)
- ✅ Phase 2 — Gemma3-1B download + on-device inference (this build)
- 🔜 Phase 3 — Streaming output, conversation memory, settings screen
