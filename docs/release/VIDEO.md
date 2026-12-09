# YouTube video: script and footage plan

A showcase of all six mods, about 9 minutes. It opens on a Discord call: you're scrolling Shorts while you share your screen, your friend joins, and you show them it's been Minecraft all along. Their real reaction sells it. The call then moves into the game, and ends with a satellite strike. After that the video walks through each mod (two of them open with a reveal of their own) and ends with a twist that loops back to the start.

**The idea in one line**: *"Everything you just saw happened inside Minecraft."*

---

## Title and thumbnail

**Title ideas** (pick one; test two with YouTube's A/B thumbnail test):

- I Put a Real Phone in Minecraft
- Minecraft, but My Phone Actually Works
- This Isn't TikTok. It's Minecraft.
- I Added a Working iPhone to Minecraft (and hacked my friend with it)

Don't say "iPhone" or show Apple, Google, TikTok or Instagram logos in the thumbnail itself. In the video it's fine to show sites as you use them.

**Thumbnail**: a close-up of the Minecraft hand holding the phone, with a real-looking vertical video playing on its screen. Your face (or skin) looks shocked on one side. Text in three words or fewer: **"IT'S REAL?"** or **"IN MINECRAFT"**.

---

## Cold open: the Discord call (0:00 to 0:40)

One continuous story that keeps escalating: Shorts on a PC → it's Minecraft → a call inside the game → a satellite strike. **Your friend doesn't see the mod before the call.** You get one take of their real reaction, so only your lines are scripted. Theirs aren't.

### The beats

| Time | What the viewer sees | Sound |
|---|---|---|
| **0:00** | A Discord call. Your stream fills most of the frame: YouTube Shorts in a desktop browser, upright videos with black bars either side. You scroll. Your friend's avatar lights up as they join. | Discord's join sound, the Short's audio (quiet) |
| **0:02** | | **Friend**: "Oh, are you doomscrolling?" |
| **0:04** | One more scroll. | **You**: "Yeah." |
| **0:07** | You stop on a Short. | **You**: "Wait. Let me show you something." |
| **0:08** | **The reveal.** You press Escape: the page zooms down into a phone in a Minecraft hand. The Short is still playing on it. You're standing on a village street. You start walking and flick to the next Short with the arrow keys. | Minecraft ambience and footsteps fade in |
| **0:10** | Cut to your friend's side if they recorded it, or stay on your stream. | **Friend**: "Wait, WHAT?" (whatever they really say; keep it all) |
| **0:13** | You keep walking and scrolling, a villager walks past. | **You**: "It's a phone. In Minecraft." **Friend**: (reaction) |
| **0:16** | | **Friend**: "Send me that." **You**: "Join the server." |
| **0:18** | Jump cut, caption *two minutes later*. You're in the game. Discord's leave sound as you both drop the call. A second of silence. | Discord's leave sound |
| **0:21** | Your phone rings in your hand: the call screen shows your friend's name. You press Y. | The **Marimba** ringtone |
| **0:24** | You on the in-game call. | **You**: "Wait, how are you calling me *in the game*?" **Friend** (through the phone): "Look up." |
| **0:27** | A red ring lights up on the ground around you. A beam comes down from the sky. The warning card counts down; the beeps speed up. You run. | Beeping, faster |
| **0:33** | Impact. Cut to the crater from high above, smoking, with you standing at the edge. | Explosion, then silence |
| **0:36** | | **Friend** (through the phone): "Yeah, it does that too." |
| **0:38** | Hard cut to black. | **VO**: "Everything you just saw happened inside Minecraft." |

### How to set it up

**The "PC browser" shot (0:00 to 0:08)**

- In the game, open the Browser, press the **monitor** button (the computer version of sites) and turn the tab **sideways**. It now fills the whole window. Open YouTube Shorts: on the desktop site they play upright with black bars, which is exactly what scrolling Shorts on a PC looks like. Scroll with the mouse wheel.
- In Discord, **Go Live** and share your **entire screen**, not the Minecraft window. If you share the window, Discord labels the stream "Minecraft" and spoils it.
- In Discord, turn off **Settings → Activity Privacy → Share your detected activities**, so your friend doesn't see "Playing Minecraft" next to your name. Close any overlay (Discord's, Steam's, your GPU's) that would pop up over the game.
- Keep Discord's stream tile at its normal size, not full screen. Big enough to see Shorts, small enough that the Browser's top bar (drawn in the phone's own style, not Chrome's) doesn't stand out.
- **Test it on someone else first**: share your screen with a different friend for ten seconds and ask what they think you're doing.

