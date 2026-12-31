# Content pipeline

Downloads raw sources to `sources/` (git-ignored) and writes validated JSON assets to
`app/src/main/assets/`. Run from the repo root with Python 3 (stdlib only).

## Sources
- KanjiVG (kana/kanji stroke SVGs, CC BY-SA 3.0):
  `git clone --depth 1 https://github.com/KanjiVG/kanjivg.git sources/kanjivg`
- JMdict_e (word readings/meanings, EDRDG CC BY-SA):
  `curl -o sources/JMdict_e.gz http://www.edrdg.org/pub/Nihongo/JMdict_e.gz`
- KANJIDIC2 (kanji readings/meanings, EDRDG CC BY-SA):
  `curl -o sources/kanjidic2.xml.gz http://www.edrdg.org/pub/Nihongo/kanjidic2.xml.gz`
- Jonathan Waller JLPT N5 lists (CC BY): tanos.co.uk is offline, so we use the
  verbatim mirror https://github.com/Bluskyo/JLPT_Vocabulary (`sources/waller-mirror`).
- OpenJLPT (https://github.com/evanclan/OpenJLPT, CC BY-SA 4.0): grammar dataset
  and Tatoeba-linked vocabulary examples (Tatoeba CC BY 2.0 FR). Downloads:
  `curl -o sources/openjlpt/grammar_n5.json https://raw.githubusercontent.com/evanclan/OpenJLPT/main/data/json/grammar/n5.json`
  (same pattern for `vocab/n5.json`); keep upstream LICENSE and NOTICE.md there.

## Steps
1. `python3 tools/convert_kana.py`    -> assets/kana.json, assets/strokes.json
2. `python3 tools/convert_vocab.py`   -> assets/vocab.json
3. `python3 tools/convert_kanji.py`    -> assets/kanji.json
4. `python3 tools/convert_grammar.py`  -> assets/grammar.json
5. `python3 tools/enrich_vocab_examples.py` -> fills vocab example fields
6. `python3 tools/validate_assets.py`  -> validates every asset and prints counts

Common-mistake texts for grammar and further authored sentences are written in
later phases; every authored item is emitted with `"reviewed": false`.
