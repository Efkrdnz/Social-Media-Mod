# Footage plan

Short looping GIFs for the mod pages, one idea per clip. Each mod is released on its own, so each set must make sense without the others: a BlockTech clip never shows BlockSocial apps, and so on. Each mod is filmed with only the mods it needs installed, so its home screen shows only its own apps.

## How the clips are made

- The game runs under a virtual screen with a script driving the player, the way the demo tours already do (`:tech:runDemo`, `:spy:runDemo`, `:bank:runDemo`, `:casino:runDemo`).
- **Recording**: the MinePro (worn, F7) for scenes in the world. It films exactly what is on screen, including the phone. Phone-only scenes are cropped to the phone afterwards.
- **Two players**: two clients on LAN (Alice and Bob). Both are filmed at the same time and put **side by side** in one GIF, so you see the sender and the receiver together. A thin label above each half: "Alice" / "Bob".
- **Smoothness**: there is no graphics card in the recording machine, so scenes are played slowly and sped back up afterwards. If a clip still stutters, it's recorded frame by frame instead.
- **Clean shots**: clear weather, `doDaylightCycle false` (time set per clip), no chat messages, no debug text, GUI scale 2, and default skins.

## GIF spec

| | |
|---|---|
| Length | 4 to 8 seconds, looping cleanly (end close to how it starts) |
| Frame rate | 15 fps |
| Size | 480 px wide in the world; phone-only crops 270×480; side-by-side 720×360 |
| File size | under 5 MB each (smaller loads faster on the page) |
| Also keep | the MP4, for a trailer later |

Files are named by ID: `media/P1.gif` and so on, matching the pages.

## Sets

A small showcase world reused for all mods: a plains village by a river, with a stone house that has a wall facing the street (for cameras), a cave entrance nearby, and a flat field for the satellite strike.

---

## BlockPhone (P)

Installed: BlockPhone only.

| ID | Clip | Script | Time |
|---|---|---|---|
| **P1** (hero) | Phone in hand | Walk down the village street holding the phone, the live minimap turning as you go. Stop, right-click: the big phone opens on the home screen. Tap through to Camera and back. | Day, 7 s |
| P2 | Taking photos | Raise the Camera at the river, zoom in on a villager, cycle 2 filters, take a photo (shutter flash). Press G: the new photo is first in the Gallery. | Sunset, 6 s |
| P3 | Filming | Press B for upright 9:16 (sides shaded), film a horse galloping up the street for 3 seconds with the red timer. Stop, open it in the Gallery and it plays. | Day, 7 s |
| P4 | Maps | Open Maps, drag the explored map, tap +, name the place "Home" with a red pin, open the list: Home with its distance. | 6 s |
| P5 | Paint | Open a sunset photo, tap Edit, draw a smiley sun with two colours, fill the sky with a bucket, Save. | 6 s |
| P6 | Games | Snake for 3 seconds eating two apples, then cut to Brick Breaker breaking a row. | 6 s |
| P7 | Flashlight | Night, walk into the cave dark. Turn the flashlight on: the cave lights up where you look; sweep across the walls. | 5 s |
| P8 | Notes | Tap +, type a short to-do list, pin it, tap Book: a written book of the note lands in the hotbar; open it. | 8 s |
| P9 | Selfie | Raise the Camera, press R: the wide front camera shows you head to feet with the village behind. Turn to frame it, shoot, press G and open the selfie. | Day, 8 s |
| P10 | Camera in hand | A torch in the other hand. Film while walking down the street with the viewfinder on the phone, then right-click for the big camera: flip to the front camera, switch to photo, turn sideways, shoot. | Dusk, 15 s |
| P11 | The phone up to the face | Right-click: the phone in hand comes up to the face in the player's arm and becomes the big phone; open an app, go home, Escape puts it down. | Morning, 8 s |
| P12 | Seen by others | A second player watches: the arm with the phone comes up to the chest, head down, then lowers. | Morning, 8 s |

**Not filmed here**: the Browser and Spotify. They need a real internet connection, MCEF and your own accounts, and they'd show other companies' sites. Best filmed on your computer: open a neutral site (say, Wikipedia) upright, then turn it sideways. Or leave them as text with no GIF.

## BlockSocial (S)

Installed: BlockPhone and BlockSocial. Two players, side by side.

