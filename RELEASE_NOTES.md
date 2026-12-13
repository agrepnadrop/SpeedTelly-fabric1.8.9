# Speed Telly Fabric / Ornithe Gen 2 — v1.7.13 prerelease

Target: Minecraft 1.8.9 / OneClient 2.14.1 / Fabric Loader 0.20.1 / Calamus Gen 2.

## Port fixes in this release candidate

- Reworked the server-join guard to intercept `GuiConnecting.connect(String, int)` before its asynchronous connector thread starts. Rejected destinations are replaced by the standard disconnected screen.
- Removed the previous marker-only guard so readiness cannot be reported without the functional connection hook.
- Replaced mapping-specific reflective block-use lookup with JVM-signature inspection, preserving block eligibility behavior across MCP and intermediary namespaces.
- Retained the earlier OneClient input compatibility and GUI accessor fixes.

## Validation

The release workflow performs a clean Java 25 Gradle build and checks the contents of the remapped runtime JAR. A real OneClient launch and in-game smoke test are not available in GitHub Actions, so this is marked as a prerelease pending that final client-side validation.


Release workflow registration complete: the release job is now available from the default branch and will run on this release branch update.
