# BlockPhone + BlockSocial + BlockBank + BlockCasino

A pixel-art phone for Minecraft (Fabric 1.21.1), with a social media add-on, a bank add-on and a casino add-on for it.

- **BlockPhone** (`phone/`): camera, gallery, notes, maps with a coordinate saver, a real browser and an in-game web. Other mods can add apps.
- **BlockSocial** (`social/`): Blockgram (share photos, like, comment), Messages (chat with players of your world) and BlockWeb (make little websites). Everything is saved in the world, no outside service.
- **BlockBank** (`bank/`): a bank account in emeralds, ATMs, transfers between players, and paying villagers with your phone. A separate mod that needs BlockPhone (not BlockSocial).
- **BlockCasino** (`casino/`): blackjack against a villager dealer and European roulette, alone or at tables with friends, plus Texas Hold'em poker with friends, played with your BlockBank money. A separate mod that needs BlockPhone and BlockBank.

Status: early development. Working: the phone item, home screen, app API, **Camera** (zoom, filters, selfie), **Gallery** (photos and screenshots, viewer, photo details), the **phone in hand** with a live screen and a minimap, **Maps** with saved places, **Notes**, **Settings** (wallpapers, notifications), the **App Store**, **Browser** (the real web, with the MCEF mod), **Blockgram**, **Messages** and **BlockWeb**. Want to make your own apps? See [docs/ADDONS.md](docs/ADDONS.md). See [docs/DESIGN.md](docs/DESIGN.md) for the plan.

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
| Left or right click | Take a photo |
| Mouse wheel | Zoom |
| R | Selfie on/off (arm held out, GTA style; turn your head to move the phone around you) |
| V | Next filter |
| G | Open the Gallery |
| Esc | Back to the phone |

All keys can be changed under *Options → Controls → Key Binds → BlockPhone*. Photos are saved in `.minecraft/blockphone/photos/`, with their details (time, place, biome, seed, ...) in a JSON file next to each. Coordinates and seed are private by default when posting.

## Your phone

- **Wallpaper**: Settings > Wallpaper. Pick a built-in picture, a colour, or one of your own photos or screenshots. Resource packs and mods can add more pictures.
- **Home screen**: drag icons to move them on the big phone. On the phone in hand, hold **Enter** on an app to pick it up, move it with the arrow keys, and press Enter or Backspace to put it down. The **App Store** lists every app your installed mods add; **Get** puts one on your home screen and **Remove** takes it off. Settings and the App Store always stay.
- **Notes**: tap **+** to write; the first line is the title. Notes save as you type and are kept on your computer (`blockphone/notes.json`), so they are the same in every world. In a note, the pin keeps it at the top, the book icon turns it into a written book in your inventory (costs one book in survival), and the bin deletes it (tap twice). On the phone in hand, Notes lists your notes; Enter reads one, Up and Down scroll.
- **Notifications**: Settings > Notifications turns pop-ups off per app, or all at once with Do Not Disturb.

## Blockgram and Messages

Open **Blockgram** on the phone and tap **+** to post a photo from your Gallery. Write a caption and tick the photo details to share; coordinates and seed start unticked. Tap the heart to like, the bubble to comment, **i** to see shared details. Tap a name to see that player's profile and follow them; the **Following** tab shows only posts from people you follow. The person icon opens your own profile, where you can write a bio.

Open **Messages** and tap **+** to write to anyone who has joined the world, online or not. New messages pop up as a notification and show as a badge on the app icon.

Posts and messages are stored in the world (`<world>/data/blocksocial.dat` and `<world>/blocksocial/images/`), so the server needs BlockSocial too. Works in single player, LAN and on servers.

## Browser

The **Browser** is a real web browser (Chromium) on your phone. It needs the **MCEF** mod (on Modrinth and CurseForge) installed next to BlockPhone; without it the app says what to install. The first time the game starts with MCEF, it downloads Chromium (about 100 MB).

