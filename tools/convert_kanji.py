#!/usr/bin/env python3
"""Build kanji.json from the Waller N5 kanji list enriched by KANJIDIC2.

Example words are N5 vocabulary entries (from vocab.json) containing the kanji.
"""
import csv, gzip, json, sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "sources"
KANJI_CSV = SRC / "waller-mirror" / "data" / "kanji" / "parsedData" / "n5_kanji.csv"
KANJIDIC2 = SRC / "kanjidic2.xml.gz"
VOCAB_JSON = ROOT / "app" / "src" / "main" / "assets" / "vocab.json"
ASSETS = ROOT / "app" / "src" / "main" / "assets"

def load_kanjidic():
    out = {}
    with gzip.open(KANJIDIC2, "rt", encoding="utf-8") as f:
        for _, ch in ET.iterparse(f, events=("end",)):
            if ch.tag != "character":
                continue
            lit = ch.findtext("./literal")
            if not lit:
                ch.clear(); continue
            meanings = [m.text for m in ch.findall("./reading_meaning/rmgroup/meaning")
                        if m.text and m.get("m_lang") in (None, "en")]
            on, kun = [], []
            for rm in ch.findall("./reading_meaning/rmgroup/reading"):
                if rm.get("r_type") == "ja_on" and rm.text:
                    on.append(rm.text)
                elif rm.get("r_type") == "ja_kun" and rm.text:
                    kun.append(rm.text)
            out[lit] = {"meanings": meanings[:4], "on": on[:4], "kun": kun[:4]}
            ch.clear()
    return out

def main():
    for p in (KANJI_CSV, KANJIDIC2, VOCAB_JSON):
        if not p.exists():
            sys.exit(f"missing source/asset: {p}")
    dic = load_kanjidic()
    vocab = json.loads(VOCAB_JSON.read_text(encoding="utf-8"))
    kanji_list, missing = [], []
    with open(KANJI_CSV, encoding="utf-8") as f:
        rows = [r for r in csv.reader(f)]
    chars = [c.strip() for r in rows for c in r if c.strip()]
    chars = [c for c in chars if c != "Kanji"]
    for ch in chars:
        info = dic.get(ch)
        if not info:
            missing.append(ch); continue
        examples = []
        for w in vocab:
            form = w["kanji"] or w["kana"]
            if ch in form and w["meaning"]:
                examples.append({"word": form, "kana": w["kana"], "meaning": w["meaning"]})
            if len(examples) == 3:
                break
        kanji_list.append({
            "id": f"kanji-{ord(ch):04x}",
            "character": ch,
            "meanings": info["meanings"],
            "onyomi": info["on"],
            "kunyomi": info["kun"],
            "exampleWords": examples,
            "reviewed": False,
        })
    if missing:
        sys.exit("KANJIDIC2 missing N5 kanji: " + " ".join(missing))
    ASSETS.mkdir(parents=True, exist_ok=True)
    (ASSETS / "kanji.json").write_text(json.dumps(kanji_list, ensure_ascii=False), encoding="utf-8")
    print(f"kanji items: {len(kanji_list)}")

if __name__ == "__main__":
    main()
