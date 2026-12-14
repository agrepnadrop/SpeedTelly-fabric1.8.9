# Speed Telly 1.7.14 — Camera & CPS controls

Target: Minecraft 1.8.9 / OneClient 2.14.1 / Fabric Loader 0.20.1 / Ornithe Calamus Gen 2.

## Added

- **Turn Curve**: a deterministic adjustment to the internal timing of the existing Speed and Flat camera paths. The default value 50 is neutral. It preserves the planned end angle and scheduled placement contact deadlines.
- **Manual Mouse Takeover**: optional handoff to the player's own camera and movement input when the mouse is moved during an assisted segment. Off by default.
- **Assisted CPS cap**: a fixed rolling one-second ceiling from 1 to 20 synthetic Use events per second, default 20. This does not randomize click timing, and physical mouse clicks are not intercepted by the cap.

The controls are available on the Speed Telly **Camera & CPS** settings page and persist separately in `config/speed-telly-controls.properties`, leaving existing movement presets intact.

## Preserved

Original Speed/Flat movement and placement planning, the current server-join protection, OneClient 1.8.9 compatibility fixes and existing presets.

## Validation

GitHub Actions completed a clean Java 25 Gradle build, produced the remapped runtime JAR, and verified the Fabric metadata, Mixin configuration, functional server guard and new controls class. The assisted late-click follow-up also passes through the same rolling CPS ceiling. The generated refmap includes the Gen 2 mapping for `GuiConnecting.connect(String, int)`.

**Runtime caveat:** the build has not been launched inside the proprietary OneClient distribution from CI. This remains a prerelease pending a live OneClient 2.14.1 startup and in-game smoke test.
