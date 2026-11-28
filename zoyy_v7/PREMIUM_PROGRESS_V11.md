# ZOYY NEBULA Premium — v11: 1.21.11 renderer API verification

This pass resolves the exact public mapping targets for the two remaining visual features. It does not enable either feature or add speculative renderer injections.

## Verified Minecraft 1.21.11 Yarn targets

### Fog Quality
- Renderer class: `net.minecraft.client.render.fog.FogRenderer`.
- Public fog calculation: `applyFog(Camera camera, int viewDistance, RenderTickCounter renderTickCounter, float float2, ClientWorld clientWorld): Vector4f`.
- Public fog buffer access: `getFogBuffer(FogRenderer.FogType): GpuBufferSlice`.
- The class also contains a private `getCameraSubmersionType(Camera)` and private buffer-writing `applyFog(ByteBuffer, int, Vector4f, float, float, float, float, float, float)`.
- The private buffer writer controls multiple ranges (environmental, render-distance, sky, cloud). Changing these without respecting camera submersion and status-effect modifiers can break water/lava/powder-snow/blindness fog. No injection was added yet.

### Custom Cosmic Sky
- World render class: `net.minecraft.client.render.WorldRenderer`.
- Exact private hook: `renderSky(FrameGraphBuilder, Camera, GpuBufferSlice)`.
- Mixin selector: `Lnet/minecraft/client/render/WorldRenderer;renderSky(Lnet/minecraft/client/render/FrameGraphBuilder;Lnet/minecraft/client/render/Camera;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V`.
- The render pipeline uses the newer frame-graph/GPU-buffer architecture. A custom cube renderer must integrate with that frame graph and use correct GPU resource lifecycle; a legacy immediate-mode MatrixStack skybox is not an appropriate drop-in.
- The six texture assets exist, but no custom sky renderer was installed.

## Why both remain locked

The mapping docs establish method signatures, not a complete safe rendering implementation. The current project has no custom GPU pipeline/resource manager, no resource reload lifecycle for sky textures, and no runtime validation with other rendering mods. Fog adjustments must preserve special fog modifiers. Both controls therefore remain visibly locked rather than shipping a potentially broken renderer.

## Sources checked
- Yarn 1.21.11+build.1 `FogRenderer` Javadocs: https://maven.fabricmc.net/docs/yarn-1.21.11+build.1/net/minecraft/client/render/fog/FogRenderer.html
- Yarn 1.21.11+build.1 `WorldRenderer` Javadocs: https://maven.fabricmc.net/docs/yarn-1.21.11+build.1/net/minecraft/client/render/WorldRenderer.html

## Verification status
- Confirmed exact documented method signatures and mixin selector from Yarn Javadocs.
- No Java compile, Gradle build, or in-game runtime test performed.
- No renderer feature is marked implemented in this pass.
