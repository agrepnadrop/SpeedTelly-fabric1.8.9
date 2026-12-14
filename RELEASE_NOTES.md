# Speed Telly 1.7.18 — smooth singleplayer turn styles

Target: Minecraft 1.8.9 / OneClient 2.14.1 / Fabric Loader 0.20.1 / Ornithe Calamus Gen 2.

## Changes

- Rework the seven singleplayer-only time curves after the previous variation could create an excessive slowdown in the middle of a turn.
- New monotone cubic-Bezier curves keep time progression above a healthy minimum rate throughout the turn. No curve can create a near-stop or reverse direction.
- The profiles still vary the acceleration and deceleration emphasis, but camera movement remains continuous and fluid.
- One profile is selected once at the beginning of each jump and applied to all relevant camera and movement-prediction paths.
- The integrated-singleplayer gate remains mandatory; multiplayer uses the unchanged default curve and existing saved rhythm settings.
- Retain the 1–30 CPS ceiling (default 20), manual mouse takeover and saved controls.

## Validation

GitHub Actions performs a clean Java 25 Gradle build, remaps the runtime JAR and verifies required Fabric metadata, Mixin configuration, the server guard and control settings.

**Runtime caveat:** CI can verify compilation and packaging, but cannot launch the proprietary OneClient distribution. A live startup and in-game smoke test in OneClient 2.14.1 is still required.
