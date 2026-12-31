#!/usr/bin/env python3
"""Build kana.json and strokes.json from KanjiVG SVGs.

Stroke points stay in KanjiVG's 109x109 space and are resampled to 32 points
per stroke, ready for the tracing matcher. Small kana (ゃ etc.) are separate
items so combinations like きゃ are practised character by character.
"""
import json, os, re, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SVG_DIR = ROOT / "sources" / "kanjivg" / "kanji"
ASSETS = ROOT / "app" / "src" / "main" / "assets"

HIRA_BASE = "あいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわをん"
HIRA_DAK = "がぎぐげござじずぜぞだぢづでどばびぶべぼ"
HIRA_HAND = "ぱぴぷぺぽ"
HIRA_SMALL = "ゃゅょっ"
KATA_BASE = "アイウエオカキクケコサシスセソタチツテトナニヌネノハヒフヘホマミムメモヤユヨラリルレロワヲン"
KATA_DAK = "ガギグゲゴザジズゼゾダヂヅデドバビブベボ"
KATA_HAND = "パピプペポ"
KATA_SMALL = "ャュョッー"

ROMAJI = {
    "あ":"a","い":"i","う":"u","え":"e","お":"o","か":"ka","き":"ki","く":"ku","け":"ke","こ":"ko",
    "さ":"sa","し":"shi","す":"su","せ":"se","そ":"so","た":"ta","ち":"chi","つ":"tsu","て":"te","と":"to",
    "な":"na","に":"ni","ぬ":"nu","ね":"ne","の":"no","は":"ha","ひ":"hi","ふ":"fu","へ":"he","ほ":"ho",
    "ま":"ma","み":"mi","む":"mu","め":"me","も":"mo","や":"ya","ゆ":"yu","よ":"yo",
    "ら":"ra","り":"ri","る":"ru","れ":"re","ろ":"ro","わ":"wa","を":"wo","ん":"n",
    "が":"ga","ぎ":"gi","ぐ":"gu","げ":"ge","ご":"go","ざ":"za","じ":"ji","ず":"zu","ぜ":"ze","ぞ":"zo",
    "だ":"da","ぢ":"ji","づ":"zu","で":"de","ど":"do","ば":"ba","び":"bi","ぶ":"bu","べ":"be","ぼ":"bo",
    "ぱ":"pa","ぴ":"pi","ぷ":"pu","ぺ":"pe","ぽ":"po",
    "ア":"a","イ":"i","ウ":"u","エ":"e","オ":"o","カ":"ka","キ":"ki","ク":"ku","ケ":"ke","コ":"ko",
    "サ":"sa","シ":"shi","ス":"su","セ":"se","ソ":"so","タ":"ta","チ":"chi","ツ":"tsu","テ":"te","ト":"to",
    "ナ":"na","ニ":"ni","ヌ":"nu","ネ":"ne","ノ":"no","ハ":"ha","ヒ":"hi","フ":"fu","ヘ":"he","ホ":"ho",
    "マ":"ma","ミ":"mi","ム":"mu","メ":"me","モ":"mo","ヤ":"ya","ユ":"yu","ヨ":"yo",
    "ラ":"ra","リ":"ri","ル":"ru","レ":"re","ロ":"ro","ワ":"wa","ヲ":"wo","ン":"n",
    "ガ":"ga","ギ":"gi","グ":"gu","ゲ":"ge","ゴ":"go","ザ":"za","ジ":"ji","ズ":"zu","ゼ":"ze","ゾ":"zo",
    "ダ":"da","ヂ":"ji","ヅ":"zu","デ":"de","ド":"do","バ":"ba","ビ":"bi","ブ":"bu","ベ":"be","ボ":"bo",
    "パ":"pa","ピ":"pi","プ":"pu","ペ":"pe","ポ":"po",
}

NUM = re.compile(r"-?\d+(?:\.\d+)?")

def tokenize(d):
    """Yield (command_letter, [numbers]) pairs from an SVG path string."""
    out = []
    cur_cmd, cur_nums = None, []
    for m in re.finditer(r"[A-Za-z]|-?\d+(?:\.\d+)?", d):
        tok = m.group(0)
        if re.match(r"[A-Za-z]", tok):
            if cur_cmd:
                out.append((cur_cmd, cur_nums))
            cur_cmd, cur_nums = tok, []
        else:
            cur_nums.append(float(tok))
    if cur_cmd:
        out.append((cur_cmd, cur_nums))
    return out

