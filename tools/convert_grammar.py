#!/usr/bin/env python3
"""Build grammar.json from the OpenJLPT N5 grammar dataset (CC BY-SA 4.0).

Patterns, meanings, formations, furigana-annotated examples and notes come
from the source. Common-mistake texts are authored in a later phase and stay
empty here; every item is emitted with reviewed=false pending human review.
"""
import json, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "sources" / "openjlpt" / "grammar_n5.json"
OUT = ROOT / "app" / "src" / "main" / "assets" / "grammar.json"

def main():
    if not SRC.exists():
        sys.exit(f"missing source: {SRC}")
    data = json.loads(SRC.read_text(encoding="utf-8"))
    items, problems, under = [], [], []
    for entry in data:
        examples = entry.get("examples") or []
        if len(examples) < 2:
            problems.append(f"{entry.get('id')}: only {len(examples)} examples")
        if len(examples) < 3:
            under.append(entry.get("id"))
        items.append({
            "id": "grammar-" + entry["id"],
            "pattern": entry.get("pattern", ""),
            "meaning": entry.get("meaning", ""),
            "formation": entry.get("formation", ""),
            "examples": [
                {
                    "ja": ex.get("ja", ""),
                    "furigana": ex.get("furigana", ""),
                    "en": ex.get("en", ""),
                }
                for ex in examples[:3]
            ],
            "commonMistake": "",
            "notes": entry.get("notes", ""),
            "tags": entry.get("tags", []),
            "level": "N5",
            "reviewed": False,
        })
    if problems:
        sys.exit("; ".join(problems))
    required = ("id", "pattern", "meaning", "formation")
    for it in items:
        for field in required:
            if not it[field]:
                sys.exit(f"grammar {it['id']} missing {field}")
    OUT.write_text(json.dumps(items, ensure_ascii=False), encoding="utf-8")
    print(f"grammar items: {len(items)}")
    if under:
        print("items with fewer than 3 examples (third example authored later):",
              " ".join(under))

if __name__ == "__main__":
    main()
