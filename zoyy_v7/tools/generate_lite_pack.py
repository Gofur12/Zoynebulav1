#!/usr/bin/env python3
"""
ZOYY NEBULA - "ZOYY Lite Terrain" resource pack generator.

Writes flat, low-detail 16x16 ground textures (original, computed - nothing copied from Minecraft)
plus pack.mcmeta into src/main/resources/resourcepacks/zoyy_lite/.
Needs: python3 + numpy + Pillow.
"""
import json
import os

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
PACK = os.path.join(HERE, "..", "src", "main", "resources", "resourcepacks", "zoyy_lite")
TEX = os.path.join(PACK, "assets", "minecraft", "textures", "block")
rng = np.random.default_rng(1127)


def flat(rgb, jitter=5):
    """16x16 near-flat colour with a tiny bit of noise so surfaces do not look dead."""
    base = np.array(rgb, dtype=int)
    noise = rng.integers(-jitter, jitter + 1, (16, 16, 1))
    px = np.clip(base + noise, 0, 255).astype(np.uint8)
    alpha = np.full((16, 16, 1), 255, np.uint8)
    return np.concatenate([px, alpha], axis=2)


def save(name, arr):
    Image.fromarray(arr, "RGBA").save(os.path.join(TEX, name + ".png"), optimize=True)


def main():
    os.makedirs(TEX, exist_ok=True)
    colours = {
        "dirt": (121, 85, 58), "coarse_dirt": (110, 78, 54), "stone": (125, 125, 128),
        "cobblestone": (112, 112, 116), "sand": (219, 207, 163), "red_sand": (190, 102, 33),
        "gravel": (131, 127, 126), "deepslate": (77, 77, 82), "netherrack": (110, 54, 53),
        "snow": (245, 250, 250),
    }
    for n, c in colours.items():
        save(n, flat(c))

    save("grass_block_top", flat((150, 150, 150), 4))  # grey: Minecraft tints it by biome
    dirt = flat(colours["dirt"])
    save("grass_block_side", dirt)
    overlay = np.zeros((16, 16, 4), np.uint8)           # tinted grass strip on top of the side
    overlay[:4] = flat((150, 150, 150), 4)[:4]
    save("grass_block_side_overlay", overlay)

    mcmeta = {"pack": {
        # UNVERIFIED for 1.21.11: check the exact resource-pack format number for your game version.
        "pack_format": 75,
        "description": "ZOYY Lite Terrain - flat, low-detail ground textures"}}
    with open(os.path.join(PACK, "pack.mcmeta"), "w", encoding="utf-8") as f:
        json.dump(mcmeta, f, indent=2)
    print("wrote", len(colours) + 3, "textures + pack.mcmeta")


if __name__ == "__main__":
    main()