**The handoff to the game (0:16 to 0:24)**

- Have the server already running, with the mods, and your friend's game ready to join (installed, on the same pack). The two minutes are cut out anyway.
- Your friend needs a phone and you in **Messages** (anyone who has joined the world once). Have them join the world once before the call so you're in their contacts. They then call you from your chat with the phone button.
- Set your ringtone to **Marimba** beforehand (Settings → Ringtone). It's the most phone-like.

**The strike (0:24 to 0:36)**

- Your friend carries a **Satellite Uplink**, opens GhostNet → **Open the map**, aims at where you're standing and presses **Fire** right after "Look up". The beam takes 6 seconds to land; that's your run.
- Do it in an open field near the village, never in the village (it leaves a crater). **Back up the world** before you try it, so you can do it again.
- The uplink then recharges for 10 minutes. For retakes, set `strikeCooldownMinutes` to 0 in `config/spytech.json` on the server.
- For the crater shot, a third player in spectator mode (or you, after the take) films it from high up.

### Who records what

| Who | Records | Why |
|---|---|---|
| **You** | OBS: your **whole screen** (the game, at 1080p 60) plus **Discord's audio on its own track** and **your mic on another**. | The main angle, and clean voices to mix. |
| **You** | OBS: also a **window capture of Discord** (a second scene or source recorded at the same time, or OBS's *Source Record* plugin). | The "Discord call" framing for 0:00 to 0:08. |
| **Friend** | OBS: their screen and mic, from before they join the call to the end. | Their face or screen at "Wait, WHAT?", and their side of the strike (they see you run on the map). |

In the edit: start on your Discord capture (0:00 to 0:07). At the reveal, zoom into the stream tile and cross-fade to your clean game capture, so the zoom into the hand plays at full quality. Use your friend's recording for their reaction.

**Before you publish**: ask your friend if it's fine to use their voice. Blur their Discord name and avatar if they'd rather not be shown. Mute the audio of other people's Shorts, or scroll through your own uploads.

## Main video

Voiceover (VO) is written to be said quickly and casually. *Italics* are on-screen text. Keep each feature to one or two shots: show it, say it, move on.

### Title card (0:40 to 0:45)

*BlockPhone*, then the phone icon. One beat of music.

### Part 1: The phone (0:45 to 2:30)

> **VO**: So, I made a phone for Minecraft. Not a phone *texture*. A phone. Its screen is live in your hand while you walk, so here's a minimap… *(Maps in hand, walking)* …and here's the whole map of everywhere you've been, where I can save my base. *(big phone, Maps, + Home)*

> **VO**: The camera actually zooms, has filters… *(zoom on a villager, cycle filters, shutter)* …a flash that really lights up the world at night… *(night photo with the flash)* …and selfies. Turn your head to move the phone around you. *(selfie, R, turn)*

> **VO**: It films too. Upright for Shorts, sideways for YouTube, with game sound and your mic, and it saves a real MP4 file you can upload anywhere. *(B, film, Gallery playback)*

> **VO**: There's a flashlight… *(dark cave, Enter, the cave lights up)* …notes that turn into a real book… *(Notes → Book, open it)* …Paint, so you can draw on your photos… *(paint the sun on a photo)* …and actual games. *(Snake / Brick Breaker, 3 seconds)*

*Shots: P1, P4, P2, flash photo at night, P9, P3, P7, P8, P5, P6.*

### Part 2: BlockSocial (2:30 to 3:45)

> **VO**: Then I made it social. Blockgram is Instagram for your world: post your photos, like, comment, follow. *(S1)* Messages: text, photos, and voice notes. *(S2, S3)* Hold to talk, just like a real phone.

> **VO**: And you can call people. With your real voice. *(S4: Bob walking, Y to answer, talking while walking)* The phone rings out loud, so everyone around you hears your ringtone. *(another player nearby turns to look)*

> **VO**: And there's a whole little internet inside your world. Make your own website in a minute. *(S5: Alice's Bakery)*

*Shots: S1 to S6, plus one shot of a third player turning towards the ringing.*

### Part 3: The real internet (3:45 to 5:00)

**Opens with a reveal: "filmed on my phone".**

