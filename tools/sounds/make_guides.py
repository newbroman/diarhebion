"""Spells how each proverb sounds for readers of each language, and puts the lines in assets/lang/<code>.json as "say".

Usage: python3 tools/sounds/make_guides.py          writes the lines
       python3 tools/sounds/make_guides.py --check  fails if a file has other lines
The sounds are in welsh.txt beside this file. English has its own lines, in proverbs.json, and Welsh uses those.
In words of two or more syllables the stressed one is in capitals; Japanese has no capitals and shows no stress.
What the letters stand for is explained to the reader in the text "spell" of each language.
"""
import json, re, sys
from pathlib import Path

HERE = Path(__file__).parent
ASSETS = HERE.parent.parent / "android/app/src/main/assets"
LONG = {"aa": "a", "ee": "e", "ii": "i", "oo": "o", "uu": "u"}
DIPH = ("ai", "ei", "oi", "ui", "au", "eu", "iu")
SYLLABLE = re.compile(r"^(?P<on>(?:ng|[bdgptkmnlrLvfTDxshjw])*)(?P<v>aa|ee|ii|oo|uu|ai|ei|oi|ui|au|eu|iu|[aeiou@])(?P<off>(?:ng|[bdgptkmnlrLvfTDxs])*)$")
plain = dict(zip("bdgptkmnlrvfsh", "bdgptkmnlrvfsh")) | {"ng": "ng", "L": "hl", "T": "th", "D": "dh", "x": "kh", "j": "y", "w": "w"}
SEVEN = {d: d for d in DIPH}


def table(vowels, diph=None, **cons):
    """Spellings by sound: a e i o u @ in that order, then the long ones where they differ."""
    v = dict(zip("aeiou@", vowels.split()[:6]))
    extra = dict(x.split("=") for x in vowels.split()[6:])
    for long, short in LONG.items():
        v[long] = extra.get(long, v[short])
    return v | (diph or SEVEN), plain | cons


def d(ai, ei, oi, ui, au, eu, iu):
    return dict(zip(DIPH, (ai, ei, oi, ui, au, eu, iu)))


TABLES = {
    "de": table("a e i o u ë aa=ah ee=eh ii=ih oo=oh uu=uh", d("ai", "ej", "oj", "uj", "au", "éu", "iu"), L="chl", x="ch", v="w", w="u", j="j"),
    "es": table("a e i o u ë", x="j"),
    "fr": table("a è i o ou eu ee=é oo=ô", d("aï", "èï", "oï", "ouï", "aou", "èou", "iou")),
    "it": table("a e i o u ë", j="i"),
    "pt-BR": table("a é i ó u â ee=ê oo=ô", d("ai", "ei", "ói", "ui", "au", "éu", "iu"), j="i"),
    "nb": table("a e i å o ë", d("ai", "ei", "åi", "oi", "ao", "eo", "io"), j="j"),
    "pl": table("a e i o u y", d("aj", "ej", "oj", "uj", "ał", "eł", "ił"), x="ch", v="w", w="ł", j="j"),
    "bg": table("а е и о у ъ", d("ай", "ей", "ой", "уй", "ау", "еу", "иу"), b="б", d="д", g="г", p="п", t="т", k="к", m="м", n="н", ng="нг",
                l="л", r="р", v="в", f="ф", s="с", h="х", L="хл", T="тх", D="дх", x="хх", j="й", w="у"),
    "vi": table("a e i o u ơ ee=ê oo=ô", d("ai", "ây", "oi", "ui", "ao", "eo", "iu"), d="đ"),
    "zh-Hans": table("a ê i o u e", d("ai", "ei", "oi", "uy", "ao", "êu", "iu")),
}
TABLES["nn"] = TABLES["nb"]


def letters(code, on, v, off, inside):
    vowels, cons = TABLES[code]
    o = [cons[c] for c in re.findall("ng|.", on)]
    c = [cons[x] for x in re.findall("ng|.", off)]
    front = v[0] in "ei" or code == "fr" and v == "@"
    last = re.findall("ng|.", on)[-1:]
    if code == "vi" and v == "ei": front = False  # written â
    if last == ["g"] and front:  # a hard g
        o[-1] = {"it": "gh", "vi": "gh", "es": "gu", "pt-BR": "gu", "fr": "gu"}.get(code, o[-1])
    if last == ["s"] and (code == "de" or inside and code in ("fr", "pt-BR")):
        o[-1] = "ss"  # never a z
    if code == "fr":  # no nasal vowels, no silent s
        c = [{"n": "nn", "m": "mm", "ng": "nng", "s": "ss"}.get(x, x) if i == 0 else x for i, x in enumerate(c)]
    s = "".join(o) + vowels[v] + "".join(c)
    if code in ("es", "pt-BR") and on[-1:] == "g" and v == "ui": s = s.replace("gui", "gúi")  # not the "gui" of "guitarra"
    return s.replace("йа", "я").replace("йу", "ю") if code == "bg" else s


