# ZOYY NEBULA Premium — consolidated v14 status

This archive retains project version **v14**. It consolidates the current Premium work; it does not create v15.

## Runtime-backed features (implementation present; game testing still required)
- Dynamic FPS: unified FPS override controller; restores the saved user cap.
- Particle Reduction: uses Minecraft's Minimal particle option and restores the previous value.
- Entity Culling / Block Entity Culling: initial dispatcher mixin implementations; performance and visual correctness require in-game profiling.
- Animation Optimization: reduces entity render-distance scaling to 75% while enabled.
- Chunk Rendering: conservative two-chunk view-distance reduction, not a custom chunk scheduler.
- Animation Quality: temporarily disables entity shadows and view bobbing.
- Visual Effects: temporarily disables vanilla clouds.
- Ambient Sound: bundled audio and world-state-aware playback.
- Fog Quality: adjusts only clear-air render-distance end; submersion and environmental fog ranges are not modified.

## Not implemented
- Custom Cosmic Sky: six texture assets exist, but there is no GPU/frame-graph sky renderer. It remains locked and vanilla sky is unchanged.

## Consolidation fixes in this archive
- Clamp persisted fog multiplier to 1.0–2.0 and Dynamic FPS cap to 15–60 on config load.
- Persist Animation Quality and Visual Effects toggles through the config autosave.
- Keep Custom Cosmic Sky explicitly locked with a truthful UI explanation.
- Keep the fog mixin target descriptor pinned to the documented 1.21.11 method signature.

## Verification limits
- Static verifier and numerical fog regression tests are included.
- This environment has Java 21 but no Gradle executable or Gradle wrapper, so a Fabric/Loom build and JAR could not be produced here.
- No in-game test has been performed. Do not treat the current source as release-verified.
## Premium license input fix
- Route Minecraft 1.21.11 `CharInput` events from the main screen through the page/widget hierarchy.
- License key field accepts typed characters, normalizes letters to uppercase, and supports Backspace/Delete.