| | |
|---|---|
| **We see** | A shaky, upright phone video: a horse galloping up a village street towards the camera, filmed by someone walking, the red timer counting up. It looks like a real phone video. |
| **Reveal** | Cut to third person: it's you, holding the phone up in Minecraft. You stop filming, open the video in the Gallery and tap **Post → TikTok**. The Browser opens TikTok with the video ready to upload. |
| **On screen** | *"filmed in Minecraft."* … *"posted from Minecraft."* |
| **How to film** | Film the horse with the phone's camera in upright video mode (that MP4, from `.minecraft/blockphone/videos/`, is the first shot). Then do it again with a friend filming you, or with F5, for the third-person angle, and record the Gallery and Post with OBS. Post it for real if you like: it can be the ending. |

> **VO**: And remember the start? That wasn't fake. The Browser is real Chrome, on the phone. *(open Browser, search, the page loads)* Sites get their phone versions… *(scroll a site upright)* …turn it sideways for video… *(rotate, a video fills the screen)* …and it keeps playing in your hand while you play. *(Escape, walk with the video in hand)*

> **VO**: Right-click any picture to save it to your phone's Gallery… *(save a picture; then use it as wallpaper or draw on it)* …and the other way round: post your Minecraft clips straight to TikTok or Instagram without leaving the game. *(Post → TikTok, the upload page with the file)*

> **VO**: And yes, it does Spotify. *(Spotify app: search, play, skip, in hand: Enter pauses)*

*Shots: B1 (Browser), B2 (save picture → wallpaper), B3 (post), B4 (Spotify).*

### Part 4: BlockTech (5:00 to 6:15)

