# Kana Tracer

An offline Android app for practising hiragana and katakana stroke order. Draw each stroke with your finger — the app scores your shape in real time and moves to the next character automatically when you get it right.

**Min SDK:** 26 (Android 8.0) · **Target SDK:** 34 · **Language:** Kotlin + Jetpack Compose

---

## Features

- **151 kana characters** — full hiragana and katakana sets including dakuten, handakuten, and combo forms
- **Per-stroke accuracy scoring** — each stroke is evaluated the moment you lift your finger; no Check button required
- **Shape-based matching** — accuracy measures the direction and curvature of your stroke, not where on the canvas you drew it
- **Auto-advance** — correct character → moves to the next one after 1.2 s; wrong character → resets the canvas to retry
- **Stencil guide** — toggleable grey-blue outline to trace over while learning
- **Demo animation** — plays the correct stroke sequence so you can see the right motion before drawing
- **TTS pronunciation** — taps the system Japanese voice to say the character (requires a Japanese voice pack)
- **Light theme** — white canvas, clean indigo strokes, colour-coded feedback (green / amber / red)

---

## Screenshots

> Add device screenshots here.

---

## How the matching works

Each stroke is normalised independently before comparison:

1. **Translate** — the stroke's start point is moved to the origin.
2. **Scale** — the stroke is scaled so its bounding diagonal = 109 units (the KanjiVG coordinate space).
3. **Resample** — both user and target strokes are resampled to 32 evenly-spaced points.
4. **Score** — mean point distance, start distance, and end distance are each compared against adjustable tolerances.

Because each stroke is normalised on its own, the score reflects shape and direction only. Drawing a stroke anywhere on the canvas gives the same result.

---

## Building

### Prerequisites

| Tool | Version |
|---|---|
| JDK | 17+ |
| Android SDK | platform-34, build-tools 34.0.0 |
| Gradle | 8.9 (wrapper included) |

Create `local.properties` in the project root (never commit this file):

```properties
sdk.dir=/path/to/your/android-sdk
```

### Debug build

```bash
./gradlew assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
```

### Release build (signed)

**Step 1 — Generate a keystore (run once):**

```bash
keytool -genkeypair -v \
  -keystore my-release-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias kana-tracer
```

**Step 2 — Add signing config to `local.properties`:**

```properties
keystore.file=/absolute/path/to/my-release-key.jks
keystore.password=YOUR_STORE_PASSWORD
keystore.keyAlias=kana-tracer
keystore.keyPassword=YOUR_KEY_PASSWORD
```

**Step 3:**

```bash
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk
```

### Install on a device

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Project structure

```
app/src/main/java/com/example/n5study/
│
├── MainActivity.kt                   Entry point — opens KanaTraceScreen directly
│
├── audio/
│   └── TtsSpeaker.kt                 Japanese TTS wrapper (degrades gracefully without a voice pack)
│
├── data/
│   ├── KanaModels.kt                 KanaItem, StrokeData, KanaData
│   ├── KanaRepository.kt             Loads kana.json + strokes.json from assets (cached, off-thread)
│   └── SettingsStore.kt              SharedPreferences wrapper for stroke tolerances
│
├── drawing/
│   └── StrokeMatcher.kt              Resample → normalise → compare (mean / start / end distance)
│
└── ui/
    ├── theme/
    │   ├── Color.kt                  Light palette
    │   └── Theme.kt                  Material 3 light colour scheme (forced light, no dark mode)
    └── screens/practice/
        ├── KanaTraceScreen.kt        Full tracing UI
        └── KanaTraceViewModel.kt     State, stroke results, auto-advance logic
```

---

## Content pipeline

Stroke data is derived from [KanjiVG](https://github.com/KanjiVG/kanjivg) SVGs. The conversion script lives in `tools/convert_kana.py` and produces:

- `app/src/main/assets/kana.json` — 151 kana items (hiragana + katakana)
- `app/src/main/assets/strokes.json` — 151 stroke sequences, 32 points each in 109×109 space

---

## Licence and attribution

Application code — personal study use.

| Source | Licence | Used for |
|---|---|---|
| [KanjiVG](https://github.com/KanjiVG/kanjivg) (Ulrich Apel) | CC BY-SA 3.0 | Kana stroke paths |
