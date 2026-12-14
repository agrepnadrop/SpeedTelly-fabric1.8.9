# Speed Telly 1.7.15 — Singleplayer turn styles

Target: Minecraft 1.8.9 / OneClient 2.14.1 / Fabric Loader 0.20.1 / Ornithe Calamus Gen 2.

## Changes

- Removed the Turn Curve slider from the Camera & CPS page.
- Added seven lightweight preset turn-easing styles. In an integrated singleplayer world, a style is selected once at the start of each jump and reused for that jump's camera interpolation and movement prediction.
- The randomized selection is explicitly disabled on multiplayer servers; multiplayer uses the existing turn profile unchanged.
- The variation uses the existing TurnPath rhythm function, which preserves the path's endpoints. No random values are generated in the render/frame loop.
- The assisted-click ceiling and manual mouse takeover from 1.7.14 remain available.

## Validation

GitHub Actions performs a clean Java 25 Gradle build, remaps the runtime JAR, and verifies Fabric metadata, Mixin configuration, the server guard and control-settings class.

**Runtime caveat:** CI can verify compilation and packaging, but cannot launch the proprietary OneClient distribution. A live startup and in-game smoke test in OneClient 2.14.1 is still required.


The settings screen no longer contains the Turn Curve slider; the CPS slider and singleplayer turn-style switch remain. The startup log identifies this build as 1.7.15.
