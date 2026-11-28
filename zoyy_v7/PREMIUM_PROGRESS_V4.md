# ZOYY NEBULA Premium progress v4

## Implemented in source
- Dynamic FPS is now connected to the Premium entitlement `DYNAMIC_FPS`.
- When Premium is active and the user enables it, the mod temporarily applies a configurable FPS cap while a Minecraft screen/menu is open.
- The previous FPS cap is restored when the screen closes, the toggle is disabled, Premium is no longer active, or the client shuts down.
- Default is OFF; menu cap defaults to 30 FPS.

## Limitations / test required
- This is a menu-screen FPS cap, not an automatic GPU/CPU load detector.
- It has not been compiled against Minecraft/Fabric in this environment; Gradle is not installed and no wrapper is included.
- Runtime verification in Minecraft is still required before calling it release-ready.
