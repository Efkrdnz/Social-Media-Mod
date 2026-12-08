# BlockPhone + BlockSocial

A pixel-art phone for Minecraft (Fabric 1.21.1), and a social media add-on for it.

- **BlockPhone** (`phone/`): camera, gallery, notes, maps with a coordinate saver, a real browser and an in-game web. Other mods can add apps.
- **BlockTech** (`tech/`): hardware for the phone. Security cameras you watch live and turn from your phone, with motion alerts; printers that print your photos as maps and posters; and the MinePro action camera, for filming yourself or strapping to your pets.
- **Spy Tech** (`spy/`): hacker tools on top of BlockTech. The **GhostNet** app and a GhostNet Chip let you bug other players' phones, see through their eyes, ring and track them, hijack and jam security cameras, tap pet MinePros and make printers print junk, or make any of them self-destruct. A Firewall Chip, a phone scan and firewall mini-games protect you. A Satellite Uplink calls in satellite strikes that blow craters in the map.
- **BlockSocial** (`social/`): Blockgram (share photos, like, comment), Messages (chat with players of your world) and BlockWeb (make little websites). Everything is saved in the world, no outside service.

Status: early development. Working: the phone item, home screen, app API, **Camera** (photos and videos with sound, zoom, filters, selfie), **Gallery** (photos, videos and screenshots, viewer, video player, photo details), the **phone in hand** with a live screen and a minimap, **Maps** with saved places, **Notes**, **Settings** (wallpapers, notifications), the **App Store**, **Browser** (the real web, with the MCEF mod), **Blockgram**, **Messages** and **BlockWeb**. Want to make your own apps? See [docs/ADDONS.md](docs/ADDONS.md). See [docs/DESIGN.md](docs/DESIGN.md) for the plan.

## Phone in hand

Hold the phone and it is up in front of you with a live screen. It stays steady while you walk (no view bobbing or sway for the hand holding it).

| Key | Action |
|---|---|
| Right-click | Open the big phone (mouse controls) |
| Arrow keys | Move around the phone in hand |
| Enter | Open the selected app (hold to pick it up and move it) |
| Backspace | Back |

Open **Maps** in hand for a live minimap (↑/↓ to zoom) that stays on screen while you walk. On the big phone, **Maps** is a full map of everywhere you have explored (remembered between sessions): drag to look around, scroll to zoom, the target button follows you again. **+** saves where you stand (name and pin colour) and the list button shows your saved places with distance and direction; tap one to see it on the map.

## Camera controls

| Key | Action |
|---|---|
| Left or right click | Take a photo, or start and stop filming |
| Mouse wheel | Zoom |
| B | Photo → video upright (9:16) → video sideways (16:9) → photo |
| M | Video sound: game + mic → game → mic → off |
| H | Flash: auto → on → off |
| R | Selfie on/off (arm held out, GTA style; turn your head to move the phone around you) |
| V | Next filter |
| G | Open the Gallery |
| Esc | Back to the phone |

All keys can be changed under *Options → Controls → Key Binds → BlockPhone*. Photos are saved in `.minecraft/blockphone/photos/`, with their details (time, place, biome, seed, ...) in a JSON file next to each. Coordinates and seed are private by default when posting.