KANA = {  # rows: a e i o u, and the sign for the consonant alone
    "": "ア エ イ オ ウ -", "b": "バ ベ ビ ボ ブ ブ", "d": "ダ デ ディ ド ドゥ ド", "g": "ガ ゲ ギ ゴ グ グ", "p": "パ ペ ピ ポ プ プ",
    "t": "タ テ ティ ト トゥ ト", "k": "カ ケ キ コ ク ク", "m": "マ メ ミ モ ム ム", "n": "ナ ネ ニ ノ ヌ ン", "l": "ラ レ リ ロ ル ル",
    "r": "ラ レ リ ロ ル ル", "v": "ヴァ ヴェ ヴィ ヴォ ヴ ヴ", "f": "ファ フェ フィ フォ フ フ", "s": "サ セ スィ ソ ス ス", "h": "ハ ヘ ヒ ホ フ フ",
    "x": "ハ ヘ ヒ ホ フ フ", "T": "サ セ スィ ソ ス ス", "D": "ザ ゼ ズィ ゾ ズ ズ", "j": "ヤ イェ イ ヨ ユ イ", "w": "ワ ウェ ウィ ウォ ウ ウ",
    "L": "フラ フレ フリ フロ フル フル", "ng": "ンガ ンゲ ンギ ンゴ ング ング",
}


def kana(word):
    out = ""
    sounds = re.findall("ng|aa|ee|ii|oo|uu|[ae]i|oi|ui|[aei]u|.", re.sub("[.']", "", word))
    i = 0
    while i < len(sounds):
        s = sounds[i]
        after = sounds[i + 1] if i + 1 < len(sounds) else ""
        row = KANA[s].split() if s in KANA else None
        if row and after and after[0] in "aeiou@":  # a consonant with its vowel
            v, i = after, i + 2
        elif row:
            before = sounds[i - 1][-1] if i else ""
            out += "ッハ" if s == "x" and before == "a" else "ン" if s == "ng" and after == "k" else row[5]
            i += 1
            continue
        else:
            row, v, i = KANA[""].split(), s, i + 1
        out += row["aeiou".index(v[0].replace("@", "a"))]
        if v in LONG: out += "ー"
        elif len(v) == 2: out += {"i": "イ", "u": "ウ"}[v[1]]
    return out


def word(code, w):
    if code == "ja": return kana(w)
    parts = w.split(".")
    done = []
    for p in parts:
        m = SYLLABLE.match(p.lstrip("'"))
        if not m: sys.exit(f"cannot read the syllable {p} in {w}")
        s = letters(code, m["on"], m["v"], m["off"], bool(done))
        done.append(s.upper() if p[0] == "'" else s)
    if len(parts) > 1 and w.count("'") != 1: sys.exit(f"{w}: one stressed syllable, please")
    return "-".join(done)


def line(code, text):
    s = " ".join(word(code, w.rstrip(",")) + ("," if w.endswith(",") else "") for w in text.split())
    return s.replace(", ", "、") if code == "ja" else s.replace(", ", "，") if code == "zh-Hans" else s


lines = [l.strip() for l in open(HERE / "welsh.txt", encoding="utf-8") if l.strip() and l[0] != "#"]
proverbs = json.load(open(ASSETS / "proverbs.json", encoding="utf-8"))
if len(lines) != len(proverbs): sys.exit(f"{len(lines)} lines for {len(proverbs)} proverbs")
wrong = []
for code in ["ja", *TABLES]:
    path = ASSETS / f"lang/{code}.json"
    old = path.read_text(encoding="utf-8")
    at, rows = 0, []
    for row in old.split("\n"):
        if row.startswith(('{"t":', '{"say":')):
            p = json.loads(row.rstrip(","))
            new = {"say": line(code, lines[at]), **{k: v for k, v in p.items() if k != "say"}}
            row = json.dumps(new, ensure_ascii=False, separators=(",", ":")) + ("," if row.endswith(",") else "")
            at += 1
        rows.append(row)
    if at != len(lines): sys.exit(f"{code}: {at} proverbs found, one to a line")
    new = "\n".join(rows)
    if new != old:
        wrong.append(code)
        if "--check" not in sys.argv: path.write_text(new, encoding="utf-8")
if "--check" in sys.argv and wrong: sys.exit("other sound lines than make_guides.py makes: " + ", ".join(wrong))
print("sound lines:", "checked" if "--check" in sys.argv else "written for " + ", ".join(wrong))
