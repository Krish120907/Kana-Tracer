#!/usr/bin/env python3
"""Fill vocab.json example fields from OpenJLPT's Tatoeba-linked examples.

Only matching word+reading pairs are enriched; unmatched items keep their
empty example. Attribution (Tatoeba sentence ids) is preserved for Credits.
"""
import json, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "sources" / "openjlpt" / "vocab_n5.json"
VOCAB = ROOT / "app" / "src" / "main" / "assets" / "vocab.json"

def main():
    if not SRC.exists() or not VOCAB.exists():
        sys.exit("missing openjlpt vocab source or vocab.json asset; run converters first")
    source = json.loads(SRC.read_text(encoding="utf-8"))
    by_word = {}
    for entry in source:
        by_word.setdefault((entry.get("word") or entry.get("reading"), entry.get("reading")), entry)
        by_word.setdefault((entry.get("reading"), entry.get("reading")), entry)

    vocab = json.loads(VOCAB.read_text(encoding="utf-8"))
    filled = 0
    for item in vocab:
        entry = by_word.get((item["kanji"] or item["kana"], item["kana"]))
        if entry is None:
            entry = by_word.get((item["kana"], item["kana"]))
        examples = (entry or {}).get("examples") or []
        if examples:
            ex = examples[0]
            item["example"] = {
                "ja": ex.get("ja", ""),
                "furigana": ex.get("furigana", ""),
                "en": ex.get("en", ""),
                "tatoebaId": ex.get("tatoeba_id") or ex.get("id"),
            }
            filled += 1
    VOCAB.write_text(json.dumps(vocab, ensure_ascii=False), encoding="utf-8")
    print(f"vocab items: {len(vocab)}; with example: {filled}")

if __name__ == "__main__":
    main()
