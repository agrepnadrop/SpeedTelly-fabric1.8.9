# Speed Telly 1.7.17 — much stronger singleplayer turn styles

Target: Minecraft 1.8.9 / OneClient 2.14.1 / Fabric Loader 0.20.1 / Ornithe Calamus Gen 2.

## Changes

- Replace barely noticeable per-jump turn variation with seven strongly distinct, monotonic time-curves.
- Profiles include slow-start / fast-middle S-curves, early fast turns, and pronounced mid-turn slowdowns followed by a second burst.
- One profile is selected once at the beginning of each jump and applied consistently to all camera sweep paths and movement-prediction paths.
- Curves preserve the turn midpoint, endpoints and duration. No random values are generated per rendered frame.
- The randomized profiles are enabled only in integrated singleplayer; multiplayer uses the unchanged default curve and existing saved rhythm settings.
- Retain the 1–30 CPS ceiling (default 20), manual mouse takeover and saved controls.

## Validation

GitHub Actions performs a clean Java 25 Gradle build, remaps the runtime JAR and verifies required Fabric metadata, Mixin configuration, the server guard and control settings.

**Runtime caveat:** CI can verify compilation and packaging, but cannot launch the proprietary OneClient distribution. A live startup and in-game smoke test in OneClient 2.14.1 is still required.
