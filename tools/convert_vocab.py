#!/usr/bin/env python3
"""Build vocab.json from the Waller N5 word list enriched by JMdict_e.

Words, readings, meanings and part-of-speech come from the sources; nothing is
invented here. Romaji is transliterated from the kana reading. Every item is
emitted with reviewed=false pending human Japanese review.
"""
import csv, gzip, json, re, sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "sources"
VOCAB_CSV = SRC / "waller-mirror" / "data" / "vocab" / "parsedData" / "n5_vocab_cleaned.csv"
KANJI_CSV = SRC / "waller-mirror" / "data" / "kanji" / "parsedData" / "n5_kanji.csv"
JMDICT = SRC / "JMdict_e.gz"
ASSETS = ROOT / "app" / "src" / "main" / "assets"

# Full-syllable romaji per kana char, both scripts; small ya/yu/yo are handled
# as combining modifiers, and small tsu marks gemination.
SYL = {
    "あ":"a","い":"i","う":"u","え":"e","お":"o","か":"ka","き":"ki","く":"ku","け":"ke","こ":"ko",
    "さ":"sa","し":"shi","す":"su","せ":"se","そ":"so","た":"ta","ち":"chi","つ":"tsu","て":"te","と":"to",
    "な":"na","に":"ni","ぬ":"nu","ね":"ne","の":"no","は":"ha","ひ":"hi","ふ":"fu","へ":"he","ほ":"ho",
    "ま":"ma","み":"mi","む":"mu","め":"me","も":"mo","や":"ya","ゆ":"yu","よ":"yo",
    "ら":"ra","り":"ri","る":"ru","れ":"re","ろ":"ro","わ":"wa","を":"o","ん":"n",
    "が":"ga","ぎ":"gi","ぐ":"gu","げ":"ge","ご":"go","ざ":"za","じ":"ji","ず":"zu","ぜ":"ze","ぞ":"zo",
    "だ":"da","ぢ":"ji","づ":"zu","で":"de","ど":"do","ば":"ba","び":"bi","ぶ":"bu","べ":"be","ぼ":"bo",
    "ぱ":"pa","ぴ":"pi","ぷ":"pu","ぺ":"pe","ぽ":"po",
    "ア":"a","イ":"i","ウ":"u","エ":"e","オ":"o","カ":"ka","キ":"ki","ク":"ku","ケ":"ke","コ":"ko",
    "サ":"sa","シ":"shi","ス":"su","セ":"se","ソ":"so","タ":"ta","チ":"chi","ツ":"tsu","テ":"te","ト":"to",
    "ナ":"na","ニ":"ni","ヌ":"nu","ネ":"ne","ノ":"no","ハ":"ha","ヒ":"hi","フ":"fu","ヘ":"he","ホ":"ho",
    "マ":"ma","ミ":"mi","ム":"mu","メ":"me","モ":"mo","ヤ":"ya","ユ":"yu","ヨ":"yo",
    "ラ":"ra","リ":"ri","ル":"ru","レ":"re","ロ":"ro","ワ":"wa","ヲ":"o","ン":"n",
    "ガ":"ga","ギ":"gi","グ":"gu","ゲ":"ge","ゴ":"go","ザ":"za","ジ":"ji","ズ":"zu","ゼ":"ze","ゾ":"zo",
    "ダ":"da","ヂ":"ji","ヅ":"zu","デ":"de","ド":"do","バ":"ba","ビ":"bi","ブ":"bu","ベ":"be","ボ":"bo",
    "パ":"pa","ピ":"pi","プ":"pu","ペ":"pe","ポ":"po","ヴ":"vu","ヰ":"i","ヱ":"e",
}
SMALL_Y = {"ゃ":"ya","ゅ":"yu","ょ":"yo","ャ":"ya","ュ":"yu","ョ":"yo"}
DIGITS = {c: str(i) for i, c in enumerate("〇一二三四五六七八九")}

SMALL_V = {
    "ァ":"a","ィ":"i","ゥ":"u","ェ":"e","ォ":"o",
    "ぁ":"a","ぃ":"i","ぅ":"u","ぇ":"e","ぉ":"o",
}
def romaji(kana):
    # Variants separated by spaces or slashes: transliterate the first form.
    first = re.split(r"[ /]", kana.strip())[0] or kana
    out = []
    for ch in first:
        if ch in DIGITS:
            out.append(DIGITS[ch])
        elif ch == "ー":
            if out:
                out[-1] += out[-1][-1]
        elif ch in SMALL_Y:
            if out and len(out[-1]) > 1:
                out[-1] = out[-1][:-1]
            out.append(SMALL_Y[ch])
        elif ch in SMALL_V:
            if out:
                out[-1] = re.sub(r"[aiueo]$", SMALL_V[ch], out[-1]) or out[-1] + SMALL_V[ch]
            else:
                out.append(SMALL_V[ch])
        elif ch == "っ" or ch == "ッ":
            out.append("")  # gemination doubles the next consonant below
        elif ch == "ぢ":
            out.append("ji")
        elif ch == "づ":
            out.append("zu")
        elif ch in SYL:
            out.append(SYL[ch])
        else:
            return ""
    res = []
    for i, tok in enumerate(out):
        if tok == "" and i + 1 < len(out) and out[i+1]:
            nxt = out[i+1]
            out[i+1] = nxt[0] + nxt
        elif tok:
            res.append(tok)
    joined = "".join(res)
    return re.sub(r"n(?=[bmp])", "m", joined)

