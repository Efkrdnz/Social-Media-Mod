<!--
Name: Spy Tech
Summary: Jailbreak your phone and hack your friends: bug their phones and see through their eyes, hijack security cameras, flood printers with junk, blow things up, and call in satellite strikes. An add-on for BlockPhone and BlockTech.
Categories: Technology, Game Mechanics, Equipment
Environment: client and server required
-->

# Spy Tech

![A satellite strike](media/X7.gif)

**Hack everything.** Jailbreak your phone with a GhostNet Chip and the whole server becomes a target: bug other players' phones and watch through their eyes, take over their security cameras, make their printers spit out junk, set devices to self-destruct, and call in satellite strikes that blow craters in the map. A Firewall Chip and a bug scan are your defence.

**Needs:** [BlockPhone](<link: BlockPhone>), [BlockTech](<link: BlockTech>) and [Fabric API](https://modrinth.com/mod/fabric-api).

---

## Jailbreak

![Jailbreaking a phone](media/X1.gif)

GhostNet isn't in the App Store. Every phone starts with a **Security** app that only protects you. Use a **GhostNet Chip** with your phone and it's jailbroken for good: GhostNet replaces Security on your home screen.

## Hack mode

![Planting a bug](media/X2.gif)

Carry a GhostNet Chip and press **G**. Everything you can hack within 32 blocks gets a marker. Look at one, press 1 to 4, and keep it in sight while the ring fills. Lose sight of it and the connection drops.

**Players' phones**: plant a bug, then

- **Eyes**: watch through their eyes, and film it.
- **Track**: see where they are through walls.
- **Ring**: their phone rings out loud.
- **Self-destruct**: the phone overheats. They get 4 seconds to throw it away.

![Through their eyes](media/X3.gif)

**Security cameras**: hijack one to watch and turn it, then hack whatever that camera sees, including the next camera. Or jam it so its owner sees only static.

![Hopping between cameras](media/X4.gif)

**Printers**: print junk, or start a paper storm until it runs out of paper.

![A paper storm](media/X5.gif)

**Pet MinePros**: tap the feed and watch from their pet's head.

Cameras, printers, MinePros and phones can all be set to **self-destruct**.

![A camera self-destructs](media/X6.gif)

## Being hacked

The moment someone starts on your phone, a warning shows how far along they are. Run or get behind a wall. With a **Firewall Chip** hacks take 2.5 times longer and you see who it is. **Scan for bugs** finds and removes every bug. Your phone keeps a log of everything that happened to your devices.

## Satellite strikes

Carry a **Satellite Uplink**, open the map in GhostNet, aim, pick the blast size and fire. Everyone nearby gets a countdown warning. Six seconds later the beam leaves a scorched crater. A strike reaches 160 blocks, needs open sky, can't hit spawn protection, and the uplink recharges for 10 minutes.

---

## Crafting

- **GhostNet Chip**: gold nuggets in the corners, redstone, and an ender pearl in the middle. One jailbreaks your phone; carry another to hack.
- **Firewall Chip**: gold nuggets in the corners, copper ingots, and a redstone torch in the middle.
- **Satellite Uplink**: a daylight detector on top, diamonds either side of a GhostNet Chip, iron ingots and a block of redstone below.

## For server owners

Everything can be tuned in `config/spytech.json`:

- `requireJailbreak: false` gives everyone GhostNet.
- `hackPlayers: false` protects players' phones but still allows device hacks.
- `satelliteStrikes`, `strikeBreaksBlocks`, `selfDestruct` and `overloadBreaksBlocks` turn off the destructive parts.
- Ranges, hack times, cooldowns, blast sizes and damage are all there too.

## More add-ons

[BlockSocial](<link: BlockSocial>), [BlockBank](<link: BlockBank>) and [BlockCasino](<link: BlockCasino>) work alongside it.
