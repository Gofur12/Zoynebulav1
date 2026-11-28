# ZOYY NEBULA Premium v12 — FPS arbitration stability fix

## What changed
- Unified Dynamic FPS and Background Performance Mode into one FPS override controller.
- When both modes request a cap, the strictest (lowest) cap wins.
- The original user FPS limit is saved once and restored only after all active cap conditions end.
- Shutdown restores the original FPS limit if an override is active.

## Why
The previous independent controllers could save each other's temporary FPS values. For example, opening a menu while the game window was unfocused could cause one mode to restore a temporary cap instead of the user's actual FPS setting.

## Validation
- Source-level review performed.
- ZIP integrity checked.
- Not compiled or runtime-tested against Minecraft 1.21.11 in this environment.

## Remaining work
Custom Cosmic Sky and Fog Quality still require actual renderer integration. They are intentionally not marked implemented until the GPU sky pass and safe fog parameter handling are complete.