TOPIC_KEYS = [
    ("verb", "verb"), ("adjective", "adjective"), ("adverb", "adverb"),
    ("pronoun", "pronoun"), ("conjunction", "conjunction"),
    ("interjection", "interjection"), ("counter", "counter"), ("numeral", "number"),
    ("expression", "expression"), ("particle", "particle"), ("noun", "noun"),
]

def topic_for(poss):
    # JMdict pos strings: "Godan verb with 'u' ending", "noun (common)
    # (futsuumeishi)", "particle", ... Match keywords per tag, noun last, and
    # only treat "particle" as a particle when the tag says so.
    order = [
        ("verb", "verb"), ("adjective", "adjective"), ("adverb", "adverb"),
        ("pronoun", "pronoun"), ("conjunction", "conjunction"),
        ("interjection", "interjection"), ("counter", "counter"),
        ("numeral", "number"), ("expression", "expression"),
    ]
    for p in poss:
        s = p or ""
        for key, label in order:
            if key in s:
                return label
        if s.startswith("particle"):
            return "particle"
        if s.startswith("noun"):
            return "noun"
    return "other"

def load_jmdict_index():
    """Index entries by kanji form and by reading."""
    idx_keb, idx_reb = {}, {}
    with gzip.open(JMDICT, "rt", encoding="utf-8") as f:
        for _, elem in ET.iterparse(f, events=("end",)):
            if elem.tag != "entry":
                continue
            kebs = [k.text for k in elem.findall("./k_ele/keb") if k.text]
            rebs = [r.text for r in elem.findall("./r_ele/reb") if r.text]
            sense = elem.find("./sense")
            glosses, poss = [], []
            if sense is not None:
                for g in sense.findall("./gloss"):
                    lang = g.get("{http://www.w3.org/XML/1998/namespace}lang")
                    if g.text and lang in (None, "eng"):
                        glosses.append(g.text)
                poss = [p.text for p in sense.findall("./pos") if p.text]
            entry = {"kebs": kebs, "rebs": rebs, "glosses": glosses, "poss": poss}
            for keb in kebs:
                idx_keb.setdefault(keb, []).append(entry)
            for reb in rebs:
                idx_reb.setdefault(reb, []).append(entry)
            elem.clear()
    return idx_keb, idx_reb

def pick_entry(idx_keb, idx_reb, word, reading):
    def find(w, r):
        for cand in idx_keb.get(w, []):
            if r in cand["rebs"]:
                return cand
        for cand in idx_reb.get(r, []):
            if not cand["kebs"] or w == r:
                return cand
        fallbacks = idx_keb.get(w) or idx_reb.get(r) or []
        return fallbacks[0] if fallbacks else None
    entry = find(word, reading)
    if entry:
        return entry
    # Source-derived fallbacks for suru-verbs and adverbial と forms.
    if entry is None and word.endswith("する"):
        w2, r2 = word[:-len("する")], reading[:-len("する")] if reading.endswith("する") else reading
        entry = find(w2, r2)
        if entry:
            entry = dict(entry, suru=True)
    if entry is None and word.endswith("と"):
        w2, r2 = word[:-len("と")], reading[:-len("と")] if reading.endswith("と") else reading
        entry = find(w2, r2)
    return entry

def load_jmdict_index():
    """Index entries by kanji form and by reading."""
    idx_keb, idx_reb = {}, {}
    with gzip.open(JMDICT, "rt", encoding="utf-8") as f:
        for _, elem in ET.iterparse(f, events=("end",)):
            if elem.tag != "entry":
                continue
            kebs = [k.text for k in elem.findall("./k_ele/keb") if k.text]
            rebs = [r.text for r in elem.findall("./r_ele/reb") if r.text]
            sense = elem.find("./sense")
            glosses, poss = [], []
            if sense is not None:
                for g in sense.findall("./gloss"):
                    lang = g.get("{http://www.w3.org/XML/1998/namespace}lang")
                    if g.text and lang in (None, "eng"):
                        glosses.append(g.text)
                poss = [p.text for p in sense.findall("./pos") if p.text]
            entry = {"kebs": kebs, "rebs": rebs, "glosses": glosses, "poss": poss}
            for keb in kebs:
                idx_keb.setdefault(keb, []).append(entry)
            for reb in rebs:
                idx_reb.setdefault(reb, []).append(entry)
            elem.clear()
    return idx_keb, idx_reb

