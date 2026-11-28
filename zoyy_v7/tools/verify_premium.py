#!/usr/bin/env python3
"""Static consistency checks for ZOYY NEBULA's Premium feature map.

This does not replace a Fabric/Gradle build or an in-game test. It catches
missing entitlement identifiers, duplicate UI rows, and stale renderer locks.
"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
FEATURES = {
    "CUSTOM_COSMIC_SKY": "Custom Cosmic Sky",
    "ENTITY_CULLING": "Entity Culling",
    "BLOCK_ENTITY_CULLING": "Block Entity Culling",
    "PARTICLE_REDUCTION": "Particle Reduction",
    "ANIMATION_OPTIMIZATION": "Animation Optimization",
    "CHUNK_RENDERING": "Chunk Rendering",
    "DYNAMIC_FPS": "Dynamic FPS",
    "AMBIENT_SOUND": "Ambient Sound",
    "FOG_QUALITY": "Fog Quality",
    "ANIMATION_QUALITY": "Animation Quality",
    "VISUAL_EFFECTS": "Visual Effects",
}

def read(path):
    p = ROOT / path
    if not p.exists():
        raise AssertionError(f"Missing required file: {path}")
    return p.read_text(encoding="utf-8")

errors = []
enum = read("src/main/java/zoyynebula/license/PremiumFeature.java")
for key in FEATURES:
    if not re.search(rf"\b{key}\s*\(", enum):
        errors.append(f"PremiumFeature enum missing {key}")

config = read("src/main/java/zoyynebula/config/UIConfig.java")
if "fogQualityEnabled" not in config:
    errors.append("Fog Quality runtime setting missing")
if "customCosmicSkyEnabled" in config:
    errors.append("Custom Cosmic Sky must remain locked until its GPU renderer exists")

graphics = read("src/main/java/zoyynebula/gui/GraphicsScreen.java")
for label in ["Fog Quality [PREMIUM]", "Custom Cosmic Sky [LOCKED]"]:
    count = graphics.count(label)
    if count != 1:
        errors.append(f"GraphicsScreen must contain exactly one '{label}' row (found {count})")

fog_mixin = read("src/main/java/zoyynebula/mixin/FogQualityMixin.java")
for token in ["CameraSubmersionType.NONE", "fogQualityEnabled", "PremiumFeature.FOG_QUALITY", "args.set(6", "FogQualityMath.adjustedEnd"]:
    if token not in fog_mixin:
        errors.append(f"Fog Quality runtime hook missing safety/behavior token: {token}")

mixins = read("src/main/resources/zoyynebula.mixins.json")
if "FogQualityMixin" not in mixins:
    errors.append("FogQualityMixin is not registered")
if "WorldRendererMixin" in mixins:
    errors.append("Do not register speculative Custom Cosmic Sky renderer mixin")

if errors:
    print("PREMIUM STATIC CHECK: FAIL")
    for item in errors:
        print(f" - {item}")
    sys.exit(1)

print("PREMIUM STATIC CHECK: PASS")
print(f" - {len(FEATURES)} entitlement identifiers found")
print(" - Fog Quality runtime hook registered with clear-air safety guard and bounded distance math")
print(" - Custom Cosmic Sky remains locked pending GPU frame-graph renderer")
print(" - This is a static check only; Fabric build and in-game tests remain required")
