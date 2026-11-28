#!/usr/bin/env python3
"""
ZOYY NEBULA - original UI sound generator.

Every sound is synthesized from scratch (sines, filtered noise, envelopes),
so no third-party audio is used. Output is real Ogg Vorbis, encoded by ffmpeg
(libvorbis). Re-run to reproduce the exact same assets (noise uses a fixed seed).

Usage:  python3 tools/generate_sounds.py [output_dir]
Needs:  python3 + numpy, ffmpeg with libvorbis.
"""
import os
import subprocess
import sys
import tempfile
import wave

import numpy as np

SR = 44100
RNG = np.random.default_rng(20261127)
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
    os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "zoyynebula", "sounds")


def t_axis(ms):
    return np.arange(int(SR * ms / 1000.0)) / SR


def exp_env(t, attack_ms, decay_ms):
    a = np.clip(t / max(attack_ms / 1000.0, 1e-4), 0, 1)
    d = np.exp(-t / (decay_ms / 1000.0))
    return a * d


def tone(freq, t, partials=((1, 1.0),)):
    """freq may be a scalar or an array (glide). Phase is integrated so glides stay click-free."""
    f = np.broadcast_to(np.asarray(freq, dtype=float), t.shape)
    phase = 2 * np.pi * np.cumsum(f) / SR
    return sum(amp * np.sin(k * phase) for k, amp in partials)


def lowpass(x, cutoff):
    """One-pole lowpass. cutoff may be scalar or per-sample array."""
    c = np.broadcast_to(np.asarray(cutoff, dtype=float), x.shape)
    alpha = 1 - np.exp(-2 * np.pi * c / SR)
    y = np.empty_like(x)
    acc = 0.0
    for i in range(len(x)):
        acc += alpha[i] * (x[i] - acc)
        y[i] = acc
    return y


def highpass(x, cutoff):
    return x - lowpass(x, cutoff)


def finish(x, peak=0.5, fade_ms=4):
    """Remove DC and sub-bass, fade the edges, normalise to a modest peak (no distortion)."""
    x = highpass(x, 180)  # keeps bass out of long gaming sessions
    n = int(SR * fade_ms / 1000)
    ramp = np.linspace(0, 1, n)
    x[:n] *= ramp
    x[-n:] *= ramp[::-1]
    m = np.max(np.abs(x))
    return x * (peak / m) if m > 0 else x


def noise(t):
    return RNG.uniform(-1, 1, t.shape)


def mix(length_ms, *layers):
    out = np.zeros(int(SR * length_ms / 1000.0))
    for offset_ms, sig in layers:
        o = int(SR * offset_ms / 1000.0)
        end = min(len(out), o + len(sig))
        out[o:end] += sig[: end - o]
    return out


# ---------------------------------------------------------------- sounds
def ui_hover():
    t = t_axis(40)
    s = tone(2600, t, ((1, 1.0), (1.5, 0.25))) * exp_env(t, 1, 9)
    return finish(s, peak=0.22)


def ui_click():
    t = t_axis(80)
    glide = 1900 * np.exp(-t * 14) + 800
    body = tone(glide, t, ((1, 1.0), (2, 0.2))) * exp_env(t, 0.8, 16)
    shimmer = tone(4200, t) * exp_env(t, 0.5, 9) * 0.18  # subtle cosmic sparkle
    tick = lowpass(noise(t), 7000) * exp_env(t, 0.2, 2.5) * 0.25
    return finish(body + shimmer + tick, peak=0.42)


def ui_toggle_on():
    t = t_axis(190)
    f = 520 * (2.6 ** np.clip(t / 0.15, 0, 1))
    s = tone(f, t, ((1, 1.0), (2, 0.3), (3, 0.1))) * exp_env(t, 6, 70)
    s += tone(f * 1.5, t) * exp_env(t, 8, 55) * 0.25
    return finish(s, peak=0.42)


def ui_toggle_off():
    t = t_axis(160)
    f = 1150 * (0.36 ** np.clip(t / 0.13, 0, 1))
    s = tone(f, t, ((1, 1.0), (2, 0.18))) * exp_env(t, 4, 55)
    return finish(s, peak=0.38)


def _whoosh(rising):
    t = t_axis(240)
    n = noise(t)
    p = np.clip(t / 0.22, 0, 1)
    cutoff = (500 + 5500 * p) if rising else (6000 - 5200 * p)
    band = highpass(lowpass(n, cutoff), 350)
    env = np.sin(np.pi * np.clip(t / 0.24, 0, 1)) ** 1.6
    pad = tone(300 + 500 * p if rising else 800 - 500 * p, t) * env * 0.08
    return finish(band * env + pad, peak=0.30, fade_ms=8)


def ui_page_open():
    return _whoosh(True)


def ui_page_close():
    return _whoosh(False)


def ui_slider():
    t = t_axis(24)
    s = tone(3100, t) * exp_env(t, 0.5, 4.5)
    return finish(s, peak=0.14, fade_ms=2)


def _bell(freq, ms, decay_ms, amp=1.0):
    t = t_axis(ms)
    return amp * tone(freq, t, ((1, 1.0), (2.01, 0.28), (3.98, 0.08))) * exp_env(t, 3, decay_ms)


def ui_success():
    s = mix(520, (0, _bell(784, 380, 110)), (95, _bell(1175, 420, 150, 0.9)))
    return finish(s, peak=0.38)


def ui_error():
    t1 = t_axis(150)
    t2 = t_axis(220)
    a = tone(392, t1, ((1, 1.0), (3, 0.12))) * exp_env(t1, 4, 70)
    b = tone(294, t2, ((1, 1.0), (3, 0.12))) * exp_env(t2, 4, 95)
    return finish(mix(330, (0, a), (110, b)), peak=0.34)


def ui_notification():
    s = mix(560, (0, _bell(988, 300, 90, 0.85)), (130, _bell(1319, 430, 140)))
    return finish(s, peak=0.32)


def ui_profile_select():
    notes = [523.25, 659.25, 783.99, 1046.5]
    layers = [(i * 62, _bell(f, 300, 100, 0.8 + 0.07 * i)) for i, f in enumerate(notes)]
    t = t_axis(260)
    sweep = tone(900 + 2600 * np.clip(t / 0.25, 0, 1), t) * exp_env(t, 10, 80) * 0.12
    layers.append((0, sweep))
    return finish(mix(640, *layers), peak=0.40)


SOUNDS = {
    "ui_hover": ui_hover, "ui_click": ui_click,
    "ui_toggle_on": ui_toggle_on, "ui_toggle_off": ui_toggle_off,
    "ui_page_open": ui_page_open, "ui_page_close": ui_page_close,
    "ui_slider": ui_slider, "ui_success": ui_success,
    "ui_error": ui_error, "ui_notification": ui_notification,
    "ui_profile_select": ui_profile_select,
}


def write_wav(path, x):
    pcm = np.int16(np.clip(x, -1, 1) * 32767)
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())


def main():
    os.makedirs(OUT, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        for name, fn in SOUNDS.items():
            wav = os.path.join(tmp, name + ".wav")
            ogg = os.path.join(OUT, name + ".ogg")
            x = fn()
            write_wav(wav, x)
            subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav, "-ac", "1",
                            "-c:a", "libvorbis", "-q:a", "4", ogg], check=True)
            print(f"{name}.ogg  {len(x) / SR * 1000:.0f} ms  peak {np.max(np.abs(x)):.2f}")


if __name__ == "__main__":
    main()
