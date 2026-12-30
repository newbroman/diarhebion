"""Records every proverb with Bangor University's own Welsh voice, at normal speed and slowly.

The app plays these files; no speech engine or voice model is inside it.
Voice: techiaith/cy_en_GB-bu_tts, the CC0 file (public domain; warm-started from the public-domain LJSpeech voice).
Do not take rhasspy's cy_GB-bu_tts-medium from before 17 Dec 2026, which the June 2026 app used: it was made from the
"lessac" voice, whose recordings are licensed for research only.

Runs in .github/workflows/voice.yml. Usage: make_voice.py <model.onnx> <proverbs.json> <out folder>
Writes <out>/<voice 0-2>/01.mp3 and 01s.mp3 and so on, and <out>/report.json.
"""
import json, re, subprocess, sys, wave
from pathlib import Path
import numpy as np
import onnxruntime as ort
from techiaith.g2p import BangorG2P

model, source, out = sys.argv[1:4]
cfg = json.load(open(model + ".json", encoding="utf-8"))
rate = cfg["audio"]["sample_rate"]
lines = [json.loads(l.rstrip().rstrip(",")) for l in open(source, encoding="utf-8") if l.startswith("{")]
g2p = BangorG2P(english_mode="native")
sess = ort.InferenceSession(model, providers=["CPUExecutionProvider"])
print("speakers", cfg.get("speaker_id_map"), "inference", cfg.get("inference"))


def say(text, sid, length, sway):
    ids = np.array([g2p.text_to_ids(text)], dtype=np.int64)
    feed = {"input": ids, "input_lengths": np.array([ids.shape[1]], dtype=np.int64),
            "scales": np.array([0.667, length, sway], dtype=np.float32), "sid": np.array([sid], dtype=np.int64)}
    a = sess.run(None, feed)[0].squeeze()
    return a / max(1e-4, np.abs(a).max()) * 0.9


def pitch(a):
    """Rough median pitch, to tell the voices apart."""
    f0 = []
    for i in range(0, len(a) - 1024, 512):
        w = a[i:i + 1024] - a[i:i + 1024].mean()
        if np.sqrt((w ** 2).mean()) < 0.05: continue
        c = np.correlate(w, w, "full")[1023:]
        lo, hi = rate // 350, rate // 70
        k = lo + int(c[lo:hi].argmax())
        if c[k] > 0.5 * c[0]: f0.append(rate / k)
    return round(float(np.median(f0)), 1) if f0 else None


report = {"config": {k: cfg.get(k) for k in ("speaker_id_map", "inference", "num_speakers")}, "voices": {}}
for sid in range(cfg["num_speakers"]):
    d = Path(out) / str(sid)
    d.mkdir(parents=True, exist_ok=True)
    rows = []
    for n, p in enumerate(lines, 1):
        # The voice varies its timing by chance. The slow take has no such sway, and a normal take that comes out
        # long is done again, so slow is always clearly slower.
        slow = say(p["cy"], sid, 1.8, 0.0)
        normal = min((say(p["cy"], sid, 1.05, 0.3) for _ in range(3)), key=lambda a: abs(len(slow) / len(a) - 1.7))
        for tag, a in (("", normal), ("s", slow)):
            pad = np.zeros(int(rate * 0.12))
            pcm = (np.concatenate([pad, a, pad]) * 32767).astype("<i2")
            wav = d / "x.wav"
            with wave.open(str(wav), "wb") as w:
                w.setnchannels(1); w.setsampwidth(2); w.setframerate(rate); w.writeframes(pcm.tobytes())
            subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav), "-af", "loudnorm=I=-18:TP=-1.5",
                            "-ar", "44100", "-ac", "1", "-b:a", "56k", "-map_metadata", "-1", str(d / f"{n:02d}{tag}.mp3")], check=True)
            rows.append([n, tag, round(len(a) / rate, 2), pitch(a)])
            wav.unlink()
    report["voices"][sid] = rows
    quick = {r[0]: r[2] for r in rows if not r[1]}
    slow = [r[0] for r in rows if r[1] and r[2] < 1.35 * quick[r[0]]]
    if slow: sys.exit(f"voice {sid}: the slow recording is hardly slower for {slow}")
    print(sid, "median pitch", np.median([r[3] for r in rows if r[3]]))
json.dump(report, open(Path(out) / "report.json", "w"))
