# Minecraft Menu 1.21.11

A small client-side Fabric mod that refreshes the vanilla Minecraft Java title screen.

## Features
- Uses the supplied Minecraft countryside sunrise screenshot as the full-screen title background.
- Keeps the vanilla Minecraft logo and standard Singleplayer / Multiplayer / Options controls.
- Hides the Minecraft Realms title-screen button.
- Changes the Quit button label to **«Хочешь ливнуть?»** while keeping its vanilla quit action.
- Restricts the vanilla language picker to **Русский** and **English**.

The title background image is bundled locally in the mod, so no network connection is needed while playing. The mod does not replace Minecraft assets or distribute game files. It changes only the client title-screen presentation.

## Compatibility
- Minecraft Java Edition 1.21.11
- Fabric Loader 0.19.3 or newer
- Fabric API 0.141.7+1.21.11
- Java 21

## Build
GitHub Actions builds the installable mod automatically on every push to `main`.

To build locally with Gradle 9.2.1:
```bash
gradle clean build --no-daemon
```

The remapped installable JAR is created in `build/libs/` (excluding `-dev` and `-sources` JARs).

## Install
1. Install Fabric Loader for Minecraft 1.21.11.
2. Install Fabric API for Minecraft 1.21.11.
3. Put the downloaded `MinecraftMenu-1.0.0.jar` into the instance's `mods` folder.
4. Start the Fabric profile.

## Notes
This is an independent community mod and is not affiliated with Mojang or Microsoft. The Minecraft logo and vanilla game UI remain Minecraft assets.
