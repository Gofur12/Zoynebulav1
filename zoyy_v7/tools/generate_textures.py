#!/usr/bin/env python3
"""
ZOYY NEBULA - procedural texture generator (logo.png, background.png).
No third-party art is used; everything is computed. Needs python3 + numpy only.
"""
import os
import struct
import sys
import zlib

import numpy as np

OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
    os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "zoyynebula", "textures")
rng = np.random.default_rng(20261127)


def write_png(path, rgba):
    h, w, _ = rgba.shape
    raw = b"".join(b"\x00" + rgba[y].tobytes() for y in range(h))

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)


def smooth_noise(h, w, scale):
    gh, gw = h // scale + 2, w // scale + 2
    grid = rng.random((gh, gw))
    ys = np.linspace(0, gh - 2, h)
    xs = np.linspace(0, gw - 2, w)
    y0, x0 = ys.astype(int), xs.astype(int)
    fy, fx = (ys - y0)[:, None], (xs - x0)[None, :]
    fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
    a = grid[np.ix_(y0, x0)]
    b = grid[np.ix_(y0, x0 + 1)]
    c = grid[np.ix_(y0 + 1, x0)]
    d = grid[np.ix_(y0 + 1, x0 + 1)]
    return (a * (1 - fx) + b * fx) * (1 - fy) + (c * (1 - fx) + d * fx) * fy


def background(w=512, h=288):
    n = sum(smooth_noise(h, w, s) * a for s, a in ((96, 0.55), (48, 0.3), (24, 0.15)))
    n = (n - n.min()) / (n.max() - n.min())
    base = np.array([8, 6, 22], float)        # dark space
    violet = np.array([96, 48, 170], float)   # nebula violet
    blue = np.array([30, 70, 190], float)     # cosmic blue
    mixk = smooth_noise(h, w, 128)[..., None]
    cloud = (violet * (1 - mixk) + blue * mixk) * (n[..., None] ** 2.4) * 0.75
    img = base + cloud
    stars = rng.random((h, w)) > 0.9965
    img[stars] += rng.uniform(80, 200, (stars.sum(), 1))
    yy, xx = np.mgrid[0:h, 0:w]
    vig = 1 - 0.55 * (((xx - w / 2) / (w / 2)) ** 2 + ((yy - h / 2) / (h / 2)) ** 2) / 2
    img *= vig[..., None]
    out = np.dstack([np.clip(img, 0, 255), np.full((h, w), 255)]).astype(np.uint8)
    return out


def logo(size=128):
    yy, xx = np.mgrid[0:size, 0:size]
    cx = cy = (size - 1) / 2
    r = np.hypot(xx - cx, yy - cy) / (size / 2)
    ang = np.arctan2(yy - cy, xx - cx)
    ring = np.exp(-((r - 0.62) / 0.05) ** 2)
    ring2 = np.exp(-((r - 0.42) / 0.03) ** 2) * (0.5 + 0.5 * np.sin(ang * 3))
    core = np.exp(-(r / 0.16) ** 2)
    halo = np.exp(-(r / 0.9) ** 2) * 0.35
    spikes = np.exp(-(np.abs(np.sin(ang * 2)) * r * 9)) * np.exp(-r * 2.2) * 0.8
    violet = np.array([150, 90, 255], float)
    blue = np.array([70, 150, 255], float)
    white = np.array([245, 240, 255], float)
    rgb = (violet * ring[..., None] + blue * ring2[..., None] * 0.9
           + white * (core + spikes)[..., None] + violet * halo[..., None])
    alpha = np.clip(ring + ring2 * 0.8 + core + spikes + halo, 0, 1) * 255
    return np.dstack([np.clip(rgb, 0, 255), alpha]).astype(np.uint8)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    write_png(os.path.join(OUT, "background.png"), background())
    write_png(os.path.join(OUT, "logo.png"), logo())
    print("wrote background.png (512x288) and logo.png (128x128)")
