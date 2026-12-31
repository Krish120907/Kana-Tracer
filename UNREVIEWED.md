# UNREVIEWED CONTENT REPORT
# Generated: 2026-12-31
# All Japanese content is marked `reviewed: false` until a human
# who knows Japanese checks it. This file documents what requires review.
# ======================================================================

## Summary

| Asset        | Unreviewed | Total | Note |
|---|---|---|---|
| kana         | 151 | 151 | Kana characters + romaji from KanjiVG/Waller |
| vocab        | 700 | 700 | Meanings from JMdict; examples from Tatoeba |
| kanji        |  79 |  79 | Meanings/readings from KANJIDIC2 |
| grammar      |  81 |  81 | Patterns from OpenJLPT; mistakes/notes authored |
| reading      |  23 |  23 | 6 passages + 17 questions, all original |
| listening    |  20 |  20 | 20 scripts, all original |
| questions    |  87 |  87 | 87 mock test questions across 3 sets, all original |
| **TOTAL**    | **1141** | **1141** | — |

## What "reviewed" means here

An item's `reviewed` flag is flipped to `true` only after a human
Japanese speaker has verified:
- Kana/kanji readings are correct
- Particle and conjugation usage is grammatical
- Example sentences are natural, unambiguous, and within N5 scope
- Multiple-choice questions have exactly one unambiguously correct answer
- Explanations are accurate and use plain language

## What needs the most attention first

1. **Mock test questions (questions.json)** — these determine the
   test experience most directly. Checking answer correctness and
   explanation clarity is the highest priority.

2. **Grammar commonMistake fields (grammar.json)** — 81 original
   author notes. These should be verified by a Japanese teacher.

3. **Reading passages (reading.json)** — 6 short passages and 17
   questions. Verify that Japanese is natural and unambiguous.

4. **Listening audio scripts (listening.json)** — 20 items. Verify
   scripts are grammatical and that the correct answer is unambiguous
   after hearing the TTS output.

5. **Vocab examples** — 661/700 items have Tatoeba example sentences.
   The remaining 39 have no example. Verify example sentences match the
   target word's meaning and are within N5 scope.

## Sources and licences

| Source | Licence | Used for |
|---|---|---|
| KanjiVG (Ulrich Apel) | CC BY-SA 3.0 | Kana stroke data |
| JMdict (EDRDG) | CC BY-SA 4.0 | Vocabulary meanings and readings |
| KANJIDIC2 (EDRDG) | CC BY-SA 4.0 | Kanji meanings and readings |
| OpenJLPT (evanclan) | CC BY-SA 4.0 | Grammar patterns, examples |
| Tatoeba Project | CC BY 2.0 FR | Vocabulary example sentences |
| Jonathan Waller N5 lists | CC BY | Base word/kanji selection |

> JLPT publishes no official N5 word or grammar lists.
> All lists in this app are labelled "study guide" accordingly.
