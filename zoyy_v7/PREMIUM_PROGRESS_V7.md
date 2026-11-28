# ZOYY NEBULA Premium — v7 progress

## Newly wired: Block Entity Culling
- Added `blockEntityCullingEnabled` config flag (off by default).
- Added a client mixin at `BlockEntityRenderDispatcher.render`.
- Requires Optimization Enabled, the Block Entity Culling toggle, and an active Premium entitlement.
- Skips a block entity only when a camera-to-block-center collider ray hits a different block first.
- Keeps targets within 6 blocks and treats ray misses / blocks without collision shapes as visible.
- Added the Premium toggle to Performance and registered the mixin.

## Limitations / validation
- This is a conservative first implementation, not a replacement for a mature multi-sample culling engine.
- Raycast cost and visual correctness must be tested in Minecraft 1.21.11, especially for unusual block-entity renderers and transparent/partial blocks.
- Source has not been compiled or launched against Minecraft in this environment. Do not describe this as game-tested.