def parse_path(d):
    """Return a dense polyline of points for one SVG path (109x109 space)."""
    pts = []
    cur = start = (0.0, 0.0)
    prev_c2 = prev_q = None
    for cmd, nums in tokenize(d):
        base = cmd.upper()
        rel = cmd.islower()
        j = 0

        def shift(x, y):
            return (x + cur[0], y + cur[1]) if rel else (x, y)

        if base == "M":
            while j + 2 <= len(nums):
                cur = start = shift(nums[j], nums[j+1]); pts.append(cur); j += 2
            prev_c2 = prev_q = None
        elif base == "L":
            while j + 2 <= len(nums):
                cur = shift(nums[j], nums[j+1]); pts.append(cur); j += 2
        elif base == "H":
            while j + 1 <= len(nums):
                v = nums[j]; cur = (v + cur[0], cur[1]) if rel else (v, cur[1]); pts.append(cur); j += 1
        elif base == "V":
            while j + 1 <= len(nums):
                v = nums[j]; cur = (cur[0], v + cur[1]) if rel else (cur[0], v); pts.append(cur); j += 1
        elif base in ("C", "S"):
            if base == "C":
                triples = []
                while j + 6 <= len(nums):
                    triples.append((nums[j:j+2], nums[j+2:j+4], nums[j+4:j+6])); j += 6
            else:
                triples = []
                while j + 4 <= len(nums):
                    triples.append((None, nums[j:j+2], nums[j+2:j+4])); j += 4
            for c1n, c2n, enn in triples:
                c2 = shift(*c2n)
                end = shift(*enn)
                if c1n is None:
                    c1 = prev_c2 if prev_c2 else cur
                    c1 = (2*cur[0] - c1[0], 2*cur[1] - c1[1])
                else:
                    c1 = shift(*c1n)
                bezier(pts, cur, c1, c2, end)
                cur = end; prev_c2 = c2
            prev_q = None
        elif base in ("Q", "T"):
            pairs = []
            if base == "Q":
                while j + 4 <= len(nums):
                    pairs.append((nums[j:j+2], nums[j+2:j+4])); j += 4
            else:
                while j + 2 <= len(nums):
                    pairs.append((None, nums[j:j+2])); j += 2
            for cn, enn in pairs:
                if cn is None:
                    q = prev_q if prev_q else cur
                    ctrl = (2*cur[0] - q[0], 2*cur[1] - q[1])
                else:
                    ctrl = shift(*cn)
                end = shift(*enn)
                quad(pts, cur, ctrl, end)
                cur = end; prev_q = ctrl
            prev_c2 = None
        elif base == "A":
            while j + 7 <= len(nums):
                j += 7
                end = shift(nums[j], nums[j+1]); j += 2
                cur = end; pts.append(cur)
        elif base == "Z":
            cur = start
    return pts

def bezier(pts, p0, p1, p2, p3):
    for s in range(1, 9):
        t = s / 8
        u = 1 - t
        x = u*u*u*p0[0] + 3*u*u*t*p1[0] + 3*u*t*t*p2[0] + t*t*t*p3[0]
        y = u*u*u*p0[1] + 3*u*u*t*p1[1] + 3*u*t*t*p2[1] + t*t*t*p3[1]
        pts.append((x, y))

def quad(pts, p0, p1, p2):
    for s in range(1, 9):
        t = s / 8
        u = 1 - t
        x = u*u*p0[0] + 2*u*t*p1[0] + t*t*p2[0]
        y = u*u*p0[1] + 2*u*t*p1[1] + t*t*p2[1]
        pts.append((x, y))

def resample(pts, n=32):
    """Uniform arc-length resampling to n points, endpoints included."""
    if len(pts) < 2:
        return [[round(pts[0][0], 2), round(pts[0][1], 2)]] * n
    seglen = []
    total = 0.0
    for a, b in zip(pts, pts[1:]):
        d = ((b[0]-a[0])**2 + (b[1]-a[1])**2) ** 0.5
        seglen.append(d); total += d
    if total == 0:
        return [[round(pts[0][0], 2), round(pts[0][1], 2)]] * n
    out, target, acc, idx = [], 0.0, 0.0, 0
    for k in range(n):
        target = total * k / (n - 1)
        while idx < len(seglen) - 1 and acc + seglen[idx] < target:
            acc += seglen[idx]; idx += 1
        a, b = pts[idx], pts[idx+1]
        f = 0.0 if seglen[idx] == 0 else (target - acc) / seglen[idx]
        out.append([round(a[0] + f*(b[0]-a[0]), 2), round(a[1] + f*(b[1]-a[1]), 2)])
    return out

def svg_for(ch):
    name = f"{ord(ch):05x}.svg"
    p = SVG_DIR / name
    return p if p.exists() else None

def extract_strokes(svg_path):
    text = svg_path.read_text(encoding="utf-8")
    strokes = []
    for m in re.finditer(r'<path[^>]*id="kvg:[^"]*-s(\d+)"[^>]*d="([^"]+)"', text):
        strokes.append((int(m.group(1)), m.group(2)))
    strokes.sort()
    return [d for _, d in strokes]

def main():
    if not SVG_DIR.exists():
        sys.exit("KanjiVG not found at sources/kanjivg; see tools/README.md")
    ASSETS.mkdir(parents=True, exist_ok=True)
    kana, strokes_out = [], []
    missing = []
    groups = [
        ("hiragana", "base", HIRA_BASE), ("hiragana", "dakuten", HIRA_DAK),
        ("hiragana", "handakuten", HIRA_HAND), ("hiragana", "small", HIRA_SMALL),
        ("katakana", "base", KATA_BASE), ("katakana", "dakuten", KATA_DAK),
        ("katakana", "handakuten", KATA_HAND), ("katakana", "small", KATA_SMALL),
    ]
    for script, category, chars in groups:
        for ch in chars:
            svg = svg_for(ch)
            if svg is None:
                missing.append(ch); continue
            sid = f"kana-{ord(ch):04x}"
            kana.append({
                "id": sid, "kana": ch, "romaji": ROMAJI.get(ch, ""),
                "script": script, "category": category, "reviewed": False,
            })
            path_ds = extract_strokes(svg)
            pts_by_stroke = [resample(parse_path(d)) for d in path_ds]
            strokes_out.append({
                "id": sid, "char": ch, "strokeCount": len(pts_by_stroke),
                "strokes": pts_by_stroke,
            })
    if missing:
        sys.exit("Missing KanjiVG SVG for: " + " ".join(missing))
    (ASSETS / "kana.json").write_text(json.dumps(kana, ensure_ascii=False), encoding="utf-8")
    (ASSETS / "strokes.json").write_text(json.dumps(strokes_out, ensure_ascii=False), encoding="utf-8")
    print(f"kana items: {len(kana)}; stroke files: {len(strokes_out)}")

if __name__ == "__main__":
    main()
