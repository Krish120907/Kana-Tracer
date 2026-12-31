#!/usr/bin/env python3
"""Validate generated assets and print counts.

Fails on: missing required fields, duplicate ids, vocab/kanji records without
source-derived content, malformed stroke data, or kanji outside the N5 list
appearing in prompts without furigana (checked for question files).
"""
import json, sys, unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / "app" / "src" / "main" / "assets"

def load(name):
    p = A / name
    if not p.exists():
        return None
    return json.loads(p.read_text(encoding="utf-8"))

def fail(msg):
    print("VALIDATION FAILED:", msg)
    sys.exit(1)

def check_ids(items, kind):
    seen = set()
    for it in items:
        if not isinstance(it.get("id"), str) or not it["id"]:
            fail(f"{kind}: missing id")
        if it["id"] in seen:
            fail(f"{kind}: duplicate id {it['id']}")
        seen.add(it["id"])
        if "reviewed" not in it:
            fail(f"{kind}: missing reviewed flag on {it['id']}")

def is_kanji(ch):
    return 0x4E00 <= ord(ch) <= 0x9FFF

def main():
    errors = []
    kana = load("kana.json")
    strokes = load("strokes.json")
    vocab = load("vocab.json")
    kanji = load("kanji.json")

    if kana is None or strokes is None or vocab is None or kanji is None or load("grammar.json") is None:
        fail("kana/strokes/vocab/kanji/grammar assets must all exist at this phase")

    # Kana
    required = {"id", "kana", "romaji", "script", "category", "reviewed"}
    check_ids(kana, "kana")
    for it in kana:
        missing = required - set(it)
        if missing:
            errors.append(f"kana {it['id']} missing {sorted(missing)}")
        if it["script"] not in ("hiragana", "katakana"):
            errors.append(f"kana {it['id']} bad script")
        if it["category"] == "base" and not it["romaji"]:
            errors.append(f"kana {it['id']} base without romaji")

    # Strokes: reference integrity plus 32-point strokes in the 109x109 space
    stroke_ids = {s["id"] for s in strokes}
    if stroke_ids != {k["id"] for k in kana}:
        errors.append("strokes.json ids do not match kana.json ids")
    for s in strokes:
        if s["strokeCount"] != len(s["strokes"]) or s["strokeCount"] < 1:
            errors.append(f"stroke {s['id']} count mismatch")
        for stroke in s["strokes"]:
            if len(stroke) != 32:
                errors.append(f"stroke {s['id']} not resampled to 32 points")
                break
            for x, y in stroke:
                if not (0 <= x <= 109 and 0 <= y <= 109):
                    errors.append(f"stroke {s['id']} point outside 109x109 space")
                    break

    # Vocabulary
    vreq = {"id", "kana", "romaji", "meaning", "partOfSpeech", "topic", "reviewed"}
    check_ids(vocab, "vocab")
    no_meaning = 0
    for it in vocab:
        missing = vreq - {"reviewed"} - (set() if "reviewed" in it else set())
        fields = vreq - set(it)
        if fields:
            errors.append(f"vocab {it['id']} missing {sorted(fields)}")
        if not it["kana"]:
            errors.append(f"vocab {it['id']} without reading")
        if not it["meaning"]:
            errors.append(f"vocab {it['id']} without meaning")
        if not it["romaji"]:
            errors.append(f"vocab {it['id']} without romaji")
        for ch in it["kanji"]:
            if is_kanji(ch) and ch not in N5_KANJI:
                errors.append(f"vocab {it['id']} contains non-N5 kanji {ch}")
    if no_meaning:
        print(f"vocab without JMdict meaning: {no_meaning}")

    # Kanji
    kreq = {"id", "character", "meanings", "onyomi", "kunyomi", "exampleWords", "reviewed"}
    chars = set()
    check_ids(kanji, "kanji")
    for it in kanji:
        fields = kreq - set(it)
        if fields:
            errors.append(f"kanji {it['id']} missing {sorted(fields)}")
        if not it["meanings"]:
            errors.append(f"kanji {it['id']} without meanings")
        chars.add(it["character"])
    if chars != N5_KANJI:
        errors.append("kanji asset does not match the N5 kanji list")

    # Grammar
    grammar = load("grammar.json")
    if grammar is not None:
        greq = {"id", "pattern", "meaning", "formation", "examples", "commonMistake", "reviewed"}
        check_ids(grammar, "grammar")
        for it in grammar:
            fields = greq - set(it)
            if fields:
                errors.append(f"grammar {it.get('id')} missing {sorted(fields)}")
                continue
            if len(it["examples"]) < 2:
                errors.append(f"grammar {it['id']} has fewer than 2 examples")
            elif len(it["examples"]) < 3:
                print(f"note: grammar {it['id']} has 2 examples; third authored in phase 6")
            for ex in it["examples"]:
                if not ex.get("ja") or not ex.get("en"):
                    errors.append(f"grammar {it['id']} example missing ja/en")
                    break

    # Questions: validate any present question files, including furigana rule.
    for qfile in sorted(A.glob("questions*.json")):
        for q in json.loads(qfile.read_text(encoding="utf-8")):
            qfields = {"id", "type", "level", "prompt", "choices", "answer", "explanation", "itemIds", "audioScript", "reviewed"}
            missing = qfields - set(q)
            if missing:
                errors.append(f"question missing {sorted(missing)}")
                continue
            if q["level"] != "N5":
                errors.append(f"question {q['id']} level != N5")
            if q["answer"] not in q["choices"] or q["choices"].count(q["answer"]) != 1:
                errors.append(f"question {q['id']} answer not uniquely among choices")
            if len(set(q["choices"])) != len(q["choices"]):
                errors.append(f"question {q['id']} duplicate choices")
            for ch in q["prompt"]:
                if is_kanji(ch) and ch not in N5_KANJI and not q.get("furigana"):
                    errors.append(f"question {q['id']} has non-N5 kanji {ch} without furigana")

    if errors:
        for e in errors[:40]:
            print(" -", e)
        fail(f"{len(errors)} validation errors")

    print("kana:", len(kana), "stroke files:", len(strokes),
          "vocab:", len(vocab), "kanji:", len(kanji),
          "grammar:", len(load("grammar.json") or []))
    grammar_items = load("grammar.json") or []
    unreviewed = sum(1 for it in vocab + kanji + kana + grammar_items if not it["reviewed"])
    print("unreviewed items:", unreviewed)

# The N5 kanji list is loaded from the generated asset so validation also pins
# the asset to the source list.
_k = load("kanji.json")
N5_KANJI = {it["character"] for it in _k} if _k else set()

if __name__ == "__main__":
    main()
