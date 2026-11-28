# ZOYY NEBULA Premium v9

## Ambient Sound — first runtime implementation
- Added an original 10-second synthesized cosmic ambience asset (`ambient_cosmic.ogg`).
- Registered the sound event and added a Premium-gated toggle in Sound & Effects.
- Plays quietly only while a world/player is active and the game is not paused.
- Stops scheduling playback when the toggle is off, Optimization is disabled, the player leaves the world, or Premium is inactive.
- Uses a 10.5-second replay interval to avoid overlapping the 10-second clip.

## Remaining Premium work
- Custom Cosmic Sky: textures exist; world renderer integration remains pending.
- Fog Quality: renderer integration remains pending.

## Validation and limitations
- JSON syntax and ZIP integrity checked.
- Not compiled against Minecraft 1.21.11 in this environment; runtime API compatibility and sound playback must still be tested in-game.
- Ambient playback is periodic one-shot playback rather than a continuously looping positioned sound. It is intentionally non-positional and low volume.
