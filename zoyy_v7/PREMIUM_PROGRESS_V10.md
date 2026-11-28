# ZOYY NEBULA Premium — v10: Cosmic Sky + Fog investigation

This pass covers both remaining Premium items together. It deliberately does **not** mark either feature as implemented.

## Custom Cosmic Sky
- Verified six existing sky-face assets at `src/main/resources/assets/zoyynebula/textures/sky/sky_0.png` through `sky_5.png` (256x256 RGB).
- The current project has no world-render callback or sky-renderer mixin. The images alone are not a working sky renderer.
- A correct implementation still needs a 1.21.11-compatible render hook, cube-face orientation/rotation, dimension checks (Overworld only unless explicitly configured), resource reload handling, and a runtime test with other rendering mods.

## Fog Quality
- The current project has no fog-renderer hook or fog-specific runtime controller.
- It remains locked in GraphicsScreen. No unrelated setting (such as render distance or clouds) is mislabeled as fog quality.
- A correct implementation needs the exact 1.21.11 fog API/mixin target and must preserve vanilla fog in water, lava, powder snow, blindness, and other special cases.

## Verification
- UI continues to show both controls as LOCKED, which is intentional and truthful.
- No unsupported mixin or guessed Fabric API method was added.
- Java compilation/runtime compatibility is still unverified; this environment does not have a configured Gradle wrapper/runtime or resolved Minecraft dependencies.

## Next required step
Resolve exact Yarn/Fabric API artifacts for Minecraft 1.21.11, then implement and test the sky and fog hooks against those actual signatures. Do not unlock either toggle until those tests pass.
