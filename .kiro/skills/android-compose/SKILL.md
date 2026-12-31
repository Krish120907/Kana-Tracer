---
name: android-compose
description: Use when writing app code (screens, navigation, state, theming) for the N5 study app, to keep the project structure and architecture consistent.
---

# Android Compose project rules

- Kotlin, Jetpack Compose, Material 3, single activity, MVVM, Navigation Compose.
- minSdk 26, package `com.example.n5study`, no `INTERNET` permission.
- Japanese audio via Android TextToSpeech (ja-JP).
- Progress in a JSON file using `org.json`; settings in SharedPreferences; content as read-only JSON in assets.
- Structure:
  - `app/src/main/assets/` — kana, strokes, vocab, kanji, grammar, reading, listening, questions (`.json`)
  - `app/src/main/java/.../` — `data/`, `drawing/`, `audio/`, `quiz/`, `ui/`
  - `tools/` — content conversion and validation scripts
- Bottom navigation tabs: Home, Learn, Practice, Test, Progress. Settings opens from Home.
- Furigana toggle in lessons; furigana off for N5 kanji in tests. Romaji off by default after kana lessons.
- No new libraries without asking the user first.
