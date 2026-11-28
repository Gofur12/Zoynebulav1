# ZOYY NEBULA Premium v13 — final renderer integration assessment

## Scope
This pass covers the only two Premium features still marked incomplete:
- Custom Cosmic Sky
- Fog Quality

## Source audit
- The six cosmic sky textures are present under the project's resources.
- `GraphicsScreen` correctly keeps both controls locked; no non-functional toggle was added.
- `zoyynebula.mixins.json` currently registers only the entity and block-entity dispatcher mixins.
- There is no sky renderer, GPU pipeline, render-pass registration, fog state controller, or fog mixin in the source tree.
- Existing project metadata targets Minecraft 1.21.11 / Yarn 1.21.11+build.1, but those coordinates are explicitly marked unverified in `gradle.properties`.

## Why this pass does not enable either feature
A sky texture alone cannot replace Minecraft's sky rendering. A correct implementation needs a version-matched render hook, GPU vertex/shader resources, render-state handling, and resource reload / disposal behavior. Fog modification likewise needs a version-matched hook and must preserve underwater, lava, powder-snow, blindness, and other status-effect fog paths. Adding guessed mixin targets or toggles would risk a game crash or corrupt vanilla fog behavior.

## Validation
- Source tree audited.
- No guessed renderer mixins or fake UI controls were added.
- This environment has Java 21 but no Gradle executable or verified Gradle wrapper, so a Fabric compile and in-game test could not be performed.

## Remaining implementation requirements
1. Resolve exact Minecraft 1.21.11 Yarn + Loom + Fabric API coordinates from Fabric's version metadata.
2. Build and inspect the mapped client sources for the exact sky and fog render call sites.
3. Implement the cosmic sky render pass and resource lifecycle against those exact APIs.
4. Implement fog presets through the mapped fog state while preserving special fog contexts.
5. Compile, remap, launch, and test with Premium both active and inactive.

Both features remain locked until all five requirements are completed and tested.
