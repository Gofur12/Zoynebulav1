# Premium renderer integration — v14

This release records the verified Minecraft 1.21.11 Yarn API surface for the two remaining Premium renderer features. It does **not** enable either feature or register speculative Mixins.

## Verified target methods

### Custom Cosmic Sky

`net.minecraft.client.render.WorldRenderer.renderSky(FrameGraphBuilder, Camera, GpuBufferSlice)`

Descriptor:
`(Lnet/minecraft/client/render/FrameGraphBuilder;Lnet/minecraft/client/render/Camera;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V`

This is a frame-graph pass. A correct custom sky needs GPU pipeline/shader registration, frame-graph-compatible draw submission, texture lifecycle/reload handling, dimension/weather/time-of-day decisions, and fallback to vanilla sky. Replacing this pass with legacy immediate-mode rendering is not safe.

### Fog Quality

`net.minecraft.client.render.fog.FogRenderer.applyFog(Camera, int, RenderTickCounter, float, ClientWorld)`

Descriptor:
`(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;`

The renderer also has a private buffer-writing overload:
`applyFog(ByteBuffer, int, Vector4f, float, float, float, float, float, float)`.

A safe quality control must preserve camera submersion and status-effect behavior (water, lava, powder snow, blindness/darkness) and must not globally disable fog. This source does not yet modify fog ranges or GPU buffer values.

## Safety decision

Neither feature is advertised as active. Their UI controls remain locked until the renderer implementation can be compiled against the exact target and tested in-game. The method mappings were checked against Yarn `1.21.11+build.1` documentation on 2026-11-27.
