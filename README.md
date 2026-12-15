# TS6 Voice Overlay

[Laby Client](https://dev.labymod.net/pages/addon/) · TeamSpeak 6 · Version 1.0.0 · Fabio3323

See who is speaking in your TeamSpeak channel while playing Minecraft. The widget shows a green speaker ring, individual microphone, sound, local mute, away and recording indicators, plus optional channel and member counts.

![TS6 Voice Overlay preview with sample names](store/en_us/01-channel.png)

[![LabyAddon Build](https://github.com/Fabio3323-cmd/TS6-Voice-Overlay/actions/workflows/build.yml/badge.svg)](https://github.com/Fabio3323-cmd/TS6-Voice-Overlay/actions/workflows/build.yml)

## Quick start

1. Enable **Remote Apps** in the TeamSpeak 6 desktop client. The default local port is `5899`.
2. Install the release JAR in the Laby Client addons folder. Remove any older test build of TS6 Voice Panel from that folder first. Both names use the same widget ID and settings. Restart the client.
3. Accept the **TS6 Voice Overlay** pairing request in TeamSpeak.
4. Join a voice channel. Add **TS6 Voice Overlay** in the Laby Client widget editor and drag it into position.

On Windows the addons folder is `%APPDATA%\.minecraft\labymod-neo\addons`. The overlay uses the local desktop client and needs no server plugin. An independent community project by Fabio3323.

## Choose a layout

- **Floating names** are the default. Switch off individual name backgrounds to remove the remaining plates.
- **Panel background** groups everyone on one surface. Set the opacity and compact spacing in the addon settings.
- **Speakers first** prioritizes voices. If the member limit is reached, active speakers take priority even with the switch off.
- **Streamer mode** hides the channel title and ranks, pauses the Windows label reader and uses numbered aliases. The optional count includes hidden members. It only changes this HUD.
- **Ranks** on Windows are opt-in for new installations. Open the desired channel in TeamSpeak so its tree labels are available. The reader uses server and channel group IDs from Remote Apps to invalidate stale labels. If Windows cannot verify the TeamSpeak process or read its tree, optional custom labels can still be used. The first-server option limits custom labels to the first identifiable active server of the local connection. Reconnecting can change this server.

## Connection help

If no list appears, turn off **Hide when disconnected**, **Hide when alone** and **Only show speakers** while testing. Check the Remote Apps port on both sides. Toggle the addon off and on after changing the port or resolving a rejected authorization. If needed, remove the old pairing in TeamSpeak and accept a fresh request.

## Development

Built from the [official template](https://github.com/LabyMod/addon-template/tree/705093352751878326c0a0e663828842b9007f6b) using LabyGradle 0.11.0. Use a JDK 25 installation to build the full template. The addon targets Java 21.

```sh
./gradlew build
./gradlew createReleaseJar
```

On Windows use `gradlew.bat`. The release artifact is `build/libs/TS6-Voice-Overlay-release.jar`. The Java sources and JUnit tests live in `core/src`. The tests use synthetic channel data. There is no dependency on a running TeamSpeak client for building or testing.

The addon uses the version-independent Laby API. The Minecraft compatibility marker is `*`. A successful build alone does not establish runtime support on every game version.

## Distribution

[Privacy and permissions](PRIVACY.md) · [Changelog](CHANGELOG.md) · [Store listing](store/Listing.md) · [Release checklist](store/Einreichung.md)
