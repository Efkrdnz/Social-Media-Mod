<!--
Name: BlockPhone
Summary: A pixel-art phone for Minecraft: camera and video, gallery, maps, notes, paint, games, a flashlight and a real web browser. Add-ons bring social media, security cameras, banking and more.
Categories: Utility, Technology, Social
Environment: client and server required
-->

# BlockPhone

![BlockPhone in hand](media/P1.gif)

**A real phone in your pocket.** Hold it up and its screen is live in your hand as you walk. Take photos and film videos of your world, find your way with a minimap, write notes, paint, play games, light up caves, and browse the actual internet. All in a pixel-art style that fits right into Minecraft.

Every player gets a free phone the first time they join a world.

![Right-click lifts the phone to your face](media/P11.gif)

Right-click and the phone in your hand comes up to your face, held in your own arm, and becomes the big phone you use with the mouse. The world keeps going around you, and other players see you holding your phone up.

![Other players see the phone up](media/P12.gif)

**Needs:** [Fabric API](https://modrinth.com/mod/fabric-api). **Optional:** [MCEF](https://modrinth.com/mod/mcef), for the web Browser.

---

## Camera and videos

![Taking photos](media/P2.gif)

The Camera works like a real phone's: the phone in your hand shows a live viewfinder while you keep walking, and your other hand stays free for a sword or a torch. Zoom, cycle filters, use the flash at night, and flip to the wide front camera for a full-body selfie with the world behind you. Right-click for the big camera, with a button for every setting. Every photo remembers when and where it was taken, the biome and more.

![Taking a selfie](media/P9.gif)

Press **B** for video: upright 9:16 for Reels, TikTok and Shorts, or turn the phone sideways for 16:9. Keep playing while you film. Videos are 30 fps, up to 720p, with the game's sound and your microphone, and play back right in the Gallery.

![Filming a video](media/P3.gif)

![Filming while you walk, then the big camera](media/P10.gif)

## Phone in hand

Hold the phone and it stays up in front of you, steady while you walk. Use the arrow keys and Enter to use apps without opening anything, or right-click for the big phone with mouse controls. Maps in hand is a live minimap.

## Maps

![Saving a place](media/P4.gif)

A full map of everywhere you have explored. Save where you stand with a name and pin colour, and see every saved place with its distance and direction.

## Paint, Notes and Games

![Drawing on a photo](media/P5.gif)

- **Paint**: draw on a blank canvas or on one of your photos.
- **Notes**: notes that follow you into every world, and can be turned into a written book.
- **Games**: Snake, Brick Breaker and Stack, with high scores.

![Writing a note and turning it into a book](media/P8.gif)

![Games](media/P6.gif)

## Flashlight

![Flashlight in a cave](media/P7.gif)

A real light: it lights up what you look at, up to 32 blocks away. Nothing is left behind when you turn it off.

## Browser (with MCEF)

A real Chromium browser in the phone. Watch videos sideways, keep a Reel playing in your hand while you walk, save pictures and videos from pages to your Gallery, and post your in-game videos and photos to Instagram or TikTok straight from the Gallery.

## Make it yours

Wallpapers (built-in, colours or your own photos), ringtones, per-app notifications with Do Not Disturb, and an App Store to choose which apps sit on your home screen.

---

## Crafting

**Phone**: iron ingots around a glass pane, with redstone and a copper ingot. Or use the free one you get when you first join.

## For server owners

BlockPhone must be on the server too.

- `/gamerule blockphoneStarterPhone false`: no free phone on first join.
- `/gamerule blockphoneLights false`: turns off the flashlight and the camera flash's light.

## Add-ons

BlockPhone is the base. Add what you want:

- **[BlockSocial](<link: BlockSocial>)**: Blockgram, Messages with voice notes, photos and calls, and BlockWeb sites, all saved in your world.
- **[BlockTech](<link: BlockTech>)**: security cameras, photo printers and the MinePro action camera.
- **[Spy Tech](<link: Spy Tech>)**: hack phones and cameras, call in satellite strikes. Needs BlockTech.
- **[BlockBank](<link: BlockBank>)**: a bank account in emeralds, ATMs, and paying villagers with your phone.
- **[BlockCasino](<link: BlockCasino>)**: blackjack and roulette with your friends. Needs BlockBank.

**Modders:** any mod can add its own app, with a screen, a view on the phone in hand, badges, notifications and a settings page. Follow the [step-by-step tutorial](https://github.com/Efkrdnz/Social-Media-Mod/blob/claude/zealous-babbage-ibui1j/docs/TUTORIAL.md), then [share your add-on](https://github.com/Efkrdnz/Social-Media-Mod/blob/claude/zealous-babbage-ibui1j/docs/COMMUNITY_ADDONS.md).

## FAQ

**Why does filming download something?** Videos are made with FFmpeg. If your computer doesn't have it, BlockPhone downloads it once (25 to 35 MB) and checks it against a fixed checksum.

**The Browser says to install something.** Install MCEF next to BlockPhone. On its first start it downloads Chromium (about 100 MB).

**Where are my photos?** In `.minecraft/blockphone/photos/` and `.minecraft/blockphone/videos/`.
