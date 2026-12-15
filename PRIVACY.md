# Data and permissions

TS6 Voice Overlay 1.0.0 by Fabio3323

## Local connection

The addon opens a WebSocket to the IPv4 loopback address `127.0.0.1` on the configured TeamSpeak Remote Apps port. The default is 5899. It bypasses HTTP proxies. No external API, analytics or advertising service is configured. The addon identifies itself to TeamSpeak and presents the local pairing key when available.

TeamSpeak can supply a snapshot of more than one server and channel. The addon keeps a working roster in memory to handle channel moves and server switches. It uses membership, channel names, display names, server and client identifiers, group numbers, voice activity and status flags. Only the current voice channel is displayed. The addon does not request microphone access or capture audio. The recording icon reflects a TeamSpeak status.

## Local files

Laby Client saves display preferences and any custom group labels in the addon configuration. The pairing credential is a separate local text file. It is not encrypted by the addon. Do not share it or include it in support archives.

- Windows — `%LOCALAPPDATA%\TS6VoicePanel\remote-<port>.key`
- Without LOCALAPPDATA — `~/.config/TS6VoicePanel/remote-<port>.key`

Disable the addon to stop its connection. To remove an authorization, revoke the app in TeamSpeak and delete its local key with the game closed. Changing ports creates a separate pairing. The addon does not write channel histories, chat messages or roster logs.

## Optional Windows ranks

The Windows reader uses JNA and Microsoft UI Automation to read list-item labels from the TeamSpeak window and match visible prefix or suffix text to current channel members. It runs on a separate thread, never types, clicks or takes screenshots, and keeps matches in memory. Minimized windows, hidden ranks, unverified processes and UI changes can prevent a match. Remote Apps group IDs alone cannot supply every rank name.

The addon associates labels with a server, channel ID, session alias, nickname and group IDs. A missing label expires individually after about 90 seconds. Duplicate nicknames in the same channel are skipped. No labels are shared between users or written to disk by the reader.

New installations start with the reader off. Existing users retain their saved preference. Switch off **Read ranks from TeamSpeak** to disable it. Streamer mode also pauses the reader. Streamer mode changes the widget display only. The local roster connection continues.

## Laby permissions

- `external_servers_access` and `external_servers_get` cover the local WebSocket exchange.
- `file_system` covers the pairing key. Preferences use the Laby Client configuration system.

The addon does not upload data to the author. Other software, including a screen recording or a livestream of Minecraft, may show the content of your HUD.
