# Porting status — Speed Telly 1.7.13 to OneClient 1.8.9

## Target

- OneClient 2.14.1
- Minecraft 1.8.9
- Fabric Loader 0.20.1
- Microsoft JDK 25
- Calamus / Ornithe Gen 2
- OSL 0.27.0
- Sponge Mixin 0.8.7

## Port contents

- Retains the original gameplay implementation and shared movement algorithms.
- Retains the original menu, offset editor, preset system, artwork and resources.
- Adds the Fabric client entrypoint and input, tick, player-update and render adapters.
- Replaces Forge key registration and reflection helpers.
- Replaces the Forge CoreMod join transformer with Mixin-based connection guards.
- Retains the original server policy and its fail-closed behavior.

## Build investigation

The first CI build reached Java compilation but failed because Minecraft classes were not available under the configured Feather mappings. The source tree still uses the original Forge/MCP 1.8.9 class and method names, so Feather's named namespace is not the correct mapping set.

The Gradle configuration now uses the Ornithe-supported MCP mapping integration with:
- MCP channel: `stable`
- MCP build: `20`
- Minecraft: `1.8.9`
- Ploceus / Loom Remap: `1.17-SNAPSHOT`
- Gradle wrapper: `9.7.1`

A pull-request CI build is being used to validate this mapping correction. This is not yet a verified release: runtime Mixin targets, OneClient compatibility, menu behavior, keybinds, offsets, presets, movement modes and the join guard still require testing in the actual client.

## License and attribution

The project retains the upstream GPL-3.0-only license and original attribution notices.


The repository build workflow is now also present on `main`, allowing GitHub Actions to validate pull requests against the MCP mapping configuration.
