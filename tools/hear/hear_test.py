"""Can Bangor University's Welsh speech models tell which of the 63 proverbs is being said?

Reads the proverbs as three computer voices say them (branch claude/voice-output). That is the easy case: a learner's
voice will do worse. For each model it reports the share of words heard wrongly, how often the nearest of the 63
proverbs is the right one, and the time taken. Nothing of the models goes into the app.
Usage: hear_test.py <proverbs.json> <voice folders> <report.md>
"""
import json, re, subprocess, sys, time
import numpy as np
from transformers import pipeline

P = [p["cy"] for p in json.load(open(sys.argv[1], encoding="utf-8"))]
plain = lambda s: re.sub(r"[^\w' ]", "", s.lower().replace("’", "'")).split()


def far(a, b):
    row = list(range(len(b) + 1))
    for i, x in enumerate(a, 1):
        last, row[0] = row[0], i
        for j, y in enumerate(b, 1):
            last, row[j] = row[j], min(row[j] + 1, row[j - 1] + 1, last + (x != y))
    return row[-1]


def sound(f):
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", f, "-ac", "1", "-ar", "16000", "-f", "f32le", "-"], capture_output=True, check=True).stdout
    return np.frombuffer(raw, dtype=np.float32)


out = ["| Model | Voice | Words wrong | Right proverb is nearest | Letters off, right proverb (middle, worst tenth) | Seconds each |", "|---|---|---|---|---|---|"]
heard = {}
for model in sys.argv[4:]:
    try:
        if "parakeet" in model:
            import nemo.collections.asr as nemo
            net = nemo.models.ASRModel.from_pretrained(model, map_location="cpu")
            asr = lambda x, **_: {"text": getattr(r := net.transcribe([x["raw"]], verbose=False)[0], "text", r)}
        else: asr = pipeline("automatic-speech-recognition", model=model, device="cpu")
    except Exception as e:
        out.append(f"| {model} | could not be fetched: {type(e).__name__} {str(e)[:200]!r} | | | | |"); print(out[-1]); continue
    for v in "012":
        wrong = words = right = 0; off = []; t = time.time()
        for i, p in enumerate(P):
            got = asr({"raw": sound(f"{sys.argv[2]}/{v}/{i + 1:02d}.mp3"), "sampling_rate": 16000}, **({"generate_kwargs": {"language": "cy", "task": "transcribe"}} if "whisper" in model else {}))["text"]
            a, b = plain(got), plain(p)
            wrong += far(a, b); words += len(b)
            d = [far(" ".join(a), " ".join(plain(q))) / max(1, len(" ".join(plain(q)))) for q in P]
            right += int(np.argmin(d)) == i; off.append(d[i]); heard.setdefault(p, []).append(got.strip())
        out.append(f"| {model} | {v} | {wrong / words:.0%} | {right} of {len(P)} | {np.median(off):.0%}, {np.quantile(off, .9):.0%} | {(time.time() - t) / len(P):.1f} |")
        print(out[-1], flush=True)
out += ["", "What was heard:", ""] + [f"- {p}: " + " / ".join(h) for p, h in heard.items()]
open(sys.argv[3], "w", encoding="utf-8").write("\n".join(out) + "\n")
