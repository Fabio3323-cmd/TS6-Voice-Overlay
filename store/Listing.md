# TS6 Voice Overlay

**Fabio3323** · 1.3.1 · `tsvoice`

## Deutsch

### Kurzbeschreibung

Wer spricht gerade im TeamSpeak? Sieh Namen, Ränge und Status direkt in Minecraft. Wähle zwischen einem Panel und frei schwebenden Namen.

### Beschreibung

„Ich bin am Portal!“ Ein grüner Ring zeigt dir sofort, wer das gerade gesagt hat. **TS6 Voice Overlay** blendet deinen aktuellen TeamSpeak-6-Channel in Minecraft ein. Du kannst im Spiel bleiben, während du siehst, wer mit dir im Channel ist und wer gerade spricht.

![Dein Channel im Spiel](de_de/01-channel.png)

**Dein Channel auf einen Blick**

- Erkenne an den Symbolen, wer sein Mikrofon oder seinen Ton ausgeschaltet hat, lokal stummgeschaltet oder abwesend ist. Eine von TeamSpeak gemeldete Aufnahme hat ein eigenes Symbol.
- Blende Channelname und Teilnehmerzahl unabhängig voneinander ein. Die Zahl zählt auch ausgeblendete Personen mit.
- Unter Windows kannst du sichtbare Ränge aus dem TeamSpeak-Channelbaum übernehmen. Dafür musst du keine IDs eintragen. Das Auslesen ist bei einer Neuinstallation ausgeschaltet und hängt von der TeamSpeak-Ansicht ab.

**So viel Platz, wie du brauchst**

Zieh das Widget an deine Lieblingsposition. Mit einem gemeinsamen Hintergrund bleibt die Liste auch vor hellem Himmel lesbar. Für frei schwebende Namen schaltest du „Gemeinsamer Hintergrund“ und „Einzelne Namensflächen“ aus.

![Freie Sicht](de_de/02-floating.png)

Im großen Channel kannst du Sprecher nach oben holen oder nur die zeigen, die gerade reden. Begrenze die Liste auf 1 bis 20 Personen, nutze kompakte Zeilen oder blende das Widget aus, wenn du allein bist.

**Für deinen Stream**

Der Streamer-Modus ersetzt Namen im Widget durch „Ich“ und nummerierte Personen. Channelname und Ränge verschwinden. Das Auslesen der Ränge pausiert. Andere Anzeigen wie der Minecraft-Chat bleiben unverändert.

![Streamer-Modus](de_de/03-streamer.png)

**In drei Schritten starten**

1. Aktiviere in der TeamSpeak-6-Desktop-App **Remote Apps**. Lass TeamSpeak und Minecraft auf demselben Rechner laufen.
2. Aktiviere das Addon und bestätige in TeamSpeak die Anfrage von **TS6 Voice Overlay**.
3. Betritt einen Sprachchannel und füge das Widget im LabyMod-Widget-Editor hinzu.

Die Verbindung läuft lokal über Port 5899 oder deinen eingestellten Port. Du brauchst kein Server-Plugin. Das Addon speichert den Kopplungsschlüssel lokal und hat keinen Zugriff auf dein Mikrofon.

Unabhängiges Community-Addon von Fabio3323.

### Versionshinweise 1.3.1

Neues Sprechblasen-Icon. Beim Wechsel auf einen noch nicht geladenen Server wartet die Anzeige auf dessen Teilnehmerliste. Das Widget berücksichtigt die Deaktivierung durch LabyMod auch im Editor. Bei einer überfüllten Ereigniswarteschlange wird die Verbindung neu aufgebaut.

## English

### Short description

See who’s talking in TeamSpeak 6 while you play Minecraft. Show names, ranks and status icons in a panel or let them float over the game.

### Description

“I’m at the portal!” A green ring tells you who said it. **TS6 Voice Overlay** shows your current TeamSpeak 6 channel in Minecraft, so you can follow the conversation without switching windows.

![Your channel in game](en_us/01-channel.png)

**Your channel at a glance**

- Spot muted microphones, disabled sound, local mutes and away status. A separate icon appears when TeamSpeak reports recording activity.
- Toggle the channel name and member count independently. The total includes hidden members.
- On Windows, opt in to show visible rank labels from the TeamSpeak channel tree without entering IDs. This is off on new installs and depends on which labels TeamSpeak displays.

**Make room for the game**

Drag the widget into place. A shared background keeps names readable against bright skies. For floating names, turn off both **Panel background** and **Individual name backgrounds**.

![Floating names](en_us/02-floating.png)

In a busy channel, put speakers first or show only people currently talking. Choose a limit of 1–20 members, use compact rows or hide the widget when you’re alone.

**Streaming?**

Streamer mode replaces names in this widget with “Me” and numbered aliases. It hides the channel name and ranks and pauses the Windows rank reader. Other overlays and Minecraft chat are unaffected.

![Streamer mode](en_us/03-streamer.png)

**Get started**

1. Enable **Remote Apps** in the TeamSpeak 6 desktop client. Run TeamSpeak and Minecraft on the same computer.
2. Enable the addon and approve the **TS6 Voice Overlay** request in TeamSpeak.
3. Join a voice channel and add the widget in the LabyMod widget editor.

The addon connects locally on port 5899 by default. It stores a pairing key on your computer and does not access your microphone. No server plugin is required.

An independent community addon by Fabio3323.

### Release notes 1.3.1

New speech bubble icon. When switching to a server that is still loading, the widget waits for the correct member list. The widget respects deactivation in the editor too. The connection now resets if the event queue fills up.
