# Build Instructions: JLPT N5 Study App (Android)

Build an offline Android app containing what a learner needs to pass JLPT N5, and nothing beyond it. Follow this file exactly. If something is unclear or impossible, ask. Do not guess.

## 1. Scope
**Build:** hiragana and katakana (with dakuten, handakuten and combinations), N5 vocabulary, N5 kanji (recognition), N5 grammar, reading, listening, review system and mock test.

**Do not build:** N4 or higher content, kanji writing, speaking or pronunciation scoring, chat, accounts, server, cloud sync, ads, analytics, social features.

Kana tracing is a learning aid. The exam is multiple choice and does not test writing.

## 2. Agent rules
- One phase at a time (section 11). Build, test, report, then wait for approval.
- Never invent stroke data, word lists or readings. Use the sources in section 4.
- Write original questions and passages. Do not copy official samples or textbooks.
- Mark all Japanese you write as `"reviewed": false` until a person who knows Japanese checks it.
- No new libraries without asking. Never claim untested work is done.
- If a source cannot be downloaded or its licence is unclear, stop and say so.

## 3. Tech stack
Kotlin, Jetpack Compose, Material 3, single activity, MVVM, Navigation Compose. minSdk 26. Package `com.example.n5study`. Android TextToSpeech (ja-JP). Progress in a JSON file (`org.json`), settings in SharedPreferences. Content as read-only JSON in assets. No `INTERNET` permission.

```
app/src/main/
  assets/   kana, strokes, vocab, kanji, grammar, reading, listening, questions (.json)
  java/.../ data/  drawing/  audio/  quiz/  ui/
tools/      content conversion and validation scripts
```

## 4. Content sources
| Content | Source |
|---|---|
| Kana strokes | KanjiVG: https://github.com/KanjiVG/kanjivg |
| N5 word, kanji and grammar lists | Jonathan Waller's JLPT resources (tanos.co.uk) |
| Word meanings and readings | JMdict (EDRDG) |
| Kanji meanings and readings | KANJIDIC2 (EDRDG) |
| Example sentences (optional) | Tatoeba |

Check each licence before using it and list attributions in Settings → Credits. The JLPT publishes no official N5 lists, so label them "study guide" in the app.

Targets: about 800 words and 100 kanji.

### Grammar checklist
- です, ます and their past and negative forms
- Particles: は が を に で へ と も の か や から まで より ね よ
- これ/それ/あれ/どれ, この/その, ここ/そこ
- Question words
- い and な adjectives, including past, negative and joining
- Verb groups; dictionary, ます, て, た and ない forms
- ている, てください, てもいいです, てはいけません, なくてもいいです
- たい, ほしい, ましょう, ませんか
- から (reason), が (but), とき, まえに, あとで, ながら, たり
- ある/いる, つもり, でしょう, comparisons, 〜くする/にする, 〜くなる/になる
- Counters, numbers, time, dates, frequency words

Cross-check this list against the grammar source and report differences.

## 5. Data format
Every item has a stable `id` and a `reviewed` flag.
- **vocab:** kana, kanji (if N5), romaji, meaning, partOfSpeech, topic, example
- **kanji:** character, meanings, onyomi, kunyomi, example words
- **grammar:** pattern, meaning, formation, 3 examples, common mistake
- **question:** type, level `N5`, prompt, choices, answer, explanation, itemIds, audioScript

A validation script must fail on missing fields, duplicate ids, answers not among the choices, or kanji outside the N5 list in prompts without furigana.

## 6. Screens
Bottom navigation: **Home, Learn, Practice, Test, Progress**. Settings from Home.

- **Home:** reviews due, today's goal, streak, days to exam, next lesson.
- **Learn:** syllabus with exam format, then Kana, Vocabulary, Kanji and Grammar by topic, with search and completion ticks.
- **Practice:** kana tracing, flashcards, grammar drills, reading, listening.
- **Test:** section tests and full mock test.
- **Progress:** mastery per category and weak items.

Furigana can be toggled in lessons. It is off for N5 kanji in tests. Romaji can be switched off and is off by default after the kana lessons.

## 7. Kana tracing
- Character, romaji and play button at the top; square canvas below.
- Stencil on/off, stroke animation, undo, clear, check.
- One touch-and-lift is one stroke. Keep points in KanjiVG's 109 × 109 space.
- Resample each stroke to 32 points. Compare mean, start and end distance in stroke order. Starting limits: 12, 18, 18. Make them adjustable.
- With stencil off, scale and centre the drawing before comparing.
- Combinations such as きゃ are practised as their separate characters.

## 8. Question types
The mock test follows these approximate counts.

| Section (time) | Type | Items | Choices |
|---|---|---|---|
| Vocabulary (20 min) | Kanji reading | 7 | 4 |
| | Orthography | 5 | 4 |
| | Word in context | 6 | 4 |
| | Paraphrase | 3 | 4 |
| Grammar and Reading (40 min) | Grammar form | 9 | 4 |
| | Sentence order (★) | 4 | 4 |
| | Text grammar | 4 | 4 |
| | Short passages | 2 | 4 |
| | Mid-size passage | 2 | 4 |
| | Information retrieval | 1 | 4 |
| Listening (30 min) | Task comprehension | 7 | 4 |
| | Key points | 6 | 4 |
| | What to say (with a picture or scene) | 5 | 3 |
| | Quick response | 6 | 3 |

Provide at least 3 full mock sets with no repeated questions.

- Listening uses TTS with a different pitch per speaker. Play once in tests; allow replay and transcript in practice.
- Pass marks: 80/180 overall, 38/120 for language and reading, 19/60 for listening. Real scores are scaled, so show percentages and call any score a **rough estimate**.

## 9. Reviews and saved data
- Vocabulary, kanji, grammar and kana items have levels 0–5.
- Correct raises the level, wrong lowers it. Review after 0, 1, 3, 7, 14, 30 days.
- Default 10 new words a day, adjustable.
- Save atomically off the main thread. Support export and import.

## 10. Performance
Release APK under 15 MB, cold start under 1.5 s, 60 fps while drawing, memory under 120 MB. Enable R8 and resource shrinking. Load content only when needed, off the main thread. No custom fonts or large images. Add a Baseline Profile.

## 11. Phases
| Phase | Work | Accept when |
|---|---|---|
| 1 | Project, navigation, theme | Tabs work |
| 2 | Content scripts and validation | Data passes, counts reported |
| 3 | Kana tracing and audio | All kana work |
| 4 | Learn screens and search | All lists browsable |
| 5 | Flashcards and reviews | Progress survives restart |
| 6 | Grammar lessons and drills | Every checklist item covered |
| 7 | Reading and listening | All types playable |
| 8 | Mock tests and Progress | 3 timed sets complete |
| 9 | Optimise, test, signed APK | Section 10 measured |

## 12. Tests and delivery
- Unit test stroke matching, review dates, scoring and data validation.
- Test offline, after restart, with no Japanese voice installed, and on a small screen.
- Deliver source, README, unreviewed-content report and signed APK.
- The user creates and backs up the keystore. Never commit it.
