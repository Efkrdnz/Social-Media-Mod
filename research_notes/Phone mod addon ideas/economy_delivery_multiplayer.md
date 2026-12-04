# BlockPhone addon ideas: Economy, Shopping/Delivery, Banking, Claims/Server and Multiplayer

Scope: ideas for BlockPhone (Fabric 1.21.1) addon apps, both compatibility addons for existing mods and original standalone apps. Research done Dec 2026. Two sites (createmod.com, mintlify.wiki Create docs) could not be fetched because this session's network blocked them. Mod facts below come mostly from Modrinth/CurseForge listings seen through search snippets. Check the actual jars before building against any API.

## 1. Economy/shop mods on Fabric 1.21.1: which have APIs a phone app could use?

### Takeaway
No single economy mod dominates Fabric 1.21.1. The safest design is for BlockPhone's wallet/bank app to define its own small "currency provider" interface, then ship adapters for (a) Patbox's Common Economy API, (b) Numismatic Overhaul, (c) Impactor-style server economies, and (d) a built-in item/coin fallback. Lightman's Currency's Fabric version is effectively abandoned, and Create 6's shop system is not officially on Fabric 1.21.1.

### Cited Findings
- **Numismatic Overhaul** (Wisp Forest / glisco) has Fabric 1.21.1 builds: CurseForge shows a 0.3.5 Fabric file for 1.21.1 dated Sep 21, 2025, and Modrinth lists 0.3.4+1.21 with a sources jar. I found no official API docs; the CurseForge page sends questions to the Wisp Forest Discord. — [CurseForge NO file](https://www.curseforge.com/minecraft/mc-mods/numismatic-overhaul/files/7019285); [Modrinth NO 0.3.5+1.21](https://modrinth.com/mod/numismatic-overhaul/version/0.3.5+1.21?dep=1)
- The "Numismatic Currency" addon bridges NO into other economies through **OctoEconomyApis** and registers the currency ID `numismatic-overhaul:currency`. This is a precedent for treating NO as a pluggable currency. — [CurseForge Numismatic Currency](https://www.curseforge.com/minecraft/mc-mods/numismatic-currency)
- A NeoForge fork, "Numismatic Overhaul: Neoforged", exists with villager-trade fields (max_uses, xp, price_mult). It is NeoForge only. — [Modrinth NO Neoforged](https://modrinth.com/mod/numismatic-overhaul-neoforged)
- **Lightman's Currency**: the Fabric port stopped getting updates at 1.21 ("As of 1.21, LC Fabric will no longer receive any more updates"). Modrinth still lists Fabric 2.2.3.x builds covering 1.21–1.21.1; the last one I found is 1.21-2.2.3.5 from Oct 16, 2024. Modrinth also warns that Fabric features don't match the Forge version. — [CurseForge LC Fabric](https://www.curseforge.com/minecraft/mc-mods/lightmans-currency-fabric); [Modrinth LC 1.21-2.2.3.5](https://modrinth.com/mod/lightmans-currency/version/1.21-2.2.3.5)
- **Patbox Common Economy API / Common Protection API**: "Common Bridge" describes itself as adding providers for many mods so the Common * APIs (economy and protection) can be safely used by modders. I did not find Patbox's own project page or a confirmed 1.21.1 build in this session. — [CurseForge Common Bridge](https://www.curseforge.com/minecraft/mc-mods/common-bridge)
- Savs Common Economy claims full Common Economy API support and integrates with Universal Shops, Mob Money, and other compliant mods, but it targets 1.21.10/1.21.11 and 26.1, not 1.21.1. — [MinecraftBible Savs Common Economy](https://minecraftbible.com/mods/project/savs-common-economy)
- Other Fabric economy mods for 1.21.1: **Common-Eco-Fabric** (1.21–1.21.1, "server-side API for creating a full-fledged economic system") and **Economy (Fabric)** (1.21–1.21.9). — [MetaMods Common-Eco-Fabric](https://metamods.net/en/mods/common-eco-fabric); [Modrinth fabric-economy](https://modrinth.com/mod/fabric-economy)
- **Universal Shops** (Patbox) is a server-side Fabric trade-shop mod that also works in singleplayer, listed for 1.21.x. It can use the Common Protection API for container checks. — [Modrinth Universal Shops](https://modrinth.com/mod/cnIatHrN)
- **Impactor** is a common Fabric server economy (popular with Cobblemon servers). PlayerShop (Fabric 1.21.1) advertises compatibility with "Impactor / CobbleDollars / Vaults / PebbleEconomy", and SkiesShop and Ultrashop also list Impactor support. — [CurseForge PlayerShop](https://www.curseforge.com/minecraft/mc-mods/playershop/files/7546456); [Modrinth SkiesShop](https://modrinth.com/mod/skiesshop); [Modrinth Ultrashop](https://modrinth.com/mod/ultrashop)
- **Create 6.0** (Feb 28/Mar 1, 2025) is Forge 1.20.1 and NeoForge 1.21.1. The official Create Fabric fork has not released 1.21.1. An unofficial "Create-UfoPort" claims 1.21–1.21.1 Fabric; "Create Fly" targets 1.21.8+ and 26.x. — [Modrinth Create 6.0.0](https://modrinth.com/mod/create/version/5vscABRG); [Modrinth Create Fly](https://modrinth.com/mod/create-fly); [GitHub Create-UfoPort](https://github.com/vlad250906/Create-UfoPort)

### Inferences
- **Plugin analogues** (EssentialsX/Vault/ChestShop/QuickShop/Jobs) are Bukkit/Paper only. On pure Fabric, the "Vault" role falls to Common Economy API, Impactor, or OctoEconomyApis. A BlockPhone "Wallet" API with adapters is the Fabric-native answer, and it is a selling point on its own ("phone works with whatever economy your server runs").
- **Phone-app ideas from this space:**
  - **Wallet**: shows the balance from the active provider, plus physical coins in inventory (NO coins, LC coins). Tap-to-pay at a "Card Reader" block using the phone as a contactless card, so you can pay at shops without carrying coin stacks.
  - **Shops Finder / "Maps: Shops layer"**: indexes Universal Shops / PlayerShop / chest-shop blocks (server side) and shows them as pins in BlockPhone Maps with stock and price. You still walk there to buy; the phone just finds it. Low balance risk, high value on servers.
  - **Price Tracker / "Stonks"**: logs historical sale prices from shop transactions and shows a chart per item ("diamond price this week"). Purely informational.
  - **Villager Market**: a read-only catalog of villagers you have traded with (location, profession, current trades, restock status) recorded when you open their trade UI. It does not let you trade remotely, which preserves survival. It ties into Maps "saved places".
- Avoid building on Lightman's Currency for Fabric (dead port). Numismatic Overhaul is the best "physical coins + Fabric 1.21.1" target.

### Gaps
- Could not verify a Fabric 1.21.1 build of Patbox's Common Economy API or read its interface, nor Impactor's Fabric 1.21.1 API shape. Check Patbox's GitHub/Modrinth directly.
- No official NO API docs found; inspect the sources jar.

## 2. Precedents for delivery/mail, and how Create 6 logistics could back an "Amazon" app

### Takeaway
Fabric 1.21.1 already has several mail mods (Pigeon Express, Fabric Mail, Ender Mail Reborn, Envelope) that prove physical couriers and mailboxes are an accepted Minecraft pattern. Create 6's package system (packager → addressed cardboard package → frogport/postbox, with stock tickers to request items) is the ideal backend for an "order from my own warehouse" app, but it is NeoForge-only on 1.21.1. BlockPhone would need its own courier/mailbox system, with Create support only if a Fabric port appears.

### Cited Findings
- Create 6.0 added the packager, re-packager, cardboard packages, package frogport, package postbox, stock link and stock ticker, among other blocks. — [Modrinth Create 6.0.0 changelog](https://modrinth.com/mod/create/version/5vscABRG)
- Per a community summary: frogports receive packages over chain conveyors and postboxes receive them by train; each port needs a unique address for routing and can take filters; the stock ticker monitors stock against target levels and can be linked for automatic replenishment or manual requests. (Search snippet of a community wiki, not the official wiki; verify in game.) — [mintlify Create packaging-system (unfetchable here)](https://mintlify.wiki/Creators-of-Create/Create/mechanics/logistics/packaging-system)
- Create table cloths can act as shops with "wares" and a price-tag item and count; the CC:Tweaked integration exposes `getWares()`/setters, so shops are scriptable. — [CC:Tweaked/Create table cloth docs](https://birbirl.github.io/wiki/users/cc-tweaked-integration/logistics/table-cloth)
- Addons extend Create logistics, for example "Create: Mobile Packages" (portable/drone-style package delivery) and "Create: Additional Logistics". — [Modrinth Create Mobile Packages](https://modrinth.com/mod/create-mobile-packages); [CurseForge Create Additional Logistics](https://www.curseforge.com/minecraft/mc-mods/create-additional-logistics)
- **Pigeon Express** (Fabric, Java 21, alpha): an envelope with 9 attachment slots for signed books and items, and you can address offline known players. — [CurseForge Pigeon Express](https://www.curseforge.com/minecraft/mc-mods/pigeon-express)
- **Fabric Mail**: server-side; messages to offline players delivered on login, plus `/mail parcel` to attach an item. — [Modrinth fabric-mail](https://modrinth.com/mod/fabric-mail)
- **Ender Mail Reborn** (1.21.1, works on Fabric): pack items, stamp packages with coordinates or a named locker, and an Ender Mailman entity delivers them. — [CurseForge Ender Mail Reborn](https://www.curseforge.com/minecraft/mc-mods/ender-mail-reborn)
- **Envelope** has a Fabric 1.21.1 file (0.6.0, April 2026) with letters, packages and pigeons. — [CurseForge Envelope](https://www.curseforge.com/minecraft/mc-mods/envelope/files/7936828)
- **Bountiful** Fabric has a 1.21.1 beta (8.0.0-beta.2, Apr 13, 2026), requires Kambrik + Fabric Language Kotlin, and is needed on client and server. Decrees theme bounty boards (up to 3 per board), and decree config can affect wandering-trader stock. — [CurseForge Bountiful Fabric](https://www.curseforge.com/minecraft/mc-mods/bountiful-fabric)

### Inferences
- **"BlockDrop" / "Mazon" (Amazon-style app), core loop:**
  1. **Catalog sources** (pick one or more, configurable): (a) *Server Shop*: admin-defined catalog with prices from the Wallet provider; (b) *Player Marketplace*: players list items they physically deposit into a "Seller Depot" block (stock is real items, not duplicated); (c) *Villager Outlet*: a "Trading Post" block next to employed villagers exposes their current trades; ordering consumes real restocks; (d) *Create Warehouse* (if Create is present): the order becomes a stock-ticker request and is routed to your frogport/postbox address.
  2. **Delivery target**: a craftable **Mailbox block** registered in Maps as a saved place (one address per mailbox, like Create's addresses). No mailbox means no delivery, so there is never delivery straight into your inventory.
  3. **Fulfilment**: a visible **courier**. Options: a villager/"Postman" mob that physically walks or rides (can be killed or robbed, which creates PvP/PvE stakes), a **delivery drone/phantom-like flyer** for late-game, a **minecart/rail "Post Line"** players build, or "Pigeon post" for small parcels (1–9 slots, like Pigeon Express).
  4. **Tracking screen**: live ETA on the Maps app, notification "Your order is 200 blocks away", "Delivered to Home Mailbox", photo-proof of delivery using the Camera API (a funny gimmick).
- **Balancing levers**:
  - Delay scales with distance (for example 1 s per 4–8 blocks, plus a fixed handling time) and dimension (no Nether/End delivery, or a big surcharge).
  - Shipping fee scales with weight/stack count; express tier costs extra.
  - Range limit: a Post Office block or "cell tower" coverage needed; out-of-range mailboxes can't receive.
  - Catalog gating: only items someone has *produced* (player stock or villager restocks); the admin catalog defaults to commodities, not end-game loot. No creative duplication.
  - Couriers have finite carrying capacity and can fail (mobs, weather, lava).
  - Return/refund flow with a restocking fee.
  - Config presets: "Survival-friendly" (slow, expensive, player-stock only) vs "RP server" (fast, admin catalog).
- **Other delivery-flavoured apps:**
  - **Post / Mail app**: send letters (BlockSocial Messages + item attachments) via the mailbox network; reads offline mail. Compat adapters for Fabric Mail / Pigeon Express / Envelope.
  - **Ender Courier**: player-to-player parcel with a courier entity, in the style of Ender Mail Reborn. The phone app picks the recipient from the Contacts list instead of typing coordinates.
  - **Food delivery ("Uber Eats", Farmer's Delight compat)**: players run "restaurants" (a Kitchen Counter block stocked with FD meals). Others order; a nearby player with the Courier app accepts the job and gets a tip, which turns delivery into player-run gig work rather than a magic service. Farmer's Delight's Fabric 1.21.1 status was not verified here (see gaps).
  - **Create "Stock Check" app** (NeoForge-only today): view stock ticker inventories remotely and send requests to your own factory. This is the cleanest non-cheaty remote ordering, because everything you order you already own and the items still physically travel.
  - **Bounty Board app (Bountiful compat)**: browse boards you've visited (saved in Maps), see the active bounties and the time left, and get notified when a board you track refreshes or a bounty is about to expire. Completion still happens at the board.

### Gaps
- Could not fetch official Create 6 docs (createmod.com / wiki blocked). Details like the Stock Keeper and Shopping List mechanics, and whether shops accept a currency item, come from training memory and are unverified: Create 6 uses table cloths with price tags and shopping lists, paid in items at a stock keeper.
- No confirmed official Create Fabric 1.21.1 release; the status of Create-UfoPort's 6.0 content is unknown.
- Did not verify Farmer's Delight (Refabricated) on Fabric 1.21.1 in this session.
- Didn't find a Fabric drone-delivery mod for 1.21.1 specifically; "Create: Mobile Packages" loader/version not confirmed.

## 3. Multiplayer/server mods: claims, teams, teleport, voice, quests

### Takeaway
The strongest multiplayer targets on Fabric 1.21.1 are Open Parties and Claims (has a public API, active 1.21.1 Fabric builds), Waystones (1.21.1 Fabric, with events for selection menus and teleports), FTB Quests + FTB Teams (1.21.1 Fabric), and Simple Voice Chat (multi-loader, big addon ecosystem). Existing SVC phone-call addons prove that "real phone calls" is a wanted feature.

### Cited Findings
- **Open Parties and Claims**: Fabric 1.21.1 builds up to at least 0.28.1/0.29.1. Its "API allows other mods or plugins to easily interact with the parties and the chunk claims, both on the server and the client side." Built-in support for FTB Teams and Argonauts parties. — [CurseForge OPAC](https://www.curseforge.com/minecraft/mc-mods/open-parties-and-claims); [Modrinth OPAC fabric-1.21.1-0.29.1](https://modrinth.com/mod/open-parties-and-claims/version/fabric-1.21.1-0.29.1)
- **Waystones** Fabric 1.21.1 (latest seen 21.1.35, adding personal aliases and groups). API additions in 1.21.1 builds include `BuildWaystoneSelectionMenuEvent` (other mods can modify the list of waystones shown) and `WaystoneTeleportEvent.Complete`. Required on client and server. — [CurseForge Waystones file](https://www.curseforge.com/minecraft/mc-mods/waystones/files/8363892); [Modrinth Waystones 21.1.33+fabric-1.21.1](https://modrinth.com/mod/waystones/version/21.1.33+fabric-1.21.1?dep=1)
- **FTB Quests (Fabric) 1.21.1** builds exist up to 2101.1.20 (per-team stages; needs FTB Teams ≥2101.1.8). — [CurseForge FTB Quests Fabric](https://www.curseforge.com/minecraft/mc-mods/ftb-quests-fabric/files/7324135)
- **Simple Voice Chat** is available for Fabric, NeoForge, Forge, Quilt and Bukkit-family servers, with a public API and a large addon ecosystem. — [GitHub simple-voice-chat](https://www.github.com/henkelmax/simple-voice-chat); [Modrinth SVC](https://modrinth.com/plugin/simple-voice-chat)
- Existing SVC phone addons: **RP Voice Additions** (direct calls by name or phone number, persistent phone numbers, private receiver mode; targets 1.21.8 Fabric, not 1.21.1) and **Simple Phone Call** (call/answer/decline/hang-up commands, ring sound, 30 s auto-cancel). — search results via [Modrinth SVC addon collection](https://modrinth.com/collection/m4J6DQJK)
- Fast Travel Waypoints (Fabric 1.21.1) lets you pick and teleport to waystones from Xaero's World Map, a precedent for "teleport from a map UI". — [CurseForge Fast Travel Waypoints](https://www.curseforge.com/minecraft/mc-mods/fast-travel-waypoints/files/8258331)

### Inferences
- **Phone (calls) app, SVC compat**: dial contacts from BlockSocial; ringing with a vibrate animation and ringtone; accept → a private SVC group between the two players regardless of distance. Balance: needs "signal" (a cell tower block or Y-level/dimension limits, no signal underground or in the Nether), costs battery. Voicemail = a recorded SVC clip, if the API allows audio capture (unverified). Conference calls = SVC groups. Since RP Voice Additions targets 1.21.8, a 1.21.1 BlockPhone version fills a real gap.
- **Claims app (OPAC / FTB Chunks / Flan adapters)**: a Maps overlay of claimed chunks, your party's claims, a claim-count budget, trust/untrust players from Contacts, and alerts ("Steve entered your claim"). Real estate twist: **"Zillow"/Realty app**: list a claimed plot for sale or rent with the Wallet; buying transfers claim ownership (needs the OPAC API's ownership-transfer support, unverified), with rent auto-charged weekly and eviction on non-payment.
- **Parties/Teams app**: create and join an OPAC/FTB Teams party, party chat goes to Messages, member locations show on Maps (opt-in), and the party's shared waypoints sync.
- **TPA app**: send a teleport request to a contact; the recipient gets a notification with accept/deny. Balance: costs XP/currency or an "ender pearl charge", has a cooldown, and is disabled in combat. With Waystones installed it becomes a **Waystones Navigator** (a list of discovered waystones on Maps; use the selection-menu event to add a "teleport via phone" source only when standing at a waystone or holding a warp scroll, so the phone is never a free warp stone).
- **Quests app (FTB Quests / Heracles)**: shows the quest tree on the phone, pins a tracked quest to the lock screen, gives team-progress notifications, and "share completion to Blockgram". Heracles's Fabric 1.21.1 status was not verified.
- **Emergency / "911" app**: an SOS button broadcasts your coordinates and health to party members and Contacts, pings their Maps app, and starts a call if SVC is present. Cooldown to prevent spam. **Find My Phone**: locate your dropped/stolen phone item (death chest finder too, showing your last death point on Maps).
- **Events/Calendar app**: server admins (or players) schedule events (build contest, PvP night, market day). They appear in a Calendar, send reminder notifications, and the RSVP list shows in Messages. Pairs with in-game day counters and real-time timestamps.
- **Auction House app**: timed auctions where listed items are held in escrow by the server; the winner gets the item via Mailbox delivery (reusing the delivery system). Bids use the Wallet provider. Notification when outbid.
- **Job Board / Gigs app**: player-posted contracts ("bring me 64 oak logs, pay 50 coins", "build me a house"), with escrowed payment and accept/complete flows. The courier role from the delivery app is just one gig type. Bountiful compat lists NPC bounties next to player gigs.
- **Discord bridge**: show server Discord channel messages in the Messages app, if a bridge mod is present. Not researched in this session; listed as an idea only.

### Gaps
- FTB Chunks and Flan Fabric 1.21.1 availability and APIs were not verified in this session. Heracles/Odyssey Quests 1.21.1 Fabric was not verified either.
- SVC API capabilities for programmatic groups or audio capture (voicemail) were not checked against docs.
- No Discord-bridge mods (e.g., Discord Integration / dcintegration) were verified for Fabric 1.21.1.

## 4. Real-phone apps that would actually be fun in Minecraft (banking, rides, news, etc.)

### Takeaway
The apps most likely to work are ones that create *interaction between players* or *information* (where things are, what's happening) without replacing physical survival actions. Banking, gig work, auctions, ride-hailing with real mounts, and news feeds fit. Instant teleport, infinite storage and instant buying break the game and should be gated.

### Cited Findings
- Recent phone mods (e.g., MikasRevs Phone) already market "multiplayer messages, social apps, GPS features", so social messaging alone is no longer a unique differentiator. — [CurseForge MikasRevs Phone](https://www.curseforge.com/minecraft/mc-mods/mikasrevs-phone)
- The older "Smartphone" mod added gimmick apps like Wallpaper and a "For Reddit" app (browse the Minecraft subreddit). — [CurseForge Smartphone](https://www.curseforge.com/minecraft/mc-mods/smartphone)

### Inferences (idea list)
- **Bank app**: deposit/withdraw at an ATM/Bank block (physical coins ↔ balance); transfers to Contacts; **loans** with interest charged per in-game day and collateral (a claimed chunk or an item held in escrow); **savings interest**; transaction history. With no economy mod present, the bank can use emeralds as the currency. Balancing: withdrawals only at ATMs, transfers allowed anywhere.
- **Stock market ("Villager Exchange")**: tradeable "shares" in village professions or player-run companies. Prices move with real server activity (trades made per profession, items sold on the marketplace). It is an informational/speculation minigame and keep payouts small.
- **Ride-hailing ("Uber, but horses")**: request a ride; nearby players with a mount, boat or minecart accept, and the app shows the pickup on Maps; the fare is paid via Wallet; rating system. A solo fallback is a "Horse Whistle" style feature that calls *your own* tamed horse to you within range (some mods already do whistles), never spawning a new mount.
- **Weather app**: forecast of the next rain/thunder using the world's weather timers (server-side), plus moon phase (relevant for slime spawns and mob difficulty). Cheap and useful. Moderately spoilery, so it could be configurable.
- **News app**: an auto-generated server feed ("Alex defeated the Ender Dragon", "New shop opened at spawn", "Auction ended: Netherite Sword"). Admin posts, and players can write Blockgram-like articles. Hooks into advancements and the delivery/auction systems.
- **Friends / "Find Friends"**: opt-in location sharing on Maps, with last-seen and online status.
- **Dating app** is probably not a fit for a broad audience. A "Looking for Group" app (find people for a raid, dungeon or build) fits better.
- **Health app**: shows hunger/saturation, steps walked (stats), sleep, and potion timers. Low effort, uses vanilla stats.
- **Pet tracker**: lists your tamed animals with their last known location on Maps (recorded when loaded), and notifies you when a pet dies.
- **Farm Monitor**: crops planted near a registered "Farm" saved place report their growth % when the chunk is loaded. Needs a sensor block to avoid omniscience.
- **Recipes / Wiki app**: in-game browser pages for recipes, hooking into REI/EMI if present.

### Gaps
- No usage data on which phone features players actually use most; these are design inferences.

## 5. What players say about existing phone mods (liked/criticized)

### Takeaway
I could not retrieve Reddit/forum threads in this session (search didn't return them), so there is no sourced sentiment. What I can confirm is the lineage: MrCrayfish's Device Mod was 1.12.2 and discontinued, and it continues through community forks, which signals lasting demand for in-game computers and phones.

### Cited Findings
- The original MrCrayfish Device Mod was for 1.12.2 and discontinued; "MrCrayfish Device Mod Continued" is an unofficial community fork. — [CurseForge MCDM Continued](https://www.curseforge.com/minecraft/mc-mods/mrcrayfish-device-mod-continued)
- Ultreon's "Devices Mod" fork targets 1.19.3/1.20.1 on Forge, NeoForge and Fabric, credits MrCrayfish, and includes features like a GitWeb site application, an in-game web analogous to BlockPhone's in-game web. — [GitHub Ultreon devices-mod](https://github.com/Ultreon/devices-mod)
- Many phone mods compete on Modrinth/CurseForge: Smartphone, mPhone, PixelPhone, iCraft, DigiTech, MikasRevs Phone, and Phone: MC-Device. — [Modrinth mphone](https://modrinth.com/mod/mphone); [Modrinth pixelphone](https://modrinth.com/mod/pixelphone); [Modrinth icraft](https://modrinth.com/mod/icraft); [CurseForge Phone: MC-Device](https://www.curseforge.com/minecraft/mc-mods/phone-mc-device)

### Inferences
- With a crowded field of "phone with messages + GPS" mods, BlockPhone's differentiator is its **addon API plus gameplay-meaningful apps** tied to real mods (economy, claims, voice, Create). MCDM's long life through forks suggests that an extensible app platform (MCDM had a developer API for apps) is what keeps a phone/computer mod alive.

### Gaps
- No sourced Reddit/forum sentiment collected (r/feedthebeast, r/Minecraft, r/admincraft threads not surfaced by search). A follow-up should search Reddit directly or read the CurseForge comment sections of Smartphone and MCDM Continued.
