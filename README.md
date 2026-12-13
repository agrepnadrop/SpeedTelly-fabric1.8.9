# Speed Telly — Fabric / Ornithe Gen 2 for Minecraft 1.8.9

A Fabric-side port of Speed Telly 1.7.13 targeting the Minecraft 1.8.9 runtime used by OneClient 2.14.1. The build targets Fabric Loader 0.20.1, Calamus Intermediary Gen 2, OSL 0.27.0, Mixin 0.8.7 and Java 25.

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

## Port details

- Original movement, placement, aiming, finish logic and configuration screens are retained.
- Forge bootstrap and event hooks are adapted to a Fabric client entrypoint and Mixins.
- Key bindings are registered through the Minecraft 1.8.9 key-binding array.
- Mapping-sensitive reflection for right-click and block-use detection has been removed. Block-use eligibility is determined by the JVM method signature, not MCP/SRG method names.
- The original four-host server policy is preserved. The protection Mixin implements the readiness marker and checks `GuiConnecting.connect(String, int)` at method entry, before the connector thread is started. A rejected connection is replaced with the normal disconnected screen. If the required Mixin fails to apply, the mod remains fail-closed and disables its features.

## Release validation

GitHub Actions builds the remapped JAR and checks the required Fabric metadata and protection Mixin are present. A headless CI build cannot prove that the mod starts inside the proprietary OneClient distribution, so a first live launch on OneClient 2.14.1 is still required before describing the release as runtime-certified.

## License and attribution

GPL-3.0-only. Original notices and attribution are included in the repository.
