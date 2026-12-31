---
name: n5-content-rules
description: Use when creating, converting or editing any Japanese content (kana, vocab, kanji, grammar, questions) to stay within N5 scope and avoid invented data.
---

# N5 content rules

- N5 only: no N4+ vocabulary, kanji, or grammar. Do not build kanji writing, speaking scoring, chat, accounts, server sync, ads, analytics or social features.
- Never invent stroke data, word lists or readings. Use only these sources:
  - Kana strokes: KanjiVG (https://github.com/KanjiVG/kanjivg)
  - N5 word, kanji and grammar lists: Jonathan Waller's JLPT resources (tanos.co.uk)
  - Word meanings/readings: JMdict (EDRDG)
  - Kanji meanings/readings: KANJIDIC2 (EDRDG)
  - Example sentences (optional): Tatoeba
- Targets: about 800 words and 100 kanji.
- Check each source licence before use; list attributions in Settings → Credits. If a source cannot be downloaded or its licence is unclear, stop and say so.
- JLPT publishes no official N5 lists; label all lists "study guide" in the app.
- Write original questions and passages; never copy official samples or textbooks.
- Mark all Japanese content `"reviewed": false` until a person who knows Japanese checks it.
- Every item needs a stable unique `id` and a `reviewed` flag.