> **VO**: BlockTech adds hardware. Security cameras you watch and turn from your phone… *(T1: the feed, turn it, the zombie walks into view, motion alert)* …a printer that prints your photos as map art… *(T2: Print 2×2, the poster on the wall)* …and the MinePro. Wear it to record yourself, or strap it to your dog. *(T3: the dog's view as it runs)*

*Shots: T1, T2, T3, T4.*

### Part 5: Spy Tech (6:15 to 7:45)

**Opens with a reveal: CCTV.**

| | |
|---|---|
| **We see** | Grainy security-camera footage at night: someone sneaks into a house and opens a chest. The camera slowly pans to follow them. |
| **Reveal** | It's the owner, watching on the phone held sideways in their hand. The phone chimes with a **motion alert**. Then a third player, outside, looks at the camera and presses **G**: hack mode, self-destruct. The camera beeps… and blows a hole in the wall. |
| **On screen** | *"he didn't know it was hacked."* |
| **How to film** | Three players (owner, thief, hacker), at night. Record the feed first: press **R** inside the Cameras app's feed to film it to the Gallery, which gives the clean "CCTV" shot without the phone around it. Then the owner's screen with OBS, then the explosion from the hacker's screen. |

> **VO**: Now, every phone comes with a Security app. *(Security app)* But if you find a GhostNet chip… *(use the chip: Security becomes GhostNet)* …you get hack mode. *(press G: markers on everything nearby)*

> **VO**: Plant a bug on your friend's phone, and you can see through their eyes… *(X2 then Eyes)* …track them through walls… *(Track)* …make their phone ring out loud while they're hiding… *(Ring, while they hide behind a wall)* …or make it overheat. *(phone overheating card on the friend's screen; they throw it, it explodes)*

> **VO**: Cameras? Hijack them, jam them, or hop from camera to camera through a whole base. *(X4)* Printers? Paper storm. *(X5)* And if you're really mad at someone… *(GhostNet map, aim, Fire)* …well, you saw the start. *(X7: the strike from the side, then the crater)*

> **VO**: Don't worry: you get a warning, a firewall chip shows who's hacking you, and a scan finds every bug. *(the "someone is hacking you" card; the scan result)*

*Shots: X1 to X7, plus the intrusion card and the scan.*

### Part 6: BlockBank and BlockCasino (7:45 to 8:45)

> **VO**: Every player gets a bank account in emeralds. ATMs to pay in… *(B1)* …send money to friends… *(B2)* …and you can pay villagers by putting your phone in the trade slot. Contactless. *(B3)*

> **VO**: And if you want to lose all of it: the casino. Blackjack against a villager who actually deals the cards… *(C1: dealer flicks cards, flips the hole card, shakes its head when you win)* …and roulette with your friends. *(C3: five players, chips of every colour, the wheel)*

*Shots: B1, B2, B3, C1, C2, C3.*

### Outro (8:45 to 9:20)

> **VO**: It's six mods: BlockPhone, and add-ons you can mix and match. Links are in the description. And if you make mods, anyone can add their own apps to the phone. There's a full tutorial. *(the tutorial page, scrolling, in the in-game Browser)*

**Final twist (the loop):** the very last shot is this video's own end screen, playing on the phone in the Minecraft hand, in the in-game Browser on YouTube. Pull back to the player on the village street, who puts the phone away and walks off.

*How*: upload the finished video as **unlisted** first. In the game, open it in the Browser at the end and film that with OBS. Add that shot to the edit, then upload the final video, and delete the unlisted one. If that's too much work, end on the TikTok you posted at the start of Part 3, playing in the phone.

---

## Shot list

**Have already** means a clip already exists in `docs/release/pages/media/`, at 960×540. That's fine as a reference, but **re-record everything at 1080p or higher** for YouTube.

| # | Part | Shot | Players | Needs | Time of day | Have already |
|---|---|---|---|---|---|---|
| D1 | Cold open | Discord window capture: your stream of the sideways Browser on desktop Shorts, scrolling; the friend joins | 2 | MCEF, Discord, Shorts | Day | |
| D2 | Cold open | Your game capture of the same moment: Escape, the zoom into the hand, walking and scrolling in hand | 2 | MCEF | Day | |
| D3 | Cold open | Your friend's own recording of the call, for their reaction | 2 | | Day | |
| D4 | Cold open | In game: Discord leave sound, the phone rings (Marimba), answer with Y, "Look up" | 2 | BlockSocial, mics | Day | S4 (similar) |
| D5 | Cold open | The red ring and beam around you, running, impact | 2 | Spy Tech, uplink | Day | X7 (similar) |
| D6 | Cold open | The crater from high above, you at the edge | 2 (or 3 with a spectator) | Spectator mode | Day | |
| I1 | Part 3 opener | Upright video of a horse galloping, from the phone's own camera | 1 | FFmpeg (downloads itself) | Day | P3 (similar) |
| I2 | Part 3 opener | Third person: filming the horse, then Gallery → Post → TikTok | 1 (or 2 for a filmed angle) | MCEF, TikTok account | Day | |
| C1 | Part 5 opener | The CCTV feed recorded with R inside the Cameras app (night, thief at the chest) | 2 | BlockTech | Night | |
| C2 | Part 5 opener | Owner's screen: the feed in hand, motion alert | 2 | BlockTech | Night | |
| C3 | Part 5 opener | Hacker's screen: G, self-destruct, the camera blows a hole in the wall | 3 | Spy Tech | Night | |
| 1 | Phone | Walking with the minimap in hand, then the big phone | 1 | | Day | P1 |
| 2 | Phone | Maps: drag, + Home, the list | 1 | | Day | |
| 3 | Phone | Camera: zoom on a villager, filters, shutter, Gallery | 1 | | Sunset | P2 |
| 4 | Phone | Flash photo at night: the world lights up | 1 | | Night | |
| 5 | Phone | Selfie, turning to frame the village | 1 | | Day | P9 |
| 6 | Phone | Video upright, stop, play in the Gallery | 1 | | Day | P3 |
| 7 | Phone | Flashlight in a dark cave | 1 | | Any | P7 |
| 8 | Phone | Notes → Book, open it | 1 | | Any | P8 |
| 9 | Phone | Paint on a photo | 1 | | Any | P5 |
| 10 | Phone | Snake, then Brick Breaker | 1 | | Any | |
| 11 | Social | Blockgram post and like | 2 | BlockSocial | Day | S1 |
| 12 | Social | Text and a photo in Messages | 2 | | Day | S2 |
| 13 | Social | A voice note | 2 | mics | Day | S3 |
| 14 | Social | A call while walking; a third player turns to the ringing | 3 | mics | Day | S4 |
| 15 | Social | BlockWeb: making a site | 1 | | Any | S5 |
| 16 | Social | Profile and Follow | 2 | | Any | S6 |
| 17 | Internet | Browser: search, scroll upright, rotate for video, Escape and keep watching in hand | 1 | MCEF | Day | |
| 18 | Internet | Save a picture from a page, set it as wallpaper or draw on it | 1 | MCEF | Any | |
| 19 | Internet | Gallery → Post → TikTok/Instagram upload page with the file ready | 1 | MCEF, account | Any | |
| 20 | Internet | Spotify: search, play, skip; in hand, Enter pauses | 1 | Spotify Premium | Any | |
| 21 | Tech | Security camera feed, turning, a mob walks in, motion alert | 1 | BlockTech | Day | T1 |
| 22 | Tech | Print a 2×2 poster, hang it | 1 | | Day | T2 |
| 23 | Tech | MinePro on a dog, watching as it runs | 1 | | Day | |
| 24 | Tech | Wearing the MinePro, F7 to record | 1 | | Any | |
| 25 | Spy | Security app, use the chip: it becomes GhostNet | 1 | Spy Tech | Any | |
| 26 | Spy | Hack mode: G, the markers | 2 | | Day | |
| 27 | Spy | Plant a bug, then Eyes | 2 | | Day | |
| 28 | Spy | Track through walls; Ring while they hide | 2 | | Day | |
| 29 | Spy | Phone overheating, thrown, explodes | 2 | | Day | |
| 30 | Spy | Camera hopping through a base | 1 (+ a base with 3 cameras) | | Night | |
| 31 | Spy | Printer paper storm | 1 | | Any | |
| 32 | Spy | The intrusion card; the scan finds the bug | 2 | | Any | |
| 33 | Bank | ATM pay in | 1 | BlockBank | Day | B1 |
| 34 | Bank | Send money, the notification on the other phone | 2 | | Any | |
| 35 | Bank | Paying a villager with the phone in the trade slot | 1 | | Day | |
| 36 | Casino | Blackjack: the dealer's hands, a win, the head shake | 1 | BlockCasino | Any | C1 |
| 37 | Casino | Roulette alone | 1 | | Any | |
| 38 | Casino | Roulette with 4 or more friends | 4+ | | Any | |
| 39 | Outro | The tutorial page in the in-game Browser | 1 | MCEF | Any | |
| 40 | Outro | This video's end screen on YouTube, in the phone in hand | 1 | MCEF, the unlisted upload | Day | |

The scripted film harness in this repository (`./gradlew :<mod>:runFilm`) can re-record most shots that have a clip already (marked in **Have already**) at 1080p, the same way every time. It can't do anything that needs the real internet, accounts or real voices: those are yours to film with OBS.

---

## Before you film

**World**

- One world for the whole video, with a nice village (seed `1` is the one the clips use: the village street at about x 613, z 821).
- Build the sets beforehand: a small house with a chest for the CCTV scene, a cave for the flashlight, a wall with item frames for the poster, a base with 3 cameras for hopping, a flat open field near the village for the strike (it leaves a crater; back up the world first).
- `/gamerule doDaylightCycle false` and `/time set` per shot, `/weather clear`, `/gamerule doMobSpawning false` except for shots that need mobs.

**Recording**

- OBS at **1920×1080** (or 2560×1440 if you want to zoom in during the edit), 60 fps, high bitrate.
- Put game audio and your microphone on **separate tracks**, so the voiceover and the call voices can be mixed later.
- Each friend records their own screen too, so you have every angle of the multiplayer scenes.
- Use a resource-light setup: render distance 12, no shaders while you test (try shaders later, but check that the Browser still draws).
- F1 hides the HUD for clean shots. Keep the HUD **on** for the reveal shots: the hotbar is part of what says "Minecraft".

**Accounts and privacy**

- Use a **separate account** for each site you show (YouTube, TikTok, Instagram), not your personal one. Log in **off camera**.
- Never film your e-mail, passwords, the Spotify Client ID, or personal feeds and messages.
- Only scroll through content you're allowed to show: your own posts, or a feed you've checked. Blur other people's faces and usernames in the edit.

**Copyright**

- **Spotify**: the music you play is copyrighted, and YouTube's Content ID will claim or mute the video. Film the Spotify shot, then **mute it** in the edit and put royalty-free music under it.
- Other people's Shorts and Reels in the cold open: keep each one under a few seconds, mute their audio, or use your own uploads.
- Background music: YouTube Audio Library, or another licensed library.

---

## Description template

```
I made a working phone for Minecraft: camera and video, Instagram-style social media, calls with your real voice, a real web browser, security cameras, hacking, satellite strikes, banking and a casino.

0:00 Wait, what?
0:45 The phone
2:30 Social: Blockgram, Messages, calls
3:45 The real internet
5:00 BlockTech: cameras, printers, MinePro
6:15 Spy Tech: hacking and satellites
7:45 Bank and casino

Download (Fabric 1.21.1):
BlockPhone: <link>
BlockSocial: <link>
BlockTech: <link>
Spy Tech: <link>
BlockBank: <link>
BlockCasino: <link>
The Browser needs MCEF: <link>

Make your own apps for the phone: https://efkrdnz.github.io/Social-Media-Mod/TUTORIAL.html

Music: <credits>
```
