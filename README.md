# N5 Japanese Study App

An offline Android app for JLPT N5 preparation.  
Package: `com.example.n5study` · minSdk 26 · targetSdk 34

---

## Features

| Phase | Feature | Status |
|---|---|---|
| 1 | Project skeleton, navigation, Material 3 theme | ✅ done |
| 2 | Content pipeline (kana, vocab, kanji, grammar assets) | ✅ done |
| 3 | Kana tracing with stroke matching | ✅ done |
| 4 | Learn screens (kana, vocab, kanji, grammar) | ✅ done |
| 5 | Flashcards and SRS review system | ✅ done |
| 6 | Grammar drills (fill-in-the-blank) | ✅ done |
| 7 | Reading comprehension passages | ✅ done |
| 8 | Listening practice with TTS | ✅ done |
| 9 | Mock tests (3 sets), Progress screen, Settings polish | ✅ done |
| 10 | Release APK (R8, signing, README) | ✅ done |

---

## Content

| Asset | Items |
|---|---|
| Kana (hiragana + katakana) | 151 characters with stroke data |
| Vocabulary | 700 words (661 with example sentences) |
| Kanji | 79 characters with readings and examples |
| Grammar patterns | 81 patterns with examples and common-mistake notes |
| Reading passages | 6 passages, 17 questions |
| Listening items | 20 items (task × 7, key-point × 6, quick-response × 7) |
| Mock test questions | 87 questions across 3 full sets |

> All Japanese content is marked `reviewed: false`.  
> See [`UNREVIEWED.md`](UNREVIEWED.md) for the full report and review priority list.

---

## Building

### Prerequisites

| Tool | Version |
|---|---|
| JDK | 17+ |
| Android SDK | platform-34, build-tools 34.0.0 |
| Gradle | 8.9 (wrapper included) |

Point `local.properties` at your SDK:

```
sdk.dir=/path/to/android-sdk
```

### Debug build

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

### Release (unsigned)

```bash
./gradlew assembleRelease
```

APK: `app/build/outputs/apk/release/app-release-unsigned.apk`

### Release (signed)

Add these four lines to `local.properties` (never commit this file):

```
keystore.file=/absolute/path/to/my-release-key.jks
keystore.password=YOUR_STORE_PASSWORD
keystore.keyAlias=YOUR_KEY_ALIAS
keystore.keyPassword=YOUR_KEY_PASSWORD
```

Generate a keystore (run once, keep the file safe):

```bash
keytool -genkeypair -v \
  -keystore my-release-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias n5study
```

Then build:

```bash
./gradlew assembleRelease
```

The signed APK will be at `app/build/outputs/apk/release/app-release.apk`.

---

## Running unit tests

```bash
./gradlew testDebugUnitTest
```

51 tests covering: stroke matching, review scheduling, flashcard queue, progress store persistence, grammar drill generation, reading/listening/quiz repository parsing, mock test scoring.

---

## Content pipeline

Scripts live in `tools/`. Run from the project root:

```bash
python3 tools/convert_kana.py        # → assets/kana.json + strokes.json
python3 tools/convert_vocab.py       # → assets/vocab.json
python3 tools/convert_kanji.py       # → assets/kanji.json
python3 tools/convert_grammar.py     # → assets/grammar.json
python3 tools/enrich_vocab_examples.py  # fills vocab example sentences
python3 tools/write_grammar_mistakes.py # fills grammar commonMistake fields
python3 tools/validate_assets.py     # validates all five assets
```

Source files go in `sources/` (git-ignored).

---

## Architecture

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3, single-activity
- **Navigation:** Navigation Compose
- **State:** ViewModel + StateFlow (MVVM)
- **Storage:** Progress in `progress.json` (atomic write via tmp+rename); Settings in SharedPreferences; content as read-only JSON in `assets/`
- **Audio:** Android TextToSpeech (ja-JP), degrades gracefully when no voice is installed
- **No network permission** — fully offline

---

## Licence and attribution

This application code is provided for personal study use.

Content licences:

| Source | Licence |
|---|---|
| KanjiVG (Ulrich Apel) | CC BY-SA 3.0 |
| JMdict (EDRDG) | CC BY-SA 4.0 |
| KANJIDIC2 (EDRDG) | CC BY-SA 4.0 |
| OpenJLPT (evanclan/OpenJLPT) | CC BY-SA 4.0 |
| Tatoeba example sentences | CC BY 2.0 FR |
| Jonathan Waller N5 lists | CC BY |

> JLPT has no official N5 word list. All lists here are study guides only.

---

## Target device

Vivo T5 Lite 5G — 720×1600 HD+ ~260 ppi, Android 14/15 FunTouch, 120 Hz LCD.  
Layouts are single-column and 360dp-wide friendly.
