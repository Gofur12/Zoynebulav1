# ZOYY NEBULA Premium progress — v8

This batch wires five previously planned Premium controls into the client UI and runtime:

- Animation Optimization: temporarily caps vanilla entity render-distance scaling at 0.75; restores the previous value when disabled, master optimization is off, or Premium is inactive.
- Chunk Rendering: temporarily reduces vanilla render distance by two chunks (minimum 2); restores the previous value when disabled, master optimization is off, or Premium is inactive. This is a conservative workload preset, not a custom chunk scheduler.
- Animation Quality: turns off vanilla entity shadows and view bobbing; restores both previous values.
- Visual Effects: turns vanilla cloud rendering OFF; restores the previous cloud mode.
- Existing Dynamic FPS, Particle Reduction, Entity Culling and Block Entity Culling remain present.

Three of the seven requested remaining features are deliberately still locked rather than represented as working when they are not:

- Custom Cosmic Sky: six texture assets exist, but world-sky rendering and dimension/time handling are not wired.
- Ambient Sound: no ambient audio asset or world-positioned ambience player exists. UI sound assets are not ambient world audio.
- Fog Quality: no verified Minecraft 1.21.11 fog-renderer integration exists in this source; no speculative mixin was added.

All new toggles are Premium-gated and default OFF. Settings are restored when toggles are disabled, Optimization Enabled is turned off, or the Premium entitlement is no longer active. The source has not been compiled or runtime-tested against Minecraft 1.21.11; API/mixin compatibility must be verified by a real Gradle build and in-game test.
