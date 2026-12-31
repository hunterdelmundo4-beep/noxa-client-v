# NOXA CLIENT

A small Fabric client-side starter for Minecraft Java Edition 26.3.

## Included
- NOXA HUD showing FPS and player coordinates
- Right Shift toggles the HUD
- GitHub Actions workflow that attempts to build the mod and uploads the JAR artifact

## Build
Requires Java 25 and Gradle. Run:

```bash
gradle build
```

The mod JAR will be placed in `build/libs/` if the build succeeds.

## GitHub upload
Upload the contents of this folder to the root of your GitHub repository. Keep the `.github`, `gradle`, and `src` folders.

## Note
This is a starter project, not a finished feature-rich client. The Minecraft/Fabric 26.3 dependency versions and APIs have not been verified by a successful build in this environment.
