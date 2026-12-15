# Changes

## 1.3.1

- Rename the addon to TS6 Voice Overlay. Existing widget settings and pairing keys are retained.
- Use the blue speech bubble and headset icon in the widget picker and store.
- Wait for a newly selected connection before displaying participants.
- Hide the widget when the addon is deactivated, including in the editor.
- Reset the connection on event queue overflow to avoid stale updates.

## 1.3.0

- Show the channel name in either layout with one switch. The old floating-only toggle is retired. The existing channel setting now applies to both layouts.
- Add an optional total count, compact spacing and adjustable background opacity.
- Put speakers first, filter away members, hide the widget when alone and set the member limit between 1 and 20.
- Add streamer mode with numbered aliases. Pause automatic rank reading in this mode.
- Remove the baked-in server identifier and group assignments. Previously saved custom labels remain available. New installations can opt into Windows rank reading.
- Keep the selected channel separate from other connected servers. Clear stale speech state on channel moves and handle partial updates.
- Handle invalid ports, rejected pairings and quick disconnects. Refresh rank labels without rebuilding the HUD on every frame.
- Localize the settings and HUD in English and German.

## 1.2.0

Floating layout, speaker ring and experimental Windows rank detection.

## 1.1.0

Status icons, optional group badges and corrected positioning.

## 1.0.0

Initial voice channel HUD with TeamSpeak Remote Apps support.
