# JISAN BRO AI

## Phase status
- [x] Phase 1: project skeleton, theme, animated home screen (en/bn)
- [x] 2 (partial) Drawer menu, API Key (encrypted), Preferences incl. Auto Mode; settings saved, effects arrive with each module
- [x] 3 (partial) Gemini chat, saved history (file, 20 MB cap), personality modes, voice in/out via Android recognizer + TTS
- [x] 12 (partial) App Builder = planning conversation only; no APK building yet
- [ ] 4 Speech recognition / TTS (Android SpeechRecognizer, ElevenLabs via backend)
- [ ] 5 Installed app manager (QUERY_ALL_PACKAGES needs Play justification; use <queries> otherwise)
- [ ] 6 Accessibility service (screen reading, tap, scroll, back/home, per-app allow-list, emergency stop)
- [ ] 7 Notification listener + reply suggestions (confirm-before-send)
- [ ] 8 Wake word (foreground service, microphone type) + sleep mode
- [ ] 9 Camera (CameraX) + consent-gated vision
- [ ] 10 Agent planner/executor with approvals
- [ ] 11 Backend (Ktor/Node) holding Gemini/ElevenLabs keys
- [ ] 12 App Builder: cloud build worker (Docker + Gradle); APK only reported on real success

## Architecture
MVVM: ui/<feature> (Compose + ViewModel) -> domain (use cases) -> data (Room, DataStore, remote).
Modules gain `implemented = true` in HomeViewModel only when really working.

## Build
Open this folder in Android Studio (Ladybug+), let Gradle sync (it creates the wrapper), Run.
APK: Build > Build APK(s) -> app/build/outputs/apk/debug/

## Hero image
Put a transparent PNG at app/src/main/res/drawable/hero.png and it replaces the drawn companion
(floating + breathing animation is applied automatically).

## Done extras
- Loan Tracker and Mess Bazar: local storage, no network. AI voice commands for them come with Gemini chat.

## Optional images
Put `bg.png` in app/src/main/res/drawable/ for a full-screen home background (use your own image).