| ID | Clip | Script | Time |
|---|---|---|---|
| **S1** (hero) | Posting on Blockgram | Alice opens Blockgram, taps +, picks a village photo, types "New house!", posts. On Bob's side the post appears in the feed; he taps the heart. On Alice's side the like count goes up. | 8 s |
| S2 | Text and photo | Alice types "look at this" and sends a photo. Bob gets the notification pop-up and the app badge, opens the chat, taps the photo, and it opens big. | 8 s |
| S3 | Voice message | Alice holds the mic (recording bar and timer), lets go, and the voice bubble appears. Bob taps it and the waveform plays. | 6 s |
| S4 | Calling | Alice taps the call button. Bob is walking in the village with the phone put away; his ringing card appears. He presses Y to answer, and the green call bar stays at the top while he keeps walking. | 8 s |
| S5 | BlockWeb | Create `bakery.block`, write a heading, a line of text and a list. Tap view: the finished page in its colour. | 8 s |
| S6 | Profile | Tap Bob's name on a post, his profile with a bio and posts opens, tap Follow, switch to the Following tab. | 5 s |
| W1 | Share a site | Alice shares her BlockWeb page to Bob in Messages and adds a web address; Bob taps the site link and it opens in BlockWeb, then taps the web address and it opens in the Browser, then taps the coordinates Alice sent and Maps opens with a pin there. Two players (W1 is Alice's view, W1b Bob's). | 16 s |
| S7 | Video call | Alice video-calls Bob: she sees herself while it rings, then Bob answers and his face fills her phone with hers in the corner. She shrinks the call and walks on with it in the corner of the screen; Bob flips to his back camera. Two players. | 18 s |

S1 also makes the best thumbnail for the whole family of mods.

## BlockTech (T)

Installed: BlockPhone and BlockTech.

| ID | Clip | Script | Time |
|---|---|---|---|
| **T1** (hero) | Security camera | Side by side: on the left, the camera on the house wall seen from the street; on the right, the phone feed. Turn it in the feed, and the head turns on the wall. A zombie walks in, and the motion alert pops up. | Dusk, 8 s |
| T2 | Printing a poster | In the Print app pick a photo and 2×2; preview, Print. Four maps come out of the printer; put them in item frames on a wall, and the poster appears. | 8 s |
| T3 | Pet cam | Use a MinePro on a tamed dog, and it's on its head. Open the MinePro app, tap the dog, then watch from its head as it runs after you through the grass. | 7 s |
| T4 | Wear and record | Put the MinePro on, press F7, the REC light shows, walk off. Then the video plays in the Gallery, without the REC light. | 7 s |

## Spy Tech (X)

Installed: BlockPhone, BlockTech and Spy Tech. Attacker Alice; target Bob, side by side where Bob's reaction matters.

| ID | Clip | Script | Time |
|---|---|---|---|
| X1 | Jailbreak | Home screen with Security. Right-click the GhostNet Chip: a sound and a message, and Security becomes GhostNet. | 5 s |
| X2 | Planting a bug | Side by side. Alice presses G: dark edges and markers on Bob's phone and a camera. She looks at Bob and picks Plant bug, and the ring fills. On Bob's side, the red "someone is getting into your phone" warning. Access granted. | 8 s |
| X3 | Eyes | From GhostNet, open Eyes on Bob: Alice's screen shows Bob's view as he mines. Switch to Track: the marker through the wall. | 7 s |
| X4 | Camera hop | Hijack a camera, look through it, and spot a second camera across the street. Hack it through the first and jump to it. | 8 s |
| X5 | Paper storm | Paper storm on a printer: junk pages fly out every half second and pile up. | 5 s |
| X6 | Self-destruct | Self-destruct on a wall camera: it sparks and beeps, then blows a hole in the wall. | 6 s |
| **X7** (hero) | Satellite strike | Open the map, aim at the field, set the size to 10, Fire. Cut to the field from a hill: the red ring and the beam come down, the countdown runs, impact, and the smoking crater with fires. | Day, 8 s |

X7 is the most eye-catching clip of all; use it on the Spy Tech page and in any announcement post.

## BlockBank (B)

Installed: BlockPhone and BlockBank.

| ID | Clip | Script | Time |
|---|---|---|---|
| **B1** (hero) | ATM | Right-click the ATM, Pay in all emeralds (a stack and a block). Open Bank: the balance has gone up and the payment is first. | 6 s |
| B2 | Sending money | Side by side: Alice sends Bob 25 with "for the horse". Bob's phone pops up a notification and his balance goes up. | 6 s |
| B3 | Paying a villager | Open a librarian's trades, put the phone in the emerald slot, the trade appears, shift-click three times, and the balance drops. | 6 s |

## BlockCasino (C)

Installed: BlockPhone, BlockBank and BlockCasino. The cards and the wheel are random, so record a few rounds and keep the best one (a win for C1).

| ID | Clip | Script | Time |
|---|---|---|---|
| **C1** (hero) | Blackjack | Bet chips, Deal: the villager reaches for the shoe and flicks the cards. Hit, Stand, and the dealer turns its card and busts. It shakes its head; the winnings count up. | 8 s |
| C2 | Roulette | Drop chips on red and on 17, Spin: the ball runs round and lands, and the winning chips light up. | 7 s |
| C3 | Tables with friends | Side by side: Alice opens a table and invites Bob. His notification arrives and he joins. Both bet, with two chip colours on the felt, and spin. | 8 s |

---

## Order of work

1. Build the showcase world once and save it.
2. Film one clip from each mod's hero (P1, S1, T1, X7, B1, C1) and check the quality before doing the rest.
3. Film the remaining clips, mod by mod, in the release order.
