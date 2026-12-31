# Plan: JLPT N5 Study App (Android APK)

## 1. Goal
One light, offline app that takes you from zero to ready for N5. Nothing above N5. `instructions.md` holds the build details for your AI agent.

## 2. The exam
| Test section | Time | About |
|---|---|---|
| Vocabulary | 20 min | 21 questions |
| Grammar and Reading | 40 min | 22 questions |
| Listening | 30 min | 24 questions |

Pass: **80/180**, with at least **38/120** in language and reading and **19/60** in listening. No writing or speaking is tested. The word, kanji and grammar lists are unofficial.

## 3. What is in the app
| Area | Content |
|---|---|
| Kana | Hiragana and katakana, tracing with stencil and audio |
| Vocabulary | About 800 words, flashcards |
| Kanji | About 100, meaning and reading only |
| Grammar | N5 patterns with examples and drills |
| Reading | Short, mid-size and information-finding passages |
| Listening | All four question types |
| Testing | Section tests and 3 timed mock tests |
| Progress | Review schedule, weak items, streak |

**Tabs:** Home, Learn (includes syllabus), Practice, Test, Progress.

## 4. Requirements
- Android 8.0 and above, no internet, no account, no ads
- Release APK under 15 MB, cold start under 1.5 s, smooth 60 fps drawing
- Progress saved on the phone, with export and import
- A Japanese TTS voice installed on the phone

## 5. Stack
Kotlin, Jetpack Compose, TextToSpeech, JSON files, KanjiVG, JMdict, KANJIDIC2.

## 6. Build roadmap
Rough estimate at 6–8 hours a week with an AI agent, including your testing. Content checking could take longer.

| Weeks | Work |
|---|---|
| 1–2 | Setup, navigation, content scripts |
| 3–4 | Kana tracing and audio |
| 5–6 | Lessons, flashcards, reviews |
| 7–8 | Grammar |
| 9–11 | Reading and listening |
| 12–13 | Mock tests and progress |
| 14 | Optimise and release |

## 7. Study alongside building
Don't wait for the finished app. Start using it from week 4.

| Stage | Focus |
|---|---|
| First | Hiragana, then katakana |
| Next | Vocabulary and kanji daily, basic grammar |
| Then | Remaining grammar, reading, listening |
| Last month | Timed mock tests and weak items |

Also try the official sample questions at https://www.jlpt.jp/e/ since they show the real style.

## 8. Risks
| Risk | What to do |
|---|---|
| Agent writes wrong Japanese | Keep the unreviewed flag; have a teacher or fluent speaker check |
| TTS differs from exam audio | Practise with official audio too |
| Stroke checking feels unfair | Tune limits on your phone |
| Too much to build | Release kana and vocabulary first |
| Licences | Keep the Credits screen accurate |
