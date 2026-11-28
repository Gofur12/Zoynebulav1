#!/usr/bin/env python3
"""Numerical regression checks mirroring FogQualityMath's contract."""
import math

def adjusted(start, end, multiplier):
    if not math.isfinite(start) or not math.isfinite(end) or end <= start:
        return end
    if not math.isfinite(multiplier):
        return end
    multiplier = max(1.0, min(2.0, multiplier))
    value = start + (end - start) * multiplier
    return value if math.isfinite(value) and value > start else end

cases = [
    ((10.0, 100.0, 1.0), 100.0),
    ((10.0, 100.0, 1.2), 118.0),
    ((10.0, 100.0, 2.0), 190.0),
    ((10.0, 100.0, 5.0), 190.0),
    ((10.0, 100.0, 0.2), 100.0),
    ((10.0, 100.0, float('nan')), 100.0),
    ((float('nan'), 100.0, 1.5), 100.0),
    ((100.0, 10.0, 1.5), 10.0),
]
for args, expected in cases:
    actual = adjusted(*args)
    assert actual == expected, (args, actual, expected)
print(f"FOG DISTANCE TEST: PASS ({len(cases)} cases)")
