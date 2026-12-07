J.A.R.V.I.S. V1.1 — FREE LOCAL ANDROID ASSISTANT
================================================

This is the next native Android source project. It is NOT a compiled or tested APK.
No paid AI API, subscription, paid search API, or API key is required.

WHAT V1.1 ADDS
--------------
- Experimental “Hey JARVIS” background phrase listener.
- A persistent foreground-service notification with a Stop listening action.
- Expanded Android controls: Wi-Fi, Bluetooth, location and sound settings;
  dialler; SMS composer; Maps; app launcher; calendar and battery tools.
- Free, keyless DuckDuckGo HTML search when you type commands such as
  “search web for the latest Autodesk Inventor news” or “look up ...”.
- Search result titles, snippets and URLs are passed to the on-device model
  so it can form an answer. The URLs are included for checking sources.
- Existing local LiteRT-LM chat and memory features remain.

IMPORTANT LIMITS — PLEASE READ
------------------------------
1. WAKE WORD IS EXPERIMENTAL, NOT A DEDICATED OFFLINE WAKE-WORD ENGINE.
   It uses Android's speech-recognition service and repeatedly listens for
   “Hey JARVIS”. Recognition providers may use the internet, may time out,
   may not support continuous listening, and may be stopped by Android or
   the phone's battery-management policies. It may not work with the screen
   off on every device/provider. It is not guaranteed to detect every phrase.
2. Start the listener from inside the open JARVIS app after granting microphone
   permission. Android 14+ restricts starting microphone foreground services
   from the background. The service shows a persistent notification while
   listening; use its Stop listening action or the Systems stop control.
   It does not auto-start at boot and does not hide microphone use.
3. “Hey JARVIS” opens the app. After it opens, use the Chat microphone button
   or type your request. This version does not silently record and transcribe
   a second command after the wake phrase.
4. Android does not permit unrestricted control for an ordinary app. Controls
   open the relevant system screen/app. JARVIS does not bypass permissions,
   unlock the phone, silently send SMS, make calls without confirmation,
   or change protected settings directly.
5. Web search is free and requires internet. Search queries are sent to
   DuckDuckGo; they are not private on-device searches. HTML parsing can break
   if the provider changes its page or blocks automated requests. Search is
   triggered only by explicit phrases: “search web for”, “search the web for”,
   “look up”, or “google”. It returns up to six search results, not full-page
   browsing or an autonomous agent that clicks through websites.
6. The project has not been compiled or tested on a physical Nothing Phone (1).
   GitHub Actions is the first compile check. If it fails, share the red error
   log/screenshot and the source can be corrected. Do not treat a failed or
   partial artifact as an installable APK.
7. The AI model is NOT included. Choose a compatible .litertlm model in
   Systems. GGUF files are not compatible with this runtime. Model speed,
   heat,
   memory use and battery life depend on the model and are not guaranteed.
8. Android speech recognition may require an online provider even though the
   LLM inference runs locally. Text-to-speech uses an installed UK voice if
   available.

BUILD WITHOUT A COMPUTER
------------------------
1. Extract this ZIP on your Android phone. Open the JARVIS_v1_1 folder.
2. Sign in to GitHub in your browser and create a repository named
   jarvis-android-v1-1. A public repository is simplest for the free Actions
   build. The source contains no private chats or AI model.
3. Upload the extracted project contents to the repository root, preserving
   folders such as app/ and .github/.
4. Open the repository's Actions tab. Enable Actions if GitHub asks.
5. Select “Build JARVIS V1.1 APK” and press Run workflow.
6. When the run finishes successfully, open it and download the artifact
   named JARVIS-V1.1-APK.
7. Extract the artifact and install app-debug.apk. Android may ask you to
   allow installation from the browser/files app.
8. Open JARVIS > Systems > Select Local Model and choose a compatible
   .litertlm file, then load it.
9. To use wake phrase: open JARVIS > Systems > Start background “Hey JARVIS”
   listener and grant microphone permission. Confirm the persistent notification
   appears. Say “Hey JARVIS” near the phone. Stop it from that notification.
10. To search: in Chat type “search web for <your query>” or “look up <topic>”.

GITHUB ACTIONS / COST
---------------------
The workflow uses GitHub-hosted Ubuntu, Java 17 and Gradle to run assembleDebug.
GitHub free usage limits apply; do not enable paid usage. This project itself
has no paid API or subscription. The phone needs internet for web search and
possibly speech recognition. Do not add payment details or paid API keys.

MODEL
-----
LiteRT-LM Android documentation:
https://developers.google.com/edge/litert-lm/android
Use a model explicitly published in .litertlm format for LiteRT-LM Android.
The app does not convert GGUF or other model formats.

PRIVACY
-------
Conversation and memory are stored in app-private local storage. Android backup
is disabled. Web-search terms leave the phone and are sent to DuckDuckGo when you
explicitly request a search. Microphone use is indicated by Android and the
persistent foreground-service notification. Uninstalling the app may remove
local data.

APP ID
------
com.jarvis.assistant