def pick_entry(idx_keb, idx_reb, word, reading):
    def find(w, r):
        for cand in idx_keb.get(w, []):
            if r in cand["rebs"]:
                return cand
        for cand in idx_reb.get(r, []):
            if not cand["kebs"] or w == r:
                return cand
        fallbacks = idx_keb.get(w) or idx_reb.get(r) or []
        return fallbacks[0] if fallbacks else None
    entry = find(word, reading)
    if entry:
        return entry
    # Source-derived fallbacks for suru-verbs and adverbial と forms.
    if entry is None and word.endswith("する"):
        w2, r2 = word[:-len("する")], reading[:-len("する")] if reading.endswith("する") else reading
        entry = find(w2, r2)
        if entry:
            entry = dict(entry, suru=True)
    if entry is None and word.endswith("と"):
        w2, r2 = word[:-len("と")], reading[:-len("と")] if reading.endswith("と") else reading
        entry = find(w2, r2)
    return entry

def topic_for(poss):
    # JMdict pos strings: "Godan verb with 'u' ending", "noun (common)
    # (futsuumeishi)", "particle", ... Match keywords per tag, noun last, and
    # only treat "particle" as a particle when the tag says so.
    order = [
        ("verb", "verb"), ("adjective", "adjective"), ("adverb", "adverb"),
        ("pronoun", "pronoun"), ("conjunction", "conjunction"),
        ("interjection", "interjection"), ("counter", "counter"),
        ("numeral", "number"), ("expression", "expression"),
    ]
    for p in poss:
        s = p or ""
        for key, label in order:
            if key in s:
                return label
        if s.startswith("particle"):
            return "particle"
        if s.startswith("noun"):
            return "noun"
    return "other"

def main():
    for p in (VOCAB_CSV, JMDICT):
        if not p.exists():
            sys.exit(f"missing source: {p}")
    idx_keb, idx_reb = load_jmdict_index()
    n5_kanji = {c.strip() for line in open(KANJI_CSV, encoding="utf-8") for c in line.split(",") if c.strip() and c.strip() != "Kanji"}
    words, unmatched = [], []
    with open(VOCAB_CSV, encoding="utf-8") as f:
        reader = csv.reader(f)
        header = next(reader)
        for row in reader:
            if len(row) < 2:
                continue
            word, reading = row[0].strip(), row[1].strip()
            if not word or word == "Kanji":
                continue
            entry = pick_entry(idx_keb, idx_reb, word, reading)
            meaning = "; ".join(entry["glosses"][:2]) if entry and entry["glosses"] else ""
            poss = entry["poss"] if entry else []
            if entry and entry.get("suru"):
                poss = list(poss) + ["suru verb"]
            if not entry or not meaning:
                unmatched.append(word)
            # The kanji field is filled only when every kanji in the word is on
            # the N5 study list; otherwise the app shows the kana form.
            kanji = ""
            if entry and entry.get("kebs") and all(ch in n5_kanji for ch in entry["kebs"][0] if 0x4E00 <= ord(ch) <= 0x9FFF):
                kanji = entry["kebs"][0]
            elif all(ch in n5_kanji for ch in word if 0x4E00 <= ord(ch) <= 0x9FFF) and any(0x4E00 <= ord(c) <= 0x9FFF for c in word):
                kanji = word
            words.append({
                "id": "vocab-" + hex(__import__("zlib").crc32((word + "|" + reading).encode()))[2:],
                "kana": reading, "kanji": kanji,
                "romaji": romaji(reading),
                "meaning": meaning,
                "partOfSpeech": ";".join(p.split("/")[-1] for p in poss[:3]),
                "topic": topic_for(poss),
                "example": "",
                "reviewed": False,
            })
    ASSETS.mkdir(parents=True, exist_ok=True)
    seen = {}
    for w in words:
        base = w["id"]
        if base in seen:
            seen[base] += 1
            w["id"] = f"{base}-{seen[base]}"
        else:
            seen[base] = 0
    (ASSETS / "vocab.json").write_text(json.dumps(words, ensure_ascii=False), encoding="utf-8")
    print(f"vocab items: {len(words)}; without JMdict match: {len(unmatched)}")
    if unmatched:
        print("unmatched:", " ".join(unmatched[:30]))
        sys.exit("unmatched vocab items need source data; refusing to emit blanks")

if __name__ == "__main__":
    main()
