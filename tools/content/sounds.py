"""Synthesize the app's short UI sounds (project-made, no third-party audio).

Writes app/src/main/assets/sounds/<name>.wav — 22.05 kHz mono 16-bit, each < 1 s.
"""
import wave
from pathlib import Path

import numpy as np

SR = 22050
OUT = Path(__file__).resolve().parents[2] / "app/src/main/assets/sounds"


def tone(freq, dur, vol=0.5, attack=0.005, decay=None, harmonics=(1.0, 0.3, 0.1)):
    t = np.arange(int(SR * dur)) / SR
    f = np.broadcast_to(freq, t.shape) if np.ndim(freq) else np.full_like(t, freq)
    phase = 2 * np.pi * np.cumsum(f) / SR
    w = sum(a * np.sin(phase * (i + 1)) for i, a in enumerate(harmonics))
    env = np.minimum(1, t / attack) * np.exp(-t / (decay or dur / 4))
    return vol * w * env / sum(harmonics)


def seq(*parts, gap=0.0):
    out = []
    for p in parts:
        out += [p, np.zeros(int(SR * gap))]
    return np.concatenate(out)


def mix(*parts):
    n = max(len(p) for p in parts)
    return sum(np.pad(p, (0, n - len(p))) for p in parts)


def save(name, x):
    x = np.clip(x / max(1e-6, np.abs(x).max()) * 0.85, -1, 1)
    OUT.mkdir(parents=True, exist_ok=True)
    with wave.open(str(OUT / f"{name}.wav"), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((x * 32767).astype("<i2").tobytes())


C5, E5, G5, C6, E6, G6 = 523.25, 659.25, 783.99, 1046.5, 1318.5, 1568.0

SOUNDS = {
    # soft wooden tap
    "tap": tone(880, 0.07, decay=0.015, harmonics=(1.0, 0.2)),
    # bubbly pop: fast upward chirp
    "pop": tone(np.linspace(400, 1200, int(SR * 0.09)), 0.09, decay=0.03),
    # paint fill: gentle "bloop" down-up
    "fill": tone(np.concatenate([np.linspace(700, 500, int(SR * 0.06)), np.linspace(500, 900, int(SR * 0.1))]), 0.16, decay=0.07),
    # sticker: two quick notes
    "sticker": seq(tone(G5, 0.07, decay=0.03), tone(C6, 0.12, decay=0.05)),
    # magic: sparkly upward arpeggio
    "magic": mix(*[np.pad(tone(f, 0.35, 0.4, decay=0.12, harmonics=(1.0, 0.5, 0.25)), (int(SR * i * 0.05), 0))
                   for i, f in enumerate((C6, E6, G6, C6 * 2, E6 * 2, G6 * 2))]),
    # ta-da: major chord fanfare
    "tada": seq(tone(G5, 0.12, decay=0.06),
                mix(tone(C5, 0.6, decay=0.3), tone(E5, 0.6, decay=0.3), tone(G5, 0.6, decay=0.3), tone(C6, 0.6, 0.6, decay=0.3))),
}

if __name__ == "__main__":
    for f in OUT.glob("*.ogg"):
        f.unlink()
    for name, x in SOUNDS.items():
        save(name, x)
        print(name, (OUT / f"{name}.wav").stat().st_size, "bytes")
