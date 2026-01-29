# Scientific Calculator (Jetpack Compose + Kotlin + AI)

This repository contains a scaffold for a Scientific Calculator Android app using Kotlin, Jetpack Compose, MVVM, and Hilt with an AI explanations adapter for Gemini/OpenAI.

## Quick start
- Open project in Android Studio (Arctic Fox+ recommended).
- Add API keys for debugging: add `GEMINI_API_KEY` and/or `OPENAI_API_KEY` to `local.properties` (e.g., run `echo "GEMINI_API_KEY=your_key" >> local.properties`). In production, use secure provisioning or the in-app settings screen (store in encrypted prefs) and avoid hardcoding keys.

To open the debug key UI on a connected device or emulator: `adb shell am start -n com.example.scicalc/.DebugSettingsActivity`

Gradle wrapper: a minimal placeholder was added (`gradlew` + wrapper properties). If you don't have a Gradle installation, install Gradle or run `gradle wrapper` on a machine with Gradle to generate the wrapper JAR. After the wrapper is fully set up, build with `./gradlew assembleDebug`.

Graphing: enter an expression using variable `x` (for example `sin(x)`, `x^2 + 2*x`) on the main screen and press `Graph` to open the plotting view. The parser samples across x in [-10,10] by default.

AI privacy & sanitization: expressions sent to AI are sanitized to remove unexpected characters and sensitive input; still review what you send and provide a privacy policy that discloses data sent to third-party AI providers. Use the `DebugSettingsActivity` to configure keys and toggle provider (Gemini/OpenAI).
- Build: `./gradlew assembleDebug`.
- Run on emulator or device.

## Notes
- This scaffold includes:
  - Expression parser (shunting-yard)
  - ViewModel with basic state
  - Compose UI with explanation sheet
  - `GeminiClient` and `OpenAIClient` examples plus `AIRepository`
  - Encrypted preferences wrapper for secure key storage
  - Play Store and privacy policy placeholders

To switch between AI providers, set the `USE_GEMINI` boolean in the encrypted prefs (or update the `AppModule` provider logic).
## Play Store
Follow steps in the project `docs/PLAY_STORE.md` to prepare for signing and submission.

## License
MIT — see `LICENSE`.