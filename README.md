# Freundeskreis – ULGU Software

LabyMod 4 addon by **Priester_Horst** (ULGU Software) for Minecraft 1.21 and newer.

## Features
- **Profile card** – name, nickname, age, birthday, country, state and a "mob identity", shown as a wooden card (wood type selectable)
- **Sticker book** – give every player one sticker, collect stickers in an album
- **Notebook shelf** – one notebook per LabyMod friend with notes you can drag to the trash
- **Friendship coins** – a coin next to a friend's name that changes with the length of the friendship
- **Birthday calendar** – birthday reminders, a cake next to the name on the birthday and a HUD widget "Next birthday"
- **Name tag colours** – colour your name tag (opt-in sharing with other addon users) and buy colour effects in the Grotto Shop
- **Vanish** – hide any player just for yourself (mouse-wheel entry or `/fk`), bring them back from the "Scroll of the Banished"; done purely through LabyMod render events
- **Diary** – a private leather-bound diary with one entry per day (several pages), optional reminder on server join, selectable cover (three leathers or a white book you dye yourself); can be shared read-only with a code
- **Lyrics** – shows the lyrics of the song playing on your PC (e.g. Spotify) live in game: lyrics widget, listening-stats widget, big 3D text in the world and a cinematic camera mode; on/off and the widgets under `/fk` → Lyrics, details in the settings
- **Blockmatch** – a questionnaire of 100 questions (values, humour, play style); afterwards the addon shows which players on the server with the addon answered most like you. It is about friendship, only a percentage is shown, and taking part can be switched off
- **Wheel of fortune** – spin once a day for 1 to 10 Holy Coins (an addon-only currency that cannot be bought); they unlock background woods and pay for the Grotto Shop with four random mob stickers
- `/fk` quick menu, keybinds and mouse-wheel entries for everything

## How data is exchanged
Only through LabyConnect broadcasts (`sendBroadcastPayload`). There is no own server; nothing is posted in any chat.
Lyrics: the current song is read locally from the Windows media controls (a small PowerShell script, only while Lyrics are switched on), and the matching lyrics are fetched from the public LRCLIB service (lrclib.net) by artist and title.
Everything can be turned off in the addon settings.

## Building
```
./gradlew build createReleaseJar
```
The addon jar is written to `build/libs/`.

## Credits

Blockmatch music: "Slow S*x (Sexy music Nights)" by arose-xoo, from Pixabay (Pixabay Content License), https://pixabay.com/de/music/schlägt-slow-sx-sexy-music-nights-312276/
Pixel font for notes: [Monocraft](https://github.com/IdreesInc/Monocraft) by Idrees Hassan, SIL Open Font License 1.1 (see `core/src/main/resources/assets/fkreis/textures/font/MONOCRAFT-LICENSE.txt`).
