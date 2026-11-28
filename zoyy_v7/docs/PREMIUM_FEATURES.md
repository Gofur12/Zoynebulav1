# ZOYY NEBULA Premium feature entitlement map

All Premium features use `PremiumFeature` identifiers and `PremiumAccess.isUnlocked(feature)`.
The check must be performed at the actual point where a feature is applied, not only when drawing its menu row.

| Identifier | Feature | Implementation status in this base |
|---|---|---|
| CUSTOM_COSMIC_SKY | Custom Cosmic Sky | Planned: in-world render hook not wired |
| ENTITY_CULLING | Entity Culling | Planned |
| BLOCK_ENTITY_CULLING | Block Entity Culling | Planned |
| PARTICLE_REDUCTION | Particle Reduction | Planned |
| ANIMATION_OPTIMIZATION | Animation Optimization | Planned |
| CHUNK_RENDERING | Chunk Rendering Optimization | Planned |
| DYNAMIC_FPS | Dynamic FPS | Planned |
| AMBIENT_SOUND | Ambient Sound | Planned: no ambient audio asset |
| FOG_QUALITY | Fog Quality | Planned: no fog control implementation |
| ANIMATION_QUALITY | Animation Quality | Planned |
| VISUAL_EFFECTS | Visual Effects | Planned |

A valid online license currently grants the Premium entitlement as a whole. Feature-specific checks
are centralized here so later implementations cannot accidentally bypass the license check.
Do not use the menu's visual lock as the only enforcement mechanism.


## v5 implementation update

- **Particle Reduction:** wired to Minecraft's `ParticlesMode.MINIMAL` option. When enabled with an active Premium license and the master optimization switch on, the module stores the current particle mode and switches to Minimal. It restores the stored mode when disabled, when optimization is disabled, when Premium validation no longer grants access, or on client shutdown. This is a vanilla particle-quality reduction, not a custom per-particle spawn filter; it cannot reduce below Minecraft's Minimal mode.
- The Performance page exposes the toggle only when Premium access is active; otherwise it displays a locked row.
- Runtime compilation and in-game testing are still required.
