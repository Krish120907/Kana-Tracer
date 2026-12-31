# N5 Japanese Study App

An offline Android application for JLPT N5 exam preparation. No internet connection required after installation — all content is bundled as local assets.

**Package:** `com.example.n5study`  
**Min SDK:** 26 (Android 8.0)  
**Target SDK:** 34 (Android 14)  
**Version:** 1.0.0  
**Target device:** Vivo T5 Lite 5G (720×1600, Android 14/15, 120 Hz)

---

## Table of contents

1. [Features](#features)
2. [Content](#content)
3. [Screenshots](#screenshots)
4. [Building](#building)
5. [Running tests](#running-tests)
6. [Content pipeline](#content-pipeline)
7. [Architecture](#architecture)
8. [SRS review system](#srs-review-system)
9. [Kana tracing](#kana-tracing)
10. [Adding or reviewing content](#adding-or-reviewing-content)
11. [Licence and attribution](#licence-and-attribution)
12. [Known limitations](#known-limitations)

---

## Features

| Phase | Feature | Status |
|---|---|---|
| 1 | Project skeleton, bottom navigation, Material 3 light/dark theme | ✅ |
| 2 | Content pipeline — kana, vocab, kanji, grammar from open sources | ✅ |
| 3 | Kana tracing with real-time stroke matching and animation | ✅ |
| 4 | Learn screens — browsable, searchable lists for all content types | ✅ |
| 5 | Flashcards with spaced-repetition scheduling (levels 0–5) | ✅ |
| 6 | Grammar fill-in-the-blank drills with explanations | ✅ |
| 7 | Reading comprehension — 6 original passages, 17 questions | ✅ |
| 8 | Listening practice — 20 items played by Android TTS | ✅ |
| 9 | Mock tests — 3 full sets, 90-min timer, section scores, Progress screen | ✅ |
| 10 | Release build — R8 minification, signing config, 1.8 MB APK | ✅ |

### Practice hub (Practice tab)

| Activity | What you do |
|---|---|
| **Flashcards** | Flip a card, mark correct/wrong. Due items appear first, then new items up to your daily limit. |
| **Grammar drills** | Choose the right particle or verb form for a blanked sentence. 20 questions per session. |
| **Reading comprehension** | Read a short Japanese passage, then answer multiple-choice questions. |
| **Listening practice** | Tap Play to hear the script via TTS, then pick the correct answer. Transcript always available. |
| **Kana tracing** | Draw hiragana and katakana strokes on a touch canvas. Stencil and stroke animation available. |

### Test tab

Three full mock tests (29 questions each, 90-minute timer):
- **Vocabulary** — kanji reading, orthography, word in context, paraphrase
- **Grammar** — grammar form, sentence order, text grammar
- **Reading** — short passages, mid-length passages, information retrieval
- **Listening** — task comprehension, key-point, quick-response

### Progress tab

- Level bar chart (levels 0–5, colour coded)
- Streak counter
- Reviews due today
- Accuracy percentage
- Items seen / correct answers

### Home tab

- Reviews due count
- Today's new-words progress vs daily goal
- Streak in days
- Days to exam (set in Settings)

### Settings

- Stroke tracing tolerance sliders (mean / start / end)
- Daily new-words limit (1–50)
- Progress export to JSON (copy or share)
- Progress import from pasted JSON
- Full content credits and licence notices

---

## Content

| Asset | File | Items | Notes |
|---|---|---|---|
| Hiragana | `assets/kana.json` | 75 | Includes dakuten/combo forms |
| Katakana | `assets/kana.json` | 76 | Includes dakuten/combo forms |
| Stroke data | `assets/strokes.json` | 151 | 32-point paths in 109×109 space from KanjiVG |
| Vocabulary | `assets/vocab.json` | 700 | 661 have Tatoeba example sentences |
| Kanji | `assets/kanji.json` | 79 | Readings and example words from KANJIDIC2/JMdict |
| Grammar | `assets/grammar.json` | 81 | Patterns, formation, examples, common-mistake notes |
| Reading passages | `assets/reading.json` | 6 passages, 17 questions | Original text, topics: family, routine, shopping, letter, directions, restaurant |
| Listening items | `assets/listening.json` | 20 | task × 7, key-point × 6, quick-response × 7 |
| Mock test questions | `assets/questions.json` | 87 (3 sets × 29) | No question repeated across sets |

> All Japanese text is marked `"reviewed": false`. See [`UNREVIEWED.md`](UNREVIEWED.md) for the review priority list.

---

## Screenshots

*(Add device screenshots here once the app runs on the target device.)*

---

## Building

### Prerequisites

| Tool | Required version | Notes |
|---|---|---|
| JDK | 17 or later | `JAVA_HOME` must be set |
| Android SDK | platform-34, build-tools 34.0.0 | Set `sdk.dir` in `local.properties` |
| Gradle | 8.9 | Wrapper (`./gradlew`) is included |

**`local.properties`** (create in the project root, never commit):

```properties
sdk.dir=/path/to/your/android-sdk
```

### Debug build

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk` (~9.8 MB, unoptimised)

### Release build (unsigned)

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release-unsigned.apk` (~1.8 MB, R8-minified)

### Release build (signed)

**Step 1 — Generate a keystore (run once, keep it safe):**

```bash
keytool -genkeypair -v \
  -keystore my-release-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias n5study
```

**Step 2 — Add signing credentials to `local.properties`:**

```properties
keystore.file=/absolute/path/to/my-release-key.jks
keystore.password=YOUR_STORE_PASSWORD
keystore.keyAlias=n5study
keystore.keyPassword=YOUR_KEY_PASSWORD
```

**Step 3 — Build:**

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk` (signed, ~1.8 MB)

> `local.properties` is in `.gitignore`. Never commit keystore files or passwords.

### Installing on a device

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
# or for release:
adb install app/build/outputs/apk/release/app-release.apk
```

---

## Running tests

```bash
./gradlew testDebugUnitTest
```

**51 unit tests** across 11 test suites:

| Test class | Tests | Covers |
|---|---|---|
| `TabTest` | 3 | Navigation tab routes and labels |
| `StrokeMatcherTest` | 7 | Resampling, normalisation, matching, tolerances |
| `LearnFiltersTest` | 5 | Kana, vocab, kanji, grammar search filters |
| `ProgressTest` (ReviewSchedulerTest) | 4 | Interval table, level capping, isDue |
| `ProgressTest` (FlashcardQueueTest) | 3 | Queue ordering, daily limit, snapshot helpers |
| `ProgressStoreTest` | 3 | Level updates, file persistence, export/import JSON |
| `GrammarDrillGeneratorTest` | 5 | Blank insertion, answer index, extractForm, limit |
| `ReadingRepositoryTest` | 5 | Parse, answer bounds, reviewed flag, real-asset counts |
| `ListeningRepositoryTest` | 6 | Parse, speaker pitches, type distribution, choice counts |
| `MockTestEngineTest` | 7 | Correct/wrong scoring, finish, duplicate guard, percent, section score |
| `QuizRepositoryTest` | 3 | Set count, ID uniqueness, answer index bounds |

---

## Content pipeline

All pipeline scripts live in `tools/` and are run from the project root. Raw source files go in `sources/` (git-ignored; download instructions in `tools/README.md`).

```bash
# 1. Convert KanjiVG stroke SVGs into the app's 32-point format
python3 tools/convert_kana.py
#   → app/src/main/assets/kana.json   (151 kana items)
#   → app/src/main/assets/strokes.json (151 stroke sequences)

# 2. Build vocabulary list from Waller N5 mirror + JMdict meanings
python3 tools/convert_vocab.py
#   → app/src/main/assets/vocab.json  (700 items)

# 3. Build kanji list from Waller mirror + KANJIDIC2 readings
python3 tools/convert_kanji.py
#   → app/src/main/assets/kanji.json  (79 items)

# 4. Build grammar list from OpenJLPT N5 dataset
python3 tools/convert_grammar.py
#   → app/src/main/assets/grammar.json (81 patterns)

# 5. Enrich vocab with Tatoeba example sentences (network required once)
python3 tools/enrich_vocab_examples.py
#   → updates vocab.json in place (661/700 matched)

# 6. Fill grammar commonMistake fields (original author notes)
python3 tools/write_grammar_mistakes.py
#   → updates grammar.json in place

# 7. Validate all five assets
python3 tools/validate_assets.py
#   checks: required fields, duplicate IDs, answer-in-choices,
#           non-N5 kanji without furigana, example coverage
```

### Source data

| Source | Licence | Local path | Used for |
|---|---|---|---|
| KanjiVG | CC BY-SA 3.0 | `sources/kanjivg/` | Kana stroke SVGs |
| JMdict_e | CC BY-SA 4.0 (EDRDG) | `sources/JMdict_e.gz` | Vocab meanings/readings |
| KANJIDIC2 | CC BY-SA 4.0 (EDRDG) | `sources/kanjidic2.xml.gz` | Kanji meanings/readings |
| Waller N5 mirror | CC BY | `sources/waller-mirror/` | Base N5 word and kanji lists |
| OpenJLPT | CC BY-SA 4.0 | `sources/openjlpt/` | Grammar patterns and examples |

---

## Architecture

```
app/src/main/java/com/example/n5study/
│
├── MainActivity.kt                      Single activity; hosts NavHost
│
├── audio/
│   └── TtsSpeaker.kt                   Android TTS wrapper (ja-JP, pitch per speaker)
│
├── data/
│   ├── KanaModels.kt / KanaRepository.kt
│   ├── LearnModels.kt / LearnRepository.kt
│   ├── ListeningModels.kt / ListeningRepository.kt
│   ├── ReadingModels.kt / ReadingRepository.kt
│   ├── QuizModels.kt / QuizRepository.kt
│   ├── GrammarDrill.kt                 GrammarDrillQuestion + GrammarDrillGenerator
│   ├── SettingsStore.kt                SharedPreferences wrapper
│   └── progress/
│       ├── ProgressModels.kt           ItemProgress, ProgressSnapshot, Flashcard, FlashcardQueue
│       ├── ReviewScheduler.kt          Level 0-5 intervals: 0/1/3/7/14/30 days
│       └── ProgressStore.kt           Atomic JSON file (tmp+rename), load/record/export/import
│
├── drawing/
│   └── StrokeMatcher.kt                Resample → normalise → compare (mean/start/end distance)
│
├── quiz/
│   └── MockTestEngine.kt               Pure-state engine: answer(), finish(), percent(), sectionScore()
│
└── ui/
    ├── AppRoot.kt                       NavHost + BottomNavigationBar
    ├── nav/Tab.kt                       Tab enum + Routes constants
    ├── theme/Color.kt + Theme.kt        Material 3 light/dark
    └── screens/
        ├── HomeScreen.kt + HomeViewModel.kt
        ├── PracticeScreen.kt            Hub with buttons for each practice mode
        ├── TestScreen.kt + MockTestViewModel.kt
        ├── ProgressScreen.kt + ProgressViewModel.kt
        ├── SettingsScreen.kt
        ├── learn/
        │   ├── LearnScreen.kt + LearnViewModel.kt
        │   └── LearnFilters.kt
        └── practice/
            ├── KanaTraceScreen.kt + KanaTraceViewModel.kt
            ├── FlashcardsScreen.kt + FlashcardsViewModel.kt
            ├── GrammarDrillScreen.kt + GrammarDrillViewModel.kt
            ├── ReadingScreen.kt + ReadingViewModel.kt
            └── ListeningScreen.kt + ListeningViewModel.kt
```

### Key design decisions

**Single activity, Navigation Compose.** All destinations are composable routes; the back stack is managed by `NavController`. No fragments.

**MVVM with StateFlow.** Each screen has a paired `ViewModel` that exposes a single `UiState` data class. The screen observes via `collectAsState()` and calls named functions — no lambdas passed into ViewModels.

**Progress stored as JSON, not a database.** `ProgressStore` writes atomically: data goes to a `.tmp` file, then `renameTo` swaps it in. This avoids a corrupted file if the process dies mid-write. No Room dependency required.

**All content loaded off the main thread.** Repositories use `withContext(Dispatchers.IO)` for JSON parsing. The main thread never touches file I/O.

**No internet permission.** The manifest contains no `INTERNET` permission. All content is in `assets/`; Tatoeba example sentences were fetched once during the content pipeline and baked in.

**TTS degrades gracefully.** `TtsSpeaker.ready` is `false` when no Japanese voice is installed. Screens show a Play button regardless; it silently does nothing without a voice, rather than crashing.

---

## SRS review system

Items (kana, vocab, kanji, grammar) move through six levels. Each correct answer raises the level; each wrong answer lowers it (minimum 0).

| Level | Label | Review interval |
|---|---|---|
| 0 | New | Immediate (same session) |
| 1 | Seen | +1 day |
| 2 | Learning | +3 days |
| 3 | Familiar | +7 days |
| 4 | Strong | +14 days |
| 5 | Mastered | +30 days |

The daily queue puts **due items first**, then fills the remainder of the daily new-word allowance with unseen items. The default daily limit is 10 (adjustable in Settings, 1–50).

Progress is stored per item ID, so kana, vocab, kanji and grammar all share the same store file. The streak counter counts consecutive calendar days where at least one answer was recorded.

---

## Kana tracing

Each kana character's stroke path is stored as a sequence of 32 resampled points in a 109×109 coordinate space (derived from KanjiVG SVGs at compile time by `tools/convert_kana.py`).

When the user draws a stroke on the canvas, the matcher:
1. **Resamples** the raw touch points to exactly 32 evenly spaced points.
2. **Normalises** both the user stroke and the target stroke: scales and centres each into the 109×109 space.
3. **Compares** mean point-to-point distance, start-point distance, and end-point distance against three independently adjustable tolerances.

All three tolerances must pass for a stroke to be accepted. The tolerances default to mean 12, start 18, end 18 — tuned for a fingertip on a ~360dp canvas — and can be widened in Settings.

The stroke animation plays the target strokes in order at ~8 points per frame. Users can toggle a stencil (semi-transparent guide) independently of the animation.

---

## Adding or reviewing content

### Flipping `reviewed` to `true`

Open the relevant JSON asset in `app/src/main/assets/`, find the item by `id`, and change `"reviewed": false` to `"reviewed": true`. Run `python3 tools/validate_assets.py` afterwards to confirm no structural errors were introduced.

### Adding new vocab items

1. Add an entry to `sources/waller-mirror/data/` (or a local list) with `id`, `kana`, `kanji`, `romaji`, `meaning`, `partOfSpeech` and `topic`.
2. Re-run `python3 tools/convert_vocab.py` and then `python3 tools/enrich_vocab_examples.py`.
3. Validate: `python3 tools/validate_assets.py`.
4. Mark items `"reviewed": false` until a human check.

### Adding grammar patterns

1. Add an entry to `sources/openjlpt/grammar_n5.json` following the existing schema.
2. Re-run `python3 tools/convert_grammar.py` and `python3 tools/write_grammar_mistakes.py`.
3. Validate and mark `"reviewed": false`.

### Writing new reading passages or mock questions

Edit `app/src/main/assets/reading.json` or `questions.json` directly — they are handwritten JSON, not generated. Follow the existing schema (see `UNREVIEWED.md` for field descriptions). Every new item needs a stable unique `id` and `"reviewed": false`.

---

## Licence and attribution

This application code is provided for personal study use.

| Source | Licence | Used for |
|---|---|---|
| [KanjiVG](https://github.com/KanjiVG/kanjivg) (Ulrich Apel) | CC BY-SA 3.0 | Kana stroke data |
| [JMdict](https://www.edrdg.org/jmdict/j_jmdict.html) (EDRDG) | CC BY-SA 4.0 | Vocabulary meanings and readings |
| [KANJIDIC2](https://www.edrdg.org/kanjidic/kanjidic_doc.html) (EDRDG) | CC BY-SA 4.0 | Kanji meanings and readings |
| [OpenJLPT](https://github.com/evanclan/OpenJLPT) (evanclan) | CC BY-SA 4.0 | Grammar patterns, examples, tags |
| [Tatoeba Project](https://tatoeba.org) | CC BY 2.0 FR | Vocabulary example sentences |
| [Jonathan Waller N5 resources](http://www.tanos.co.uk/jlpt/jlpt5/) | CC BY | Base N5 word and kanji selection |

> JLPT publishes no official N5 word or grammar lists. All content in this app is a study guide, not an official syllabus.

---

## Known limitations

- **All Japanese content is unreviewed.** Every item carries `"reviewed": false`. Readings, particles, conjugations, and answer correctness have not been checked by a qualified Japanese speaker. See [`UNREVIEWED.md`](UNREVIEWED.md).
- **TTS quality varies by device.** The listening and flashcard audio uses Android's built-in TextToSpeech engine. Quality depends on what Japanese voice pack is installed. The app functions without any voice (Play button silently does nothing).
- **No furigana rendering.** Furigana annotations are stored in the JSON (`passageFurigana`, `furigana` fields) but rendered as plain text in the current build. Ruby annotation composable is deferred.
- **Stroke matching is tolerance-based, not model-based.** It compares resampled point clouds; it does not understand stroke direction or character intent. Very approximate or mirrored strokes may pass if they happen to align numerically.
- **No cloud sync or accounts.** Progress is local only. Use Settings → Export to back up and restore manually.
- **Vocab coverage.** 700 words against an estimated N5 vocabulary of ~800. The gap reflects the size of the Waller mirror snapshot used as the source list.
- **Kanji coverage.** 79 characters against an estimated N5 set of ~100 for the same reason.
