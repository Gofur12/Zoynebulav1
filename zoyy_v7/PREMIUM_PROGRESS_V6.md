# ZOYY NEBULA Premium — v6 progress

## Entity Culling (experimental source implementation)
- Added a Premium-gated `entityCullingEnabled` setting and Performance-page toggle.
- Added a client mixin at `EntityRenderDispatcher.shouldRender`.
- Distant entities (8+ blocks) are tested against block collision geometry using five sample rays.
- An entity is skipped only when all five samples are blocked. Nearby entities, the local player, glowing entities, and entities with passengers are excluded.
- The feature is off by default and requires an active online-validated Premium license.

## Limitations / validation
- This is a conservative first implementation, not a replacement for a mature optimized occlusion-culling engine.
- Raycasts are performed during render eligibility checks and may add CPU cost in entity-dense scenes; profile before enabling on low-end hardware.
- Collision geometry is used, so transparent blocks with collision can occlude entities. The five-point test reduces but does not eliminate edge-case false culling.
- Source has not been compiled against Minecraft 1.21.11 in this environment. Mixin target signature and mappings must be verified by a Gradle build before distributing a JAR.