Type in the bar at the top to search (Google by default; DuckDuckGo and Bing in the app's settings) or to go to an address. Click and type in pages as on a computer; scroll with the mouse wheel. The top bar has back, forward, reload, bookmark, the start page and back to the phone; the start page shows shortcuts, bookmarks and recent pages. Sites get their phone versions and are zoomed to fit; that can be turned off in settings, where you can also clear history and sign out of all sites.

Opening the Browser turns the phone on its side and zooms in until the browser fills your screen; closing it (Escape, or the phone button at the top right) turns it back. Pages keep running when you close the Browser: a video keeps playing on the phone in your hand, which is held sideways for it, so you can watch while you walk around. In hand, Enter plays or pauses, Up and Down scroll, Left and Right go back and forward, Backspace puts the page away, and right-click opens it full screen again. Leaving the world closes the page. Bookmarks and history are saved on your computer in `blockphone/browser.json`.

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

## BlockBank

Open **Bank** on the phone to see your balance and every payment, newest first. It updates live.

<img src="docs/images/blockbank/bank_app.png" height="300" alt="The Bank app"> <img src="docs/images/blockbank/atm.png" height="300" alt="The ATM"> <img src="docs/images/blockbank/pay_villager.png" height="300" alt="Paying a villager with the phone in the trade slot">

- **ATM**: craft one (a row of iron ingots on top, glass pane, emerald, glass pane in the middle, iron ingot, redstone, iron ingot at the bottom; or find it in the Functional Blocks tab), place it and right-click it. **Pay in** a number of emeralds, **Pay in all emeralds** (emerald blocks count as 9), or **Take out** emeralds. You have to stand at the ATM.
- **Send**: tap Send, pick anyone who has joined the world (online or not), type an amount and an optional note. They get a notification on their phone.
- **Pay villagers by phone**: in a villager's trade screen, put your phone in the slot where the emeralds go. If your account has enough, the trade appears and taking it takes the emeralds from your account; the phone stays in the slot, so shift-click buys again until the money runs out. Trades that also need an item (like a book) take it from the other slot as usual. Picking another trade in the list keeps the phone in the slot.
- **Phone in hand**: the Bank shows your balance and latest payments; Up and Down scroll, Enter refreshes.
- **Commands**: `/bank balance` for everyone; operators also have `/bank balance <player>`, `/bank add|take|set <players> <amount>`.

Accounts are saved in the world (`<world>/data/blockbank.dat`), so the server needs BlockBank too. Works in single player, LAN and on servers.

## BlockCasino

Open **Casino** on the phone and it turns sideways and fills the screen, like the Browser. Pick a table in the lobby; your bank balance is at the top right. Back (the arrow or Esc) goes to the lobby, and from the lobby closes the Casino.

<img src="docs/images/blockcasino/lobby.png" width="420" alt="The Casino lobby"> <img src="docs/images/blockcasino/blackjack.png" width="420" alt="Blackjack with the villager dealer"> <img src="docs/images/blockcasino/blackjack-insurance.png" width="420" alt="Insurance offered on a dealer ace"> <img src="docs/images/blockcasino/blackjack-split.png" width="420" alt="A pair of eights split into two hands"> <img src="docs/images/blockcasino/roulette.png" width="420" alt="Roulette"> <img src="docs/images/blockcasino/rooms.png" width="420" alt="Tables with friends"> <img src="docs/images/blockcasino/poker.png" width="420" alt="Poker with friends"> <img src="docs/images/blockcasino/blackjack-friends.png" width="420" alt="Blackjack with friends"> <img src="docs/images/blockcasino/roulette-friends.png" width="420" alt="Roulette with friends">

- **Blackjack**: a villager in a red croupier's cap deals at a C-shaped table. Its hands rest on the felt; for each card it reaches to the shoe, takes one and flicks it to its place, turns its hole card over by hand, and its eyes follow the cards. It shakes its head when you win. Click the chips to make your bet (right-click takes one off), then **Deal**, and **Hit**, **Stand**, **Double** or **Split**. Six decks, the dealer stands on all 17s and peeks for blackjack, blackjack pays 3 to 2, double on your first two cards.
  - *Splitting*: any two cards of the same value (a jack and a king too) split into two hands, each with a bet the size of the first, up to four hands. The hands lie side by side and are played from the left; each gets its second card when its turn comes, with its total underneath (edged in gold for the one being played). You can double after a split. Split aces get one card each, and a 21 after a split pays even money, not 3 to 2. At the end each hand shows its own result.
  - *Insurance*: when the dealer shows an ace you are asked first: insure for half your bet, or not. Insurance pays 2 to 1 if the dealer has blackjack, so it covers the hand you lose; otherwise it is lost and the hand plays on. The dealer only looks under the ace once you have answered. It isn't offered when you have blackjack yourself. Close the Casino in the middle of a hand and it is still there when you come back; leave the server and the hand is played out as if you stood, and anything you won is paid.
- **Roulette**: European, one zero. Drag a chip from the tray onto the table, or pick one and click where it goes (right-click takes it off), then **Spin**. Where the chip would land, the numbers it covers are edged in gold and the line under the board says what the bet is and pays ("Corner 17-18-20-21 · pays 8 to 1").
  - *Inside bets*: on a number 35 to 1; on the line between two numbers, a split, 17 to 1; where four numbers meet, a corner, 8 to 1; on the bottom edge under a column of three, a street, 11 to 1; where two streets meet on that edge, a six line, 5 to 1. By the zero: the splits 0-1, 0-2 and 0-3 (17 to 1), the trios 0-1-2 and 0-2-3 (11 to 1), and the first four 0-1-2-3 at the bottom corner (8 to 1).
  - *Outside bets*: a dozen or column 2 to 1, red/black, odd/even and 1-18/19-36 even money; zero loses them.
  - **Rebet** puts the last spin's chips back.
- **Tables with friends**: from the lobby, start a blackjack or roulette table, open to anyone on the server or only to the friends you invite (**Invite** at the table lists who is online; they get a phone notification and a badge on the app). The rooms page lists the tables you can join, invitations first.
  - *Blackjack* seats five round the C of the table, all against the same dealer, who reaches to every seat. Everyone bets, and the cards come out once all have bet, or 15 seconds after the first bet. When the dealer shows an ace, everyone first has 10 seconds to take insurance or not. Each player then has 25 seconds for their turn (they stand if the clock runs out), and can split and double as at the solo table; split hands sit side by side at the seat, smaller. Then the dealer plays, and each seat shows what it won.
  - *Roulette* takes up to eight players on one wheel, each with their own chip colour, and everyone sees everyone's chips. The wheel spins 20 seconds after the first chip goes down, or when the host presses **Spin now**.
  - *Poker* is no-limit Texas Hold'em for two to six players, with blinds of 1 and 2. The villager deals from a deck on the felt, and each seat shows the player's face, chips and last move. Buy in for 40 to 200 from your bank when you sit down; what's in front of you goes back to the bank when you get up. A hand starts whenever two players have chips. On your turn you can fold, check or call, raise (use − and +, or scroll over the button), bet half the pot or the pot, or go all in. You get 25 seconds; if time runs out you check when you can, otherwise you fold. Side pots, split pots and the minimum-raise rule work as in a casino. At the showdown the hands still in are turned over and named ("Full house, Kings over Nines"), and the pot slides to the winner. The top left always shows what your own cards make. Getting up in the middle of a hand folds it, and your chips are cashed out.
  - Getting up (back or Esc) gives back a bet that hasn't been played yet. A blackjack hand already dealt stands and is still paid, even if you leave the server. Closing the phone keeps your seat, and opening the Casino again takes you back to the table. The host role passes on when the host leaves, and the table closes when the last player goes.
- **Money**: bets come out of your bank account and winnings go back in; each shows in the Bank app's statement. Bets are 1 to 1,000 emeralds a hand (the whole roulette table counts as one).
- **Fair**: the server deals the cards (six shuffled decks, from a secure random generator) and spins the wheel. Your phone is only told a card once it is face up, so the dealer's hole card can't be read early.
- **Phone in hand**: the Casino shows your balance; right-click to play.

The server needs BlockCasino (and BlockBank) too. Works in single player, LAN and on servers.

## Build

Requires Java 21.

```bash
./gradlew build
```

Jars end up in `phone/build/libs/`, `social/build/libs/`, `bank/build/libs/`, `casino/build/libs/` and `example-app/build/libs/` (the example addon, not needed to play).

## Run in development

```bash
./gradlew :social:runClient
```

This starts Minecraft with both mods. Craft a phone (iron ingots around a glass pane, redstone and a copper ingot), or find it in the Tools tab, then hold it, and right-click for the big phone.

For the bank: `./gradlew :bank:runClient`. Its in-game tests run on a headless server with `./gradlew :bank:runGametest`, and `./gradlew :bank:runDemo` plays a scripted tour that saves screenshots in `bank/build/demo/screenshots/` (it needs a display; on a server use `xvfb-run`).

For the casino: `./gradlew :casino:runClient`, with `./gradlew :casino:runGametest` for its tests and `./gradlew :casino:runDemo` for a scripted tour that deals a hand, spins the wheel and saves screenshots in `casino/build/demo/screenshots/`.
