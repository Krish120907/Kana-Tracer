---
name: content-pipeline
description: Use when building or running the tools/ scripts that convert and validate KanjiVG, JMdict, KANJIDIC2 and N5 list data into app assets.
---

# Content pipeline rules

- Scripts live in `tools/`; output is read-only JSON in `app/src/main/assets/` (kana, strokes, vocab, kanji, grammar, reading, listening, questions).
- Field formats per item type:
  - vocab: kana, kanji (only if N5), romaji, meaning, partOfSpeech, topic, example
  - kanji: character, meanings, onyomi, kunyomi, example words
  - grammar: pattern, meaning, formation, 3 examples, common mistake
  - question: type, level `N5`, prompt, choices, answer, explanation, itemIds, audioScript
- Every item carries a stable `id` and a `reviewed` flag.
- Validation must fail on: missing fields, duplicate ids, an answer not among the choices, or kanji outside the N5 list appearing in a prompt without furigana.
- Never fabricate data during conversion; if a source entry is missing, report it instead of filling it in.
- Report final content counts (words, kanji, grammar items, questions) after each conversion run.
