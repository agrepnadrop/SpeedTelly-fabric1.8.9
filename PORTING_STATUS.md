# Porting status — Speed Telly 1.7.13 to OneClient 1.8.9

## Target confirmed from the supplied OneClient launch log

- OneClient 2.14.1 release
- Minecraft 1.8.9
- Fabric Loader 0.20.1
- Microsoft JDK 25.0.5.1
- `calamus-intermediary-gen2:1.8.9`
- OSL 0.27.0
- Sponge Mixin 0.8.7

The OneClient project page describes the 1.8.9 OneClient bundle as using Ornithe and Java 25. The runtime reports Fabric Loader because the client uses the Fabric Loader launch environment; for 1.8.9 sources, use the Ornithe/Calamus Gen 2 toolchain.

## Ported source files

- Copied the Forge 1.8.9 gameplay implementation and shared core algorithms.
- Preserved the original custom screens, offset editor, preset system, artwork and resources.
- Added a Fabric client entrypoint with tick, player-update, render-frame and keyboard adapters.
- Added Mixin integration for Minecraft lifecycle, keyboard/tick, player update, renderer and controls screen.
- Replaced Forge key registration and reflection helpers.
- Replaced the Forge CoreMod join transformer with constructor-time Mixin injections for both `GuiConnecting` overloads and a screen replacement hook.
- Kept `ServerPolicy.java` byte-for-byte identical to the Forge 1.8.9 source. It continues to deny the four exact domains configured by the original author and fail closed if the guard marker is absent.

## Still requires external verification

- Run `gradlew.bat clean build` on a machine with JDK 25 and network access.
- Confirm Mixin AP resolves both `GuiConnecting` constructor descriptors under Feather Gen 2.
- Confirm Mixin injections into `Minecraft.startGame`, `Minecraft.runTick`, `Minecraft.displayGuiScreen`, `EntityPlayerSP.onUpdate`, `EntityRenderer.updateCameraAndRender` and `GuiControls` resolve at runtime.
- Test opening the original menu from Controls, all original keybinds, offsets, presets, movement/placement modes, and the server join guard.
- Verify no conflicts with OneClient's existing mods, particularly `forgecompat`, `bridgetap`, and other movement/input mods.

## Build environment limitation

A build was attempted here with the included Gradle wrapper. It stopped before project configuration because the sandbox could not resolve `services.gradle.org` (`UnknownHostException`). This is an environment/network blocker, not a compiler result. No installable release JAR has been produced or validated in this session.


## Build fix (Ploceus plugin resolution)

The initial build script searched the Ornithe releases Maven repository but omitted the Ornithe snapshots repository. Since this project declares Ploceus `1.18-SNAPSHOT`, Gradle could not find the plugin marker. `settings.gradle` now includes `https://maven.ornithemc.net/snapshots` under `pluginManagement.repositories`; the project repositories also include the same snapshots endpoint. This fixes the repository configuration for the reported `ploceus:1.18-SNAPSHOT` resolution error. It does not by itself certify that Java sources compile or that the mod runs in OneClient.
