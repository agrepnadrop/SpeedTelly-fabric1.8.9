# Speed Telly — Fabric / Ornithe Gen 2 for Minecraft 1.8.9

Speed Telly 1.7.17 is a Fabric-side port targeting the Minecraft 1.8.9 runtime used by OneClient 2.14.1. The build targets Fabric Loader 0.20.1, Calamus Intermediary Gen 2, OSL 0.27.0, Mixin 0.8.7 and Java 25.

## Build

Requirements: JDK 25 and internet access for the Gradle wrapper and dependency resolution.

On Windows, run:

```bat
build.bat
```

Or:

```bat
gradlew.bat clean build
```

Install the remapped runtime JAR from `build/libs/`. Do not install the sources JAR or a `-dev` JAR.

## Installation

Copy the remapped `.jar` into the OneClient 1.8.9 instance's `mods` folder. Remove older Speed Telly builds first, then fully restart OneClient.

## Port and control settings

- Original movement, placement, aiming, finish logic and configuration screens are retained.
- Forge bootstrap and event hooks are adapted to a Fabric client entrypoint and Mixins.
- Key bindings are registered through the Minecraft 1.8.9 key-binding array.
- Mapping-sensitive reflection for right-click and block-use detection has been removed. Block-use eligibility is determined by the JVM method signature, not MCP/SRG method names.
- The original four-host server policy is preserved. The protection Mixin checks `GuiConnecting.connect(String, int)` before the connector thread starts. A rejected connection is replaced by the normal disconnected screen. If the required Mixin fails to apply, the mod remains fail-closed and disables its features.
- The **Camera & CPS** page includes **Singleplayer turn styles**. When enabled (default), one of seven strongly distinct time-curves is selected once at the start of each jump in an integrated singleplayer world: slow-to-fast S-curves, fast opening turns, and profiles with a pronounced mid-turn pause followed by a second burst. The same curve is applied to camera interpolation and movement prediction, while preserving the jump midpoint, endpoints and duration. It is not recalculated per frame and is disabled on multiplayer servers.
- The assisted-click CPS control is a fixed rolling one-second ceiling from 1 to 30 CPS (default 20). It does not randomize click timing; physical clicks are unchanged.
- Optional **Manual mouse takeover** lets a mouse movement cancel the current assisted segment and return camera and movement control to the player. It is off by default.
- These settings are stored separately in `config/speed-telly-controls.properties`, leaving saved movement presets untouched.

Open the Speed Telly screen with the existing menu key, then select **Camera & CPS**.

## Release validation

GitHub Actions performs a clean Java 25 build, remaps the runtime JAR and checks required Fabric metadata, Mixin configuration, the connection guard and the new control settings class. A headless CI build cannot prove that the mod starts inside the proprietary OneClient distribution, so a live launch and in-game smoke test on OneClient 2.14.1 is still required before describing the release as runtime-certified.

## License and attribution

GPL-3.0-only. Original notices and attribution are included in the repository.
