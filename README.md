# Speed Telly — Fabric/Ornithe Gen 2 port for Minecraft 1.8.9

This project ports the original `forge-1.8.9` implementation of Speed Telly 1.7.13 to the Fabric Loader runtime used by OneClient. The supplied OneClient log identifies Fabric Loader 0.20.1, Calamus Intermediary Gen 2, OSL 0.27.0, Mixin 0.8.7 and Java 25.0.5. The project is therefore built with Ploceus + Feather mappings (Gen 2), not Yarn mappings for modern Fabric.

## Build

Requirements: JDK 25 and internet access for the Gradle wrapper and dependency resolution.

On Windows, open CMD in this directory and run:

```bat
build.bat
```

Or run manually:

```bat
gradlew.bat clean build
```

The installable remapped mod is produced by Loom in `build/libs/` (use the non-`-dev` jar if both dev and remapped artifacts are shown). Do not install the sources jar or a `-dev` jar.

## Installation

Copy the remapped `.jar` to the OneClient cluster's `mods` folder and fully restart the client. Keep only one Speed Telly build installed at a time.

## Important status

This is a porting workspace, not a verified release yet. The code has not been compiled or run against a local OneClient installation in this environment because Gradle and dependency hosts are not reachable from the build sandbox. In particular, first runtime validation must confirm that all Mixin injection points resolve with the exact Feather Gen 2 mappings used by OneClient. Do not treat this workspace as a tested release until `gradlew.bat clean build` succeeds and the client starts without Mixin errors.

## Preserved project elements

- Original Forge 1.8.9 movement, placement, aiming and finish logic.
- Original `SpeedTellyScreen`, `OffsetScreen`, `OffsetEditor` and preset UI.
- GPL-3.0-only licensing, original notices and attribution.
- The original four-host server policy and its fail-closed integrity check.

## Technical adaptation

- Forge mod/event bootstrap replaced with a Fabric client entrypoint and Mixin callbacks.
- Forge `ClientRegistry` key registration replaced with vanilla 1.8.9 key array registration and `KeyBinding.resetKeyBindingArrayAndHash()`.
- Forge `ReflectionHelper` replaced with a small named/SRG method resolver.
- The old CoreMod constructor transformer was reimplemented as Mixin injections into both `GuiConnecting` constructors. The screen replacement is handled from `Minecraft.displayGuiScreen`, preserving the original constructor-time deny behavior.


## Build repository note

The Gradle plugin repository configuration includes both Ornithe Releases and Ornithe Snapshots. Ploceus is configured as `1.18-SNAPSHOT`; Gradle must search the snapshots repository to resolve that plugin marker.