**Flash**: with the flash on, a photo lights up the world for a moment (a real light, the same as the flashlight's), and the picture is taken once the light is there. In video mode the light stays on while you film. **Auto** (the default) fires only when it is dark where you stand. The badge at the top right shows the setting; it is yellow when the flash will fire. Like the flashlight, it needs BlockPhone on the server.

### Videos

Press **B** for video mode. The parts of the screen the video leaves out are shaded: upright 9:16 is the shape for Reels, TikTok and Shorts; press B again for sideways 16:9. Click to start filming and again to stop (up to 3 minutes); a red timer shows while it films. The picture is the game without the viewfinder or your hand, at 30 frames a second, up to 720p (smaller if your game window is). Filters and selfie mode work too. It records the game's sounds and your microphone; **M** switches between game + mic, game only, mic only and no sound. Game sounds are recorded the way you hear them, with your volume sliders: BlockPhone copies every playing sound onto a silent second OpenAL mix that only the recorder listens to, so nothing extra is downloaded and nothing plays twice.

Videos are saved as MP4 (H.264 with AAC sound) in `.minecraft/blockphone/videos/`, with a picture and the same details as a photo next to each. They play in the Gallery's **Videos** tab, with sound: click the picture or press Space to pause, click the bar to jump, F for full screen.

Making videos uses **FFmpeg**. The first time you pick video mode, BlockPhone looks for FFmpeg on your computer, and if there is none it downloads it (25 to 35 MB, once, like MCEF downloads Chromium) into `.minecraft/blockphone/ffmpeg/`. The download is the FFmpeg build JavaCPP publishes on Maven Central, checked against a fixed checksum; it includes the x264 encoder (GPL). To use your own FFmpeg instead, start the game with `-Dblockphone.ffmpeg=/path/to/ffmpeg`. On macOS, the game (Java) needs permission to use the microphone (System Settings > Privacy & Security > Microphone); without it the video has no sound.

## Your phone

- **Wallpaper**: Settings > Wallpaper. Pick a built-in picture, a colour, or one of your own photos or screenshots. Resource packs and mods can add more pictures.
- **Home screen**: drag icons to move them on the big phone. On the phone in hand, hold **Enter** on an app to pick it up, move it with the arrow keys, and press Enter or Backspace to put it down. The **App Store** lists every app your installed mods add; **Get** puts one on your home screen and **Remove** takes it off. Settings and the App Store always stay.
- **Notes**: tap **+** to write; the first line is the title. Notes save as you type and are kept on your computer (`blockphone/notes.json`), so they are the same in every world. In a note, the pin keeps it at the top, the book icon turns it into a written book in your inventory (costs one book in survival), and the bin deletes it (tap twice). On the phone in hand, Notes lists your notes; Enter reads one, Up and Down scroll.
- **Flashlight**: tap the switch (or press Enter on the phone in hand). It lights up the spot you look at, up to 32 blocks away, and the space around you, using vanilla's invisible light blocks. The server places them only in air or still water, moves them as you move, and takes them all away when you turn it off, drop the phone, change worlds or log out. So nothing is left behind, and it needs BlockPhone on the server (single player and LAN always have it). A small torch in the status bar shows it is on. The server also saves where its lights are, so if it crashes with a flashlight on, the lights left behind are removed the next time their part of the world loads. Server owners can turn phone lights off with `/gamerule blockphoneLights false`.
- **Paint**: start a blank canvas (tall, wide or square) or **Draw on a photo** from the Gallery (also the **Edit** button when viewing a photo). Pen, eraser, fill and colour picker, 7 brush sizes and 16 colours. Left click paints, right click erases, the mouse wheel zooms, middle drag moves around, **F** or **Big** fills the whole game window, Ctrl+Z undoes. On a photo, the eraser brings back the original. **Save** adds a new photo to the Gallery and keeps the original, so a painting can be posted like any photo.
- **Games**: Snake, Brick Breaker and Stack, with your best scores kept (`blockphone/games.json`). Space or a click starts, P pauses; arrows or WASD steer, and in Brick Breaker the mouse moves the paddle too.
- **Notifications**: Settings > Notifications turns pop-ups off per app, or all at once with Do Not Disturb.

## Blockgram and Messages

Open **Blockgram** on the phone and tap **+** to post a photo from your Gallery. Write a caption and tick the photo details to share; coordinates and seed start unticked. Tap the heart to like, the bubble to comment, **i** to see shared details. Tap a name to see that player's profile and follow them; the **Following** tab shows only posts from people you follow. The person icon opens your own profile, where you can write a bio.

Open **Messages** and tap **+** to write to anyone who has joined the world, online or not. New messages pop up as a notification and show as a badge on the app icon.

Posts and messages are stored in the world (`<world>/data/blocksocial.dat` and `<world>/blocksocial/images/`), so the server needs BlockSocial too. Works in single player, LAN and on servers.

## Browser

The **Browser** is a real web browser (Chromium) on your phone. It needs the **MCEF** mod (on Modrinth and CurseForge) installed next to BlockPhone; without it the app says what to install. The first time the game starts with MCEF, it downloads Chromium (about 100 MB).

Type in the bar at the top to search (Google by default; DuckDuckGo and Bing in the app's settings) or to go to an address. Click and type in pages as on a computer; scroll with the mouse wheel. The top bar has back, forward, reload, bookmark, the start page and back to the phone; the start page shows shortcuts, bookmarks and recent pages. Sites get their phone versions and are zoomed to fit; that can be turned off in settings, where you can also clear history and sign out of all sites.

Pages are drawn **sharp**: at about 2.5 pixels per CSS pixel, like a phone's screen, then scaled down to fit. Sites see that pixel ratio and choose their images and video quality to match, so Instagram Reels, Shorts and other videos play in their better quality instead of the low one a small window would get. It costs more drawing at big window sizes (pages are capped at about 4 megapixels); turn off *Sharp pages* in the Browser's settings if the Browser feels slow.

Opening the Browser zooms the phone up until it fills your screen. Each tab is held **upright** (tall: a phone-shaped page down the middle of your screen, so sites use their phone layout and Instagram Reels, TikTok and YouTube Shorts fit) or **sideways** (wide: the whole screen, for videos); the rotate button turns it, and the phone turns with it. Upright, the address is at the top and the buttons at the bottom, as on a phone; sideways, they are all in the top bar. Close it with Escape or the phone button.

**Tabs**: the box with a number shows all your tabs with live previews. Tap one to switch, **x** to close it, **New tab** for another (up to 8). Links that open a new window open in a new tab. Videos in a tab you leave are paused.

**Posting your videos and photos**: when a site asks you to choose a file (Instagram's or TikTok's upload button, say), your Gallery opens instead of the computer's file window. Tap a video or photo and the site gets it; close the Gallery to cancel. Instagram and TikTok only let you upload videos on their computer sites, so tap the **monitor** button first: it asks sites for their computer version (with a desktop browser's User-Agent) and turns the tab sideways to make room. Tap it again for the phone version. Each tab remembers its choice.

**Post straight from the Gallery**: open a photo or video and tap **Post**, then the site: **Insta** or **TikTok** for videos, **Insta** for photos. The Browser opens that site in a new tab, already on its computer version, with the file ready: sign in if you need to, start a new post (on Instagram: Create, then *Select from computer*; on TikTok: *Select video*) and the file is added without the picker. If the site's upload button does not take that kind of file, the picker opens as usual. A strip along the bottom of the page says what to do; its **x** drops the file, and it is also dropped after 20 minutes. You still write the caption and press Share on the site yourself.

Pages keep running when you close the Browser: the current tab plays on in the phone in your hand, held upright or sideways like the tab, so you can watch or scroll Reels while you walk around. Putting the Browser away does not pause them: sites such as Instagram stop videos when their window is hidden or loses focus, so pages are always told they are on screen and focused, and whatever was playing when you closed the Browser carries on. In hand, Up and Down scroll (one Reel at a time), Enter plays or pauses, Left and Right go back and forward, Backspace puts the page away, and right-click opens it full screen again. Leaving the world closes the pages; the tabs stay and load again. Sites stay logged in between game sessions. Bookmarks and history are saved on your computer in `blockphone/browser.json`.

## Spotify

**Spotify** logs in with your own Spotify account, through Spotify's real sign-in page, and turns the phone into a remote for it. Search songs, albums and playlists; play your playlists and Liked Songs; pause, skip, jump through a song, shuffle, repeat, like songs, change the volume, and choose where the music plays (your computer, your phone, a speaker) under Devices. The music itself plays from the Spotify app on one of those devices. Web pages and apps cannot play Spotify's protected audio themselves, and Spotify allows no other way, so the sound comes from your own Spotify app, not the phone in the game. With the Spotify app open on the same computer as Minecraft, you hear it the same way.

On the phone in hand, Spotify shows what is playing: Enter plays or pauses, Left and Right skip, Up and Down change the volume, and right-click opens the full app.

**Setting it up** (once): Spotify only lets an app log people in with a *Client ID* from its developer dashboard, so the app walks you through making one:

1. Go to [developer.spotify.com/dashboard](https://developer.spotify.com/dashboard), log in and press **Create app**.
2. Under **Redirect URIs** add `http://127.0.0.1:43821/callback` exactly, and tick **Web API**.
3. Copy the app's **Client ID** into the phone (Spotify > Set up, or Settings > Spotify > Connect Spotify).
4. Tap **Log in with Spotify**: Spotify's sign-in page opens in your web browser; agree, and you are logged in.

Spotify's own rules: making a Client ID needs Spotify Premium, and pressing play, skip and the like works only for Premium accounts. Without Premium you can still see what plays, search and browse. Up to 5 people can use one Client ID: add their Spotify e-mail under **User Management** in the dashboard. Spotify only lists the songs of playlists you made or collaborate on; other playlists still play with **Play**.

Your password goes to Spotify only. The login is kept on your computer in `blockphone/spotify.json`; Settings > Spotify > **Log out** removes it. A modpack can set a Client ID for everyone with the Java option `-Dblockphone.spotify.clientId=<id>`.

## BlockWeb

**BlockWeb** (part of BlockSocial) is a small web inside your world. Tap **+ Create a site**, pick an address such as `shop` (your site is then `shop.block`), a title and a colour. Tap the pencil to edit a page and the gear for the site's settings: its title and colour, adding up to 10 pages, deleting pages or the whole site. Each player can have 3 sites.

Pages are written one line at a time:

```
# Big heading
## Small heading
Plain text
- A bullet
> A quote
---
[Our prices](prices)          a button to another page of your site
[Bob's farm](bob.block)       a button to another site (or bob.block/page)
![Caption](img:...)           a picture: the editor's Photo button adds it from your Gallery
```

Type an address in the bar at the top of BlockWeb to go straight to a site, or browse every site in the world by newest or most visited. Sites are saved in the world; the owner and operators can edit them.

## BlockTech: cameras and printers

BlockTech is a separate mod (`tech/`) that needs BlockPhone. It adds two blocks and two phone apps.

**Security Camera** (iron ingots around a glass pane and redstone). Put it on a wall, a floor or a ceiling. It shows up in the **Cameras** app, where you can watch it live with the phone held sideways. Drag the mouse or use WASD/the arrow keys to turn it, scroll to zoom, and press Q/E to switch between cameras. How far a camera turns depends on where it was placed:

- **Wall:** pans 75° to either side of straight out, and tilts from a bit up to steeply down. It never looks into the wall.
- **Ceiling:** turns all the way round and looks down.
- **Floor:** turns all the way round and looks ahead or up.

The camera's new aim is saved on the block, so the head visibly turns in the world for everyone. A camera's settings (the gear icon) let you rename it and turn **motion alerts** on or off. With alerts on, your phone gets a notification when a monster or another player walks into its view, at most once every 30 seconds per camera. You show up on your own cameras like anyone else. Feeds work while you're within render distance of the camera; further away they show "No signal".

**Printer** (paper over iron, redstone and iron). Use paper on it to load paper, and ink sacs or black dye to add ink (8 ink per item). Open the **Print** app and tap the photo frame to choose a photo from the Gallery, then tap a size tile: 1×1, 2×1 or 2×2 maps. The phone converts the photo to map colours (with dithering) and shows the result in the frame. Below it, the printer card shows the printer's status (Ready, Low on paper, Needs ink, and so on) and paper and ink gauges that mark how much this print will use. If you own more than one printer, flip between them with the ‹ › arrows; the app picks a printer that's ready for you. Printers are found wherever they are, even when they're far away in unloaded chunks.

The Print button stays pinned at the bottom of the screen. Press it and the phone plays a short printing animation, then tells you where your maps are waiting. The printer pushes out locked maps that you can hold or put in item frames; each piece is labelled, for example "Photo (top left)". Each map uses one paper and one ink, and creative players print for free.

Only the person who placed a camera or printer sees it on their phone and can control it.

![Cameras app](docs/images/blocktech/cameras_app.png)
![Live feed from a wall camera](docs/images/blocktech/feed.png)
![Live feed from a ceiling camera](docs/images/blocktech/feed_ceiling.png)
![Print app](docs/images/blocktech/print_app.png)
![Printing](docs/images/blocktech/print_printing.png)
![Switching to a printer that is low on paper](docs/images/blocktech/print_printer.png)
![A printed 2×2 poster in item frames](docs/images/blocktech/poster.png)

### MinePro action camera

**MinePro** (iron ingots around a glass pane, over iron, redstone and iron). It has two uses:

- **Wear it** (use it, or put it in the helmet slot). Press **F7**, or Record in the **MinePro** app, to film yourself. It works like a screen recorder (OBS): the video contains exactly what is on your screen, including the world, the hotbar, chat, and the phone whenever you use it. A small REC light and timer appear in the top-right corner while filming, but they're drawn after each frame is taken, so they don't appear in the video. Filming stops if you take the MinePro off.
- **Strap it to a pet.** Use it on a tamed pet you own (a dog, cat, parrot, horse, and so on). Everyone sees the camera on the pet's head. In the MinePro app, tap the pet to watch live from its head as it moves and looks around. Scroll to zoom, press **R** to film, and press Q/E to switch between pets. To take it off, sneak and use an empty hand on the pet. If the pet dies, the MinePro drops.

You can also press **R** (or the red button) in a security camera feed to film it. Feed videos contain only the camera's picture, not the phone frame around it. All videos go to the phone's **Gallery** with the game's sound (and the microphone, if it's turned on in the Camera app). There's no length limit; a recording runs until you stop it.

![MinePro app](docs/images/blocktech/minepro_app.png)
![A dog wearing a MinePro](docs/images/blocktech/minepro_on_dog.png)
![Watching from the dog's MinePro](docs/images/blocktech/minepro_dog_feed.png)
![A frame of MinePro footage: the phone, as you saw it](docs/images/blocktech/minepro_footage_phone.png)

Tests and a scripted screenshot tour:

```bash
./gradlew :tech:runGametest
```

```bash
xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew :tech:runDemo
```

## Spy Tech: GhostNet

Spy Tech needs BlockTech. It adds two chips and a Satellite Uplink (Tools tab) and the **GhostNet** app. Each works as long as it's anywhere in your inventory:

- **GhostNet Chip** (gold nuggets in the corners, redstone, an ender pearl in the middle) lets you hack.
- **Firewall Chip** (gold nuggets in the corners, copper ingots, a redstone torch in the middle) protects your phone. Hacks against you take 2.5 times longer, the warning shows who is hacking you, and you can fight back with a mini-game (see below).
- **Satellite Uplink** (a daylight detector on top, diamonds either side of a GhostNet Chip, iron ingots and a block of redstone below) calls in satellite strikes.

**Hack mode.** Carry a GhostNet Chip and press **G**. The edges of the screen darken and GhostNet puts a small round marker over everything within 32 blocks that it can hack: other players' phones, security cameras, printers, and MinePros on pets. Look at one to pick it. A card next to it lists what you can do, and **1** to **4** choose an action. In hack mode the number keys don't change your hotbar slot. A hack takes a few seconds and fills a ring around the marker while it connects. It only works while you keep the target in sight and in range: walk away, or let a wall get in between, and the connection is lost.

| Target | Hack | Then |
| --- | --- | --- |
| A player's phone | **Plant bug** (4 s) | **Eyes**: watch live through their eyes, and **R** films it. **Ring**: their phone rings out loud for everyone nearby to hear. **Track**: a marker shows where they are, through walls, and points the way when they're off screen. **Self-destruct** (5 s): the phone overheats. Its owner gets a 4-second warning to throw it away (**Q**). If it's still in their pocket, it blows up on them; if they dropped it, it blows up where it landed; if they stashed it in a chest, it dies quietly. A blown-up phone loses every bug in it. **Remove bug** is in the app. |
| Security camera | **Hijack** (3 s): watch and turn it for 3 minutes. **Jam** (2 s): for 2 minutes its owner sees only static and gets no motion alerts. **Self-destruct** (5 s): it sparks and beeps for 3 seconds, then explodes and takes a chunk of the wall with it. | Inside a hijacked feed GhostNet keeps scanning from the camera's lens, so you can hack what the camera sees with 1 to 4. That includes the next camera, and you hop straight to it, or a player walking past. |
| MinePro on a pet | **Tap feed** (3 s). **Self-destruct** (5 s): the MinePro pops off the pet with a small bang that hurts it but doesn't break blocks. | Watch from the pet's head for 3 minutes. |
| Printer | **Print junk** (2 s): one page. **Paper storm** (2 s): it prints junk every half second until it runs out of paper or ink. **Self-destruct** (5 s): it sparks, then explodes. | Pages of static with HACKED across them, using the owner's paper and ink. |

Owners get a notification and a log entry when one of their devices is blown up or flooded with junk.

**Being hacked.** The moment someone starts hacking your phone, a card at the top of your screen says someone is getting into your phone and shows how far along they are, while the screen edges glow red. Get out of range or behind a wall to cut them off. Without a Firewall Chip the source is "unknown"; with one, you see the hacker's name. Bugs are silent once planted. In GhostNet, **Scan for bugs** finds and removes every bug in your phone, and the hacker is told their bug was found. With a Firewall Chip the result also says who planted them. Owners get a notification when one of their cameras is hijacked or jammed, their printer is hacked or their pet's MinePro is tapped. **Your phone** keeps a log of all of it.

**Fighting back.** With a Firewall Chip you don't have to just watch. When someone is hacking your phone, or your phone starts to overheat, press **G** to fight back. Your phone drops into a green-screen firewall console and deals you one of three drills at random. While you play, the hack (or the countdown) stands still: the hacker sees their progress freeze and "Their firewall is fighting back!" on their card.

- **Packet filter** (up to about 40 seconds; each packet waits 4.5 seconds at first, down to about 3 by the last): two ACL rules are in force, such as `DROP src 77.83.*.*` or `DROP data ~ "rm -rf /"`. Ten packets arrive one after another with their source, port, data and a hex dump; press **A** to allow or **D** to drop each one before its timer runs out. Watch for lookalikes (77.38 is not 77.83) and for traffic that would match a rule that isn't in force. Two wrong calls and you're breached.
- **Trace cut** (about 14 seconds): a map of relay nodes between the intruder's SRC and YOU, with their planned route drawn in red. You have three block rules; click a node to compile one there. The intruder hops along every few moments and re-routes around your blocks, and a rule that finishes compiling on a node they already hold is wasted. Cut every route before they reach you.
- **Port scan** (about 11 seconds): a radar sweeps round your phone's ports. Ports pop OPEN; click them to close them before the sweep arm reaches them, or that port gets exploited. Two exploits and you've lost.

Win, and the hacker is thrown out ("Blocked") and nobody can hack your phone for 60 seconds; an overheating phone cools down instead. Lose, or walk away from the game, and the hack goes through at once, or your phone blows. The server replays your moves with the same rules, so a modified client can't fake a win. Practice any time with **Practice firewall** in GhostNet.

**Satellite strikes.** Carry a Satellite Uplink, open GhostNet and tap **Open the map**. You get a top-down map of the land around you, drawn like a Minecraft map, with the phones you bugged on it. Drag to move it and scroll to zoom. Click to aim, set the blast size with **−** and **+** (3 to 12 blocks), and press **Fire**. A red ring appears on the ground and a beam comes down from the sky, with a beep that speeds up. Everyone within 32 blocks of the blast gets a warning with a countdown, and if they're inside it, how far they have to run. Six seconds later the strike lands. It vaporises everything in the circle, leaves a scorched crater with magma and fires around the edge, and does heavy damage to anyone still inside. Bedrock, obsidian and other blast-proof blocks survive. A strike reaches 160 blocks, needs an open sky (no signal in the Nether or the End), can't hit spawn protection, and the uplink then recharges for 10 minutes.

**GhostNet app.** Shows your bugged phones (Eyes, Ring, Track and Remove for each), the cameras and MinePros you control and how long you have left, a bug scan, and the log.

Server settings are in `config/spytech.json`: range, how long each hack takes, how long hijacks and jams last, the firewall slowdown, the scan cooldown, and `hackPlayers` (set to false to protect players' phones while still allowing device hacks). For strikes: `satelliteStrikes` (turn them off), `strikeBreaksBlocks` (false keeps the damage but leaves the world alone), `strikeRange`, `strikeMinRadius`, `strikeMaxRadius`, `strikeWarningSeconds`, `strikeCooldownMinutes` and `strikeDamage`. For self-destruct: `selfDestruct` and `overloadPhones` (turn them off), `overloadSeconds`, `fuseSeconds`, `phoneFuseSeconds`, `overloadPower`, `phoneBlastPower`, `mineProPower`, `overloadBreaksBlocks` and `stormPages`. For fighting back: `firewallGames` (turn the mini-games off), `firewallLockoutSeconds`, and `firewallArcade` (also deal the three older arcade mini-games, Brick it up, Squash and Honeypot, which are kept but off by default).

![Hack mode](docs/images/spytech/hack_mode.png)
![Planting a bug](docs/images/spytech/breaching.png)
![Access granted](docs/images/spytech/access_granted.png)
![A hijacked camera: hack what it sees](docs/images/spytech/hijacked_camera.png)
![Eyes: through a bugged player's eyes](docs/images/spytech/eyes.png)
![Tracking a bugged phone](docs/images/spytech/tracking.png)
![Someone is hacking you: press G to fight back](docs/images/spytech/intrusion.png)
![Packet filter](docs/images/spytech/firewall_filter.png)
![Trace cut](docs/images/spytech/firewall_trace.png)
![Port scan](docs/images/spytech/firewall_sweep.png)
![Malware purged: an overheating phone saved](docs/images/spytech/firewall_won.png)
![Breached](docs/images/spytech/firewall_lost.png)
![GhostNet app](docs/images/spytech/ghostnet_app.png)
![GhostNet: your phone's security](docs/images/spytech/ghostnet_security.png)
![A printer's hacks](docs/images/spytech/printer_options.png)
![A camera set to self-destruct](docs/images/spytech/camera_fuse.png)
![It blew up](docs/images/spytech/camera_blown.png)
![Your phone is overheating](docs/images/spytech/phone_overheating.png)
![Aiming a satellite strike](docs/images/spytech/satellite_map.png)
![The strike is marked](docs/images/spytech/strike_marked.png)
![Impact](docs/images/spytech/strike_impact.png)
![The crater](docs/images/spytech/crater.png)
![A strike is coming for you](docs/images/spytech/strike_warning.png)

Tests and a scripted screenshot tour:

```bash
./gradlew :spy:runGametest
```

```bash
xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew :spy:runDemo
```

## Build

Requires Java 21.

```bash
./gradlew build
```

Jars end up in `phone/build/libs/`, `social/build/libs/`, `tech/build/libs/`, `spy/build/libs/` and `example-app/build/libs/` (the example addon, not needed to play).

## Run in development

```bash
./gradlew :social:runClient
```

This starts Minecraft with both mods. Craft a phone (iron ingots around a glass pane, redstone and a copper ingot), or find it in the Tools tab, then hold it, and right-click for the big phone.
