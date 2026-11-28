#!/usr/bin/env python3
"""
ZOYY NEBULA - builds a 6-face sky cubemap (256x256 each) from tools/source/sky_source.jpg.

  sky_0..3  side faces (front, right, back, left). The image band around the horizon is
            mirror-tiled so the wrap-around has no visible seam.
  sky_4     top face    (stars / planets part of the image)
  sky_5     bottom face (sunset cloud sea part of the image)

Faces are kept small (256x256) on purpose: this is meant to be cheap on phones.
Needs: python3 + Pillow.   Usage: python3 tools/generate_sky.py
NOTE: the source artwork is user-supplied; its licence is the user's responsibility.
"""
import os
import sys

from PIL import Image, ImageOps

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "source", "sky_source.jpg")
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
    HERE, "..", "src", "main", "resources", "assets", "zoyynebula", "textures", "sky")
FACE = 256


def main():
    img = Image.open(SRC).convert("RGB")
    w, h = img.size  # 573 x 1129

    # --- sides: band centred on the glowing horizon (y ~ 720 in the source)
    band = img.crop((0, 420, w, 1020)).resize((round(w * FACE / 600), FACE), Image.LANCZOS)
    mirrored = ImageOps.mirror(band)
    strip = Image.new("RGB", (FACE * 4, FACE))
    x, flip = 0, False
    while x < strip.width:
        tile = mirrored if flip else band
        strip.paste(tile, (x, 0))
        x += tile.width
        flip = not flip
    # make the left/right ends of the whole strip meet: blend the last 24 px into the first 24 px
    seam = 24
    for i in range(seam):
        a = i / seam
        for y in range(FACE):
            p = strip.getpixel((strip.width - seam + i, y))
            q = strip.getpixel((i, y))
            strip.putpixel((strip.width - seam + i, y),
                           tuple(round(p[c] * (1 - a) + q[c] * a) for c in range(3)))

    os.makedirs(OUT, exist_ok=True)
    for f in range(4):
        strip.crop((f * FACE, 0, (f + 1) * FACE, FACE)).save(os.path.join(OUT, f"sky_{f}.png"), optimize=True)

    # --- top: starry upper part of the artwork
    img.crop((0, 0, w, w)).resize((FACE, FACE), Image.LANCZOS).save(os.path.join(OUT, "sky_4.png"), optimize=True)
    # --- bottom: sunset cloud sea
    ImageOps.flip(img.crop((0, h - w, w, h))).resize((FACE, FACE), Image.LANCZOS).save(
        os.path.join(OUT, "sky_5.png"), optimize=True)
    print("wrote sky_0..5.png to", os.path.abspath(OUT))


if __name__ == "__main__":
    main()
