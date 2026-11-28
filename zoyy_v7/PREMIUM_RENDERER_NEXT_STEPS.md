# Remaining Premium renderer work (version stays v14)

This file tracks only the two unfinished Premium features. It does not claim either feature is implemented.

## Custom Cosmic Sky

Verified target on Yarn `1.21.11+build.1`:

- `WorldRenderer.renderSky(FrameGraphBuilder, Camera, GpuBufferSlice)`
- Descriptor: `(Lnet/minecraft/client/render/FrameGraphBuilder;Lnet/minecraft/client/render/Camera;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V`

Required implementation before unlock:

1. Register a GPU render pipeline compatible with the 1.21.11 frame graph.
2. Bind the six bundled sky textures through the client texture manager and handle resource reload/disposal.
3. Submit geometry in the sky pass without legacy immediate-mode GL calls.
4. Select sky by dimension and retain vanilla behavior in dimensions not explicitly supported.
5. Preserve vanilla sun, moon, stars, weather, horizon, and fog behavior where the custom sky does not replace them.
6. Compile and test with the exact Loom/Minecraft/Yarn versions, then test resource reload and dimension changes in-game.

## Fog Quality

Verified target on Yarn `1.21.11+build.1`:

- `FogRenderer.applyFog(Camera, int, RenderTickCounter, float, ClientWorld)`
- Return type: `org.joml.Vector4f`.
- The class also has a private buffer-writing overload taking `ByteBuffer`, color, and six fog range values.

Required implementation before unlock:

1. Identify the exact environmental fog ranges for each camera submersion type and status effect.
2. Adjust only the intended normal-air fog quality/range values; do not globally disable fog.
3. Preserve water, lava, powder snow, blindness, and darkness behavior.
4. Avoid mutating shared vectors/buffers after submission; use safe copies where required.
5. Compile and test transitions between air, water, lava, powder snow, and status effects.

## Current safe state

- Both UI controls remain visibly locked.
- No speculative renderer mixins are registered.
- The six sky textures remain bundled assets only.
- `tools/verify_premium.py` is a static source check, not a build or runtime test.
