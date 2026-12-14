# Speed Telly 1.7.16 — CPS ceiling up to 30

Target: Minecraft 1.8.9 / OneClient 2.14.1 / Fabric Loader 0.20.1 / Ornithe Calamus Gen 2.

## Changes

- Increase the assisted-click CPS setting range from 1–20 to 1–30 CPS. Default remains 20.
- Extend the settings slider and saved-value validation to 30.
- Expand the rolling one-second synthetic-click counter to hold 30 events, so the new maximum is enforced correctly.
- Existing singleplayer turn-style selector, multiplayer turn behavior and manual mouse takeover remain unchanged.
- Physical mouse clicks remain vanilla-controlled; the setting is a fixed ceiling, not randomized click timing.

## Validation

GitHub Actions performs a clean Java 25 Gradle build, remaps the runtime JAR, and checks Fabric metadata, Mixin configuration, the server guard and control-settings class.

**Runtime caveat:** CI can verify compilation and packaging, but cannot launch the proprietary OneClient distribution. A live startup and in-game smoke test in OneClient 2.14.1 is still required.
