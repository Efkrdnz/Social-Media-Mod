# Turn Fabric's biggest mods into phone apps

The best BlockPhone addons use the two things competing phones lack, **the camera with photo metadata and the Blockgram/Messages social layer**, and pair them with mods that actually run on Fabric 1.21.1. Remote-control features like PC access, teleports and storage terminals are already covered by competitors. Start with four low-to-medium-effort apps that work across many mods at once: a **Biome Collector** (Terralith, Oh The Biomes We've Gone, vanilla), a photo bestiary called **WildDex** (Naturalist, the Alex's Mobs Fabric port, any mob mod), a **Waystones Navigator**, and a **Recipes/Delight Kitchen** app (EMI and Farmer's Delight Refabricated). Then build the high-audience **Cobblemon** addon. Its packs are the largest Fabric 1.21.1 modpack audience, but Cobblemon Smartphone, Rotom Phone and MCphone already compete there. The flagship original app is an **Amazon-style "BlockDrop" delivery app** built on mailbox blocks, a visible courier and a pluggable wallet. It works without other mods. Create 6's package system would be the ideal backend, but Create has no official Fabric 1.21.1 release. The same applies to AE2, Mekanism, Iron's Spells, Ars Nouveau, Botania, Twilight Forest and Aquaculture 2: each is NeoForge-only or Fabric-via-unofficial-port on 1.21.1, so treat them as later, multiloader targets. One caveat covers the whole report: **Modrinth and CurseForge could not be fetched directly during research**. Every download count below comes from search-result snippets, some of them months old. Treat counts as rough orders of magnitude and re-check them on the live pages.

## Competitors already own PC access, teleports and storage remotes

BlockPhone enters a crowded field. Its closest rival, **MCphone, already ships on Fabric 1.21.1** with 15 built-in apps: Camera, Photos, Music, Chat, Clock, Weather, Notes, Ender Chest, Teleport Stone, Browser, Reader, Quest Book, Terminal, App Store and Settings. It has optional integrations with Waystones, MCEF, Patchouli, GuideME, FTB Quests, Immersive Engineering, and AE2, Refined Storage and Tom's Simple Storage. It also has its own Addon API and third-party apps built on it ([GitHub mcphone](https://github.com/november521/mcphone)). Around it sit **Modern Phone**, which offers messaging, calls, photos and social media on 1.21.1 for all loaders ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/modern-phone)), and **MikasRevs Phone**, which offers messages, social apps, GPS and Simple Voice Chat, but whose 1.21.1 builds are NeoForge only ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/mikasrevs-phone/files/all)). Smartphone, mPhone, PixelPhone, iCraft and Phone: MC-Device fill out the list ([Modrinth mphone](https://modrinth.com/mod/mphone); [CurseForge Phone: MC-Device](https://www.curseforge.com/minecraft/mc-mods/phone-mc-device)). Because MikasRevs Phone already advertises "multiplayer messages, social apps, GPS", **social messaging alone is no longer a differentiator**. The edge has to come from apps that do something in gameplay.

The Cobblemon niche is the most contested. **Cobblemon Smartphone** (Fabric and NeoForge 1.21.1) opens the Pokémon PC on the go with a 5-second cooldown ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/cobblemon-smartphone); [GitHub](https://github.com/RapidMesck/cobblemon_smartphone_main)). **Rotom Phone** adds a spawn checker and storage, **Box Link** is a held PC item, and **CobblePhone** handles clan management ([Rotom Phone](https://www.curseforge.com/minecraft/mc-mods/rotom-phone-cobblemon); [Box Link](https://www.curseforge.com/minecraft/mc-mods/cobblemon-box-link/install); [CobblePhone](https://www.curseforge.com/minecraft/mc-mods/cobblephone)). Cloning PC access would be a fourth entry in a three-way race. Voice calling is the opposite case. At least four independent Simple Voice Chat phone-call addons exist, but RP Voice Additions targets Fabric 1.21.8 and Mobile Networks targets NeoForge 1.21.1 ([Modrinth SVC addon collection](https://modrinth.com/collection/m4J6DQJK); [Modrinth Simple Phone Call](https://modrinth.com/plugin/simple-phone-call)). **No Fabric 1.21.1 phone clearly owns calling**, so that is an open gap.

The research also turned up a pattern behind the phone and device mods that last. MrCrayfish's Device Mod was 1.12.2 and discontinued, but it lives on through community forks, and those forks kept its app ecosystem and player-built in-game web ([CurseForge MCDM Continued](https://www.curseforge.com/minecraft/mc-mods/mrcrayfish-device-mod-continued); [GitHub Ultreon devices-mod](https://github.com/Ultreon/devices-mod)). The stickiest apps across Minecraft and GTA RP phones are **remote controls and information feeds for things in the world**, such as a light switch, a storage terminal, a garage locator or a bounty list. Cosmetic apps don't hold players the same way ([relatedrepos Light-Switch-App](https://relatedrepos.com/gh/MrCrayfish/Light-Switch-App); [GitHub qb-phone](https://github.com/qbcore-framework/qb-phone)). BlockPhone's addon API is the right foundation for this. What it needs now is first-party addons that prove it.

## Fabric 1.21.1 availability decides the target list

Most of the "most wanted" tech and magic mods moved to NeoForge for 1.21.1. That makes loader availability the first filter for any idea. Create's own wiki marks the official Fabric 1.21.1 port as **"Skipped"**. Only unofficial GitHub ports of Create 6.0.10 and 6.0.11 exist, and Create Fly starts at 1.21.8 ([Create Wiki](https://wiki.createmod.net/users/development-status); [LeDok port](https://github.com/ledokua/Create-1.21.1-fabric-unofficial); [Create Fly](https://modrinth.com/mod/create-fly)). Official AE2 for 1.21.1 is NeoForge. "AE2: Fabricated" is an unsupported fork that keeps the same mod ID, so worlds are not portable between loaders ([Modpack Index](https://www.modpackindex.com/mod/228868/applied-energistics-2-fabricated)). Mekanism is NeoForge-only and alpha on 1.21.1 ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/mekanism/files/6297061)). Modern Industrialization has been NeoForge-exclusive since 1.20.4 ([SkinMC](https://skinmc.net/project/modern-industrialization)). Content mods split the same way. **Twilight Forest, Iron's Spells, Ars Nouveau and Aquaculture 2 were found only as NeoForge on 1.21.1**, and Botania's 1.21.1 build is an unofficial NeoForge port ([Twilight Forest](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest/files/7382493/dependencies); [Iron's Spells](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks/files/5610328); [Aquaculture](https://modrinth.com/mod/aquaculture/version/2.7.17); [Botania Revived](https://www.curseforge.com/minecraft/mc-mods/botania-revived)).

| Status on Fabric 1.21.1 | Mods |
|---|---|
| **Confirmed Fabric 1.21.1** | Cobblemon 1.7.x, Naturalist, Oh The Biomes We've Gone, Terralith, YUNG's structures, Spell Engine family (Wizards, Paladins, More RPG Classes), Origins (pre-release only), Macaw's Furniture, Immersive/Skniro's Furniture, Fabric Seasons (beta), Serene Seasons Plus, Seasons API, Tide, Fish of Thieves, Refined Storage 2, Oritech, Tech Reborn, Waystones, JourneyMap, FTB Quests, EMI, Open Parties and Claims, Simple Voice Chat, Numismatic Overhaul, Universal Shops, Bountiful (beta), Envelope, Ender Mail Reborn |
| **Fabric only through a fork or unofficial port** | Farmer's Delight (Refabricated), Croptopia (Refabricated), Alex's Mobs (Fabric port, needs Citadel), Create 6 (GitHub ports), AE2 (Fabricated), Sophisticated Backpacks/Core, SecurityCraft |
| **NeoForge-only on 1.21.1** | Official Create and its addons (incl. Railways Navigator), official AE2 and ExtendedAE, Mekanism, Modern Industrialization, Iron's Spells, Ars Nouveau, Botania (Revived), Twilight Forest, Aquaculture 2, JEI (likely), Tom's Simple Storage (weak evidence), MikasRevs Phone |
| **Dead or not found** | Lightman's Currency Fabric (no updates after 1.21), Tough As Nails (no Fabric 1.21.1 build found), Biomes O' Plenty (no Fabric 1.21.1 file found) |

Two of the forked mods are well-established. Farmer's Delight Refabricated describes itself as a "Modern Fabric port", and one snapshot showed about **5.49M downloads** ([Modrinth](https://modrinth.com/project/farmers-delight-refabricated)). Croptopia Refabricated is a maintenance fork, because the original 1.21.1 build is NeoForge ([modpackindex](https://www.modpackindex.com/mod/88260/croptopia-refabricated)). Lightman's Currency's Fabric port stated that "as of 1.21, LC Fabric will no longer receive any more updates" ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/lightmans-currency-fabric)). Several items were never verified in this session and need checking on their Modrinth version tabs before you commit: Xaero's Minimap/World Map, REI, Jade, WTHIT, Patchouli, FTB Chunks, Supplementaries, Handcrafted, Chipped and Better Combat.

On reach, the approximate all-version Modrinth totals seen were **Xaero's Minimap ~114.6M, JEI ~80.7M and Cobblemon ~35.9M** ([minecrafthub.io](https://minecrafthub.io/articles/best-minecraft-mods)). YUNG's Better Dungeons is about **19.4M** ([Modrinth collection](https://modrinth.com/collection/wj37E43i)) and Oritech about **30.2M on CurseForge** ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/oritech)). The official Cobblemon modpack is reported as the most-downloaded Fabric 1.21.1 pack, but sources disagree on the count: about 11M, 9.6M and 4.21M ([minecrafthub.io](https://minecrafthub.io/articles/best-minecraft-modpacks); [Pocketcraft](https://pocketcraft.net/cobblemon-modpacks); [Modrinth](https://modrinth.com/modpack/minecraft_cobblemon)). The disagreement is itself the lesson: these numbers are approximate. Sodium and Iris top every list but offer no app hooks. BlockPhone still has to keep its camera pipeline compatible with Iris shaders, because nearly every player runs them.

## Compatibility apps, grouped by mod family

Difficulty ratings below are design estimates from the research, not measured effort. "Low" means the app reads registries, tags, recipes or advancements and needs no mod-specific API. "High" means it depends on internal classes that change between versions. Cobblemon 1.7.0 changed the internal function that opens the PC, which forced Cobblemon Smartphone to require 1.7.0 ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/cobblemon-smartphone)).

### Mobs and pets: the camera turns any mob mod into a collection game

No photo-based bestiary was found for Fabric 1.21.1. The nearest camera mods are Photographica, Camerapture, Realm Finder and Photo Screen, and none of them catalogs mobs from photos ([Photographica](https://shuntilettuce.github.io/photographica/); [Realm Finder](https://www.curseforge.com/minecraft/mc-mods/realm-finder); [Photo Screen](https://www.curseforge.com/minecraft/mc-mods/photo-screen)). This is BlockPhone's clearest open niche. Cobblemon has a real event bus with a non-cancellable capture event, and existing Fabric capture-notification and spawn-notification addons serve as reference implementations ([DeepWiki Cobblemon](https://deepwiki.com/YuaZer/cobblemon/5-gameplay-mechanics), unofficial; [Capture Notification](https://modrinth.com/mod/cobblemon-capture-notification/version/1.6-fabric-1.3.0); [Spawn Notification](https://www.curseforge.com/projects/890745)). Cobblemon 1.7 added riding, Campfire Pot cooking, held items, herds and `/pcsearch` ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/cobblemon/files/7247586)). Naturalist adds 47 animals and 66 variants ([Modrinth](https://modrinth.com/mod/naturalist/version/2.0.2+1.21.1-fabric)).

| App | Target mod(s) | What it does | Data / API | Fabric 1.21.1 | Difficulty |
|---|---|---|---|---|---|
| **Cobble-Snap** | Cobblemon | Photos register species as "seen" in a photo-dex (shiny, biome, time, coords from photo metadata); Pokémon Snap-style photo score; auto-tagged Blockgram posts; party viewer; capture/spawn notification feed; trainer card and trade or battle requests over Messages; ride map for 1.7 mounts. PC access only if Cobblemon Smartphone is absent, deferring to it otherwise | Species registry, party/PC store, Pokédex data, CobblemonEvents | Yes (1.7.x) | Medium-high; pin the Cobblemon version |
| **WildDex** | Naturalist, Alex's Mobs (Fabric port), vanilla, any mob mod | Photograph any living entity to catalog it; per-mod completion by namespace; rarity and where-seen; badges and a Blockgram share card | Entity-type registry, spawn biomes, entities in camera view at capture | Yes (Alex's via unofficial port) | Medium |
| **Pet Tracker / Stable** | Any tamed entity, Cobblemon sent-out Pokémon | Lists your pets and mounts with last-known location on Maps, health, "pet hurt/missing/died" alerts; "whistle" calls *your own* horse within range, never spawns one | Vanilla tameable owner field | Yes | Medium (server-side tracking for unloaded chunks) |
| **Boss Tracker** | Bosses of Mass Destruction, Cataclysm-style bosses, vanilla (Twilight Forest only on NeoForge) | Boss bestiary with kill count, first-kill date, trophy photo, server-wide "boss defeated" news | Entity registry plus a boss tag/config; kill events | Depends on boss mod (unverified) | Low-medium |

### Food, farming and seasons: recipes and calendars are cheap wins

| App | Target mod(s) | What it does | Data / API | Fabric 1.21.1 | Difficulty |
|---|---|---|---|---|---|
| **Delight Kitchen** | Farmer's Delight Refabricated plus "Delight" addons, Croptopia Refabricated, Cobblemon Campfire Pot | Cooking pot, cutting board and skillet recipe browser; "what can I cook with my inventory"; shopping list into Notes; nutrition/effects; #foodie Blockgram feed | Recipe manager (datapack recipe types), food components | Yes, via Refabricated forks | Low-medium |
| **Farm Almanac** | Fabric Seasons, Serene Seasons Plus, Seasons API | Current season/day, countdown, which crops grow now, planting reminders, weather widget | Season mod APIs behind one abstraction; crop fertility tags | Yes (Fabric Seasons is beta) | Low-medium |
| **Fishing Log** | Tide, Fish of Thieves (Aquaculture 2 on NeoForge) | Catch journal with species, size, biome, time, weather and a photo; BlockSocial leaderboards | Fishing loot event, item registry | Yes for Tide and Fish of Thieves | Low-medium |

Serene Seasons Plus added a real-time calendar sync option, which a Calendar app could use directly ([Modrinth](https://modrinth.com/mod/serene-seasons-plus/version/Fabric-1.21.1-5.1.1)). Seasons API explicitly lets mods define their own seasons, weathers and challenges ([Modrinth](https://modrinth.com/mod/seasons-api)).

### Exploration and worldgen: photo metadata already does half the work

BlockPhone already stores biome and coordinates in each photo, so a biome collection app is nearly free. Terralith, Oh The Biomes We've Gone and Biomes O' Plenty share the climate map through TerraBlender ([CurseForge blog](https://blog.curseforge.com/terralith-mod-faqs/)). That means a namespace-filtered biome registry covers all three.

| App | Target mod(s) | What it does | Data / API | Fabric 1.21.1 | Difficulty |
|---|---|---|---|---|---|
| **Biome Collector / Travel Guide** | Terralith, OTBWG, BoP, vanilla | Completion grid of biomes filled by visiting or photographing; each page shows your best photo and coords; a "Travel Guide" Blockgram account posts first discoveries; postcards via Messages | Biome registry by namespace, existing photo biome tag | Yes (BoP unconfirmed) | **Low (best effort-to-value)** |
| **Dungeon Hunter** | YUNG's structures, Explorify, When Dungeons Arise, vanilla | Structure checklist grouped by mod; "visited" confirmed by entering bounds or by a photo taken inside; pins in Maps; optional rate-limited, server-configurable "rumor" hint | Structure registry, server-side structure-at-position lookup | YUNG's yes; others unverified | Medium |
| **Photo Scavenger Hunt** | Any (cross-mod) | Admin or player posts a list ("a Moonlight Grove, a Naturalist bear, a YUNG's dungeon"); submissions validated from photo metadata; rewards | Biome, entity and structure tags in photo metadata | Yes | Medium |
| **Geocaching** | None needed | Hide a container, post a photo clue on Blockgram, log finds in a guestbook | Maps saved places, Blockgram | Yes | Medium |

### Magic, classes and building: target the Fabric-native ecosystems

Fabric's magic scene on 1.21.1 is the **Spell Engine family**, a "data-driven magic library" with Wizards, Paladins and More RPG Classes on top ([CurseForge Spell Engine](https://www.curseforge.com/minecraft/mc-mods/spell-engine/gallery); [Elemental Wizards RPG](https://modrinth.com/mod/elemental-wizards-rpg/version/2.6.2+1.21.1-fabric)). Spell Engine 1.5 had breaking changes, so pin versions.

| App | Target mod(s) | What it does | Data / API | Fabric 1.21.1 | Difficulty |
|---|---|---|---|---|---|
| **Spellbook** | Spell Engine, Wizards, Paladins, More RPG Classes (Iron's/Ars only on NeoForge) | Learned spells, cooldown widget, school/class tree, spell tips, photo mode for spell effects | Spell Engine's data-driven spell registry and player spell containers | Yes | Medium |
| **Character / Origin card** | Origins | Your origin and its powers on your profile; browse friends' origins; Blockgram badge | Origins component and layer registry | Pre-release builds only | Low-medium |
| **Interior Design Catalog ("IKEA")** | Macaw's, Immersive Furniture, Skniro's; Handcrafted, Chipped, Supplementaries if confirmed | Furniture catalog by mod and category; moodboards in Notes; tag furniture in build photos; "home tour" posts; optional config-gated ordering on creative/RP servers | Item registry by namespace, block tags | Macaw's and others yes; Chipped/Handcrafted unconfirmed | Low-medium |
| **Mana monitor** | Botania, Ars Nouveau, Iron's Spells | Mana/spell resource gauges | Mod-specific | **NeoForge only** | Skip on Fabric |

### Navigation, quests and recipes: highest reach for the least code

| App | Target mod(s) | What it does | Data / API | Fabric 1.21.1 | Difficulty |
|---|---|---|---|---|---|
| **Waystones Navigator** | Waystones | Activated waystones with aliases on Maps; teleport from the phone only while standing at a waystone or holding a warp scroll | `BuildWaystoneSelectionMenuEvent`, `WaystoneTeleportEvent.Complete` | Yes (21.1.x, needs Balm) | Easy list, medium teleport |
| **Waypoint Sync** | JourneyMap, Xaero's Minimap/World Map | Saved places sync both ways with map-mod waypoints; share a waypoint in Messages for one-tap add | JourneyMap API v2.0.0; Xaero has no documented API | JourneyMap yes; Xaero unverified | Easy-medium (JM), medium-hard (Xaero) |
| **Quests** | FTB Quests (Heracles unverified) | Quest book on the phone, pinned tracked quest, team-progress notifications, share completions to Blockgram | FTB Quests data | Yes (needs FTB Teams and XMod Compat) | Easy-medium |
| **Recipes** | EMI (REI likely; JEI NeoForge) | Search any item, recipes and uses, bookmark to Notes, share a recipe card in Messages | EmiApi / EmiRecipeManager | Yes | Easy-medium |
| **Guides** | Patchouli-based books | Open any guidebook in the phone without carrying it | Patchouli book data | Unverified | Easy-medium |
| **Bounty Board** | Bountiful | Boards you've visited on Maps, active bounties and time left, refresh/expiry alerts; completion stays at the board | Bountiful board data | Beta (needs Kambrik, Kotlin) | Medium |

Waystones exposes both a selection-menu event and a teleport-complete event in its 1.21.1 builds ([Modrinth Waystones](https://modrinth.com/mod/waystones/version/21.1.33+fabric-1.21.1?dep=1)). JourneyMap ships a versioned public API ([Modrinth](https://modrinth.com/mod/journeymap/version/1.21.1-6.0.1+fabric)). EMI exposes a recipe manager "with lookup methods for all recipes EMI knows about" ([CurseForge EMI](https://www.curseforge.com/minecraft/mc-mods/emi)). Waypoint sharing across map mods is a felt need: JourneyMap imports Xaero waypoints, and separate bridges such as Ember's Atlas and WayLink exist ([Ember's Atlas](https://www.curseforge.com/minecraft/mc-mods/embers-atlas); [WayLink](https://modrinth.com/mod/waylink)).

### Tech and storage: one generic monitor beats five bespoke ones

The proven pattern is a **linked dashboard**: pair the phone with a controller or block, then read its state remotely and push completion alerts. Demand for alerts is clear from mods that exist only to provide them. "AE2 Desktop Notifications" forwards crafting-complete toasts to the operating system ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/ae2-desktop-notifications)), and AE2WTLib is a whole library built around wireless terminals ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/ae2wtlib)).

| App | Target mod(s) | What it does | Data / API | Fabric 1.21.1 | Difficulty |
|---|---|---|---|---|---|
| **PowerGrid / Tanks Monitor** | Tech Reborn, Oritech, any mod using Team Reborn Energy or Fabric Transfer API | Pair with any machine; show energy, fluid, inventory fullness, active/idle; low-power alerts | Team Reborn Energy, Fabric Transfer API (unverified standard) | Yes | Easy-medium |
| **RS Grid** | Refined Storage 2 | Search network, disk and energy use, request autocrafting, task-done notifications; range-limited by Wireless Transmitter | RS2 API artifact (unverified) | **Yes (best storage target)** | Medium |
| **Oritech Ops** | Oritech | Fusion/accelerator status, drone-port delivery "package arrived" alerts | Oritech (open source) | Yes | Medium |
| **Pocket Terminal** | CC: Restitched / CC:Tweaked | Run a linked pocket computer; let Lua scripts push BlockPhone notifications | CC APIs | Restitched yes | Medium |
| **CCTV** | SecurityCraft | View linked security cameras, intrusion alerts | Camera render-to-texture | Unofficial port | Medium-hard |
| **ME Network, Mek Control, CreateRail, Kinetics, Logistics** | AE2, Mekanism, Create | Wireless terminal and crafting alerts; reactor SCRAM and meltdown alerts; train ETAs (Create Railways Navigator precedent); stress/SU alerts; Create 6 stock requests | `appeng.api`, multiblock data, Create internals | **NeoForge-only or unofficial port** | Medium-hard; do in a multiloader phase |

### Multiplayer and server: calls, claims and parties

| App | Target mod(s) | What it does | Data / API | Fabric 1.21.1 | Difficulty |
|---|---|---|---|---|---|
| **Calls** | Simple Voice Chat | Dial contacts from Messages, ringtone and vibrate, accept opens a private SVC group, conference calls, walkie-talkie and radio; "signal" from cell-tower blocks, none underground or in the Nether | SVC public API (group creation unverified) | Yes (multi-loader) | Medium |
| **Claims / Realty** | Open Parties and Claims (FTB Chunks, Flan unverified) | Maps overlay of claims, trust/untrust from Contacts, "player entered your claim" alerts; list plots for sale or rent | OPAC public API (ownership transfer unverified) | Yes | Medium (Realty: high) |
| **Parties** | OPAC, FTB Teams | Party chat in Messages, opt-in member locations on Maps, shared waypoints | OPAC/FTB Teams | Yes | Medium |
| **TPA** | None, or Waystones | Teleport requests to contacts with accept/deny; costs XP or currency, cooldown, disabled in combat | Server-side | Yes | Low-medium |

Open Parties and Claims says its API lets other mods "easily interact with the parties and the chunk claims, both on the server and the client side" ([CurseForge OPAC](https://www.curseforge.com/minecraft/mc-mods/open-parties-and-claims)). Simple Voice Chat runs on Fabric, NeoForge, Forge, Quilt and Bukkit-family servers and has a public addon API ([GitHub](https://www.github.com/henkelmax/simple-voice-chat)). Whether that API supports programmatic groups or recording audio for voicemail was not checked.

## An Amazon-style delivery app works best as real logistics

GTA RP phones show that delivery, rides and courier gigs are a recognized app category, with whole "Eats | Rides | Parcel" job-phone resources built around them ([Cfx.re](https://forum.cfx.re/t/3-in-1-job-phone-eats-rides-parcel-sleek-ui-custom-props-clothing/5371082)). Minecraft players already accept physical mail. Fabric 1.21.1 has **Envelope** (letters, packages, pigeons), **Ender Mail Reborn** (packages stamped with coordinates, delivered by an Ender Mailman), **Pigeon Express** (9-slot envelopes to offline players) and **Fabric Mail** ([Envelope](https://www.curseforge.com/minecraft/mc-mods/envelope/files/7936828); [Ender Mail Reborn](https://www.curseforge.com/minecraft/mc-mods/ender-mail-reborn); [Pigeon Express](https://www.curseforge.com/minecraft/mc-mods/pigeon-express); [Fabric Mail](https://modrinth.com/mod/fabric-mail)). The ideal backend would be Create 6's packager, addressed cardboard packages, frogports, postboxes and stock tickers ([Modrinth Create 6.0.0](https://modrinth.com/mod/create/version/5vscABRG)). That is NeoForge-only on 1.21.1, so **BlockDrop has to bring its own mailbox and courier system** and add Create as an optional adapter later.

The core loop has four parts. **Catalog sources** are configurable. A *server shop* uses admin-set prices. A *player marketplace* sells only items players physically deposit into a Seller Depot block. A *villager outlet* is a Trading Post block next to employed villagers, and orders consume their real restocks. A *Create warehouse* turns the order into a stock-ticker request where Create exists. **Delivery** goes only to a craftable **Mailbox block** registered as a saved place in Maps, never straight into the inventory. **Fulfilment** uses a visible courier that can be killed, robbed or delayed: a Postman mob, a late-game drone, a player-built minecart "Post Line" or pigeon post. **Tracking** shows a live ETA on Maps, notifications like "your order is 200 blocks away", and a joke photo-proof of delivery taken with the Camera API.

Balance comes from friction rather than from bans. Delay scales with distance and dimension. Fees scale with stack count, with an express tier. Delivery needs Post Office or cell-tower coverage. Couriers have finite capacity. Returns carry a restocking fee. The catalog defaults to items someone actually **produced**, so the system never duplicates loot. Ship two presets, "Survival-friendly" (slow, expensive, player stock only) and "RP server" (fast, admin catalog). The same mailbox network then powers several spin-off apps:

- **Post**: letters with item attachments, offline mail, and adapters for Envelope and Fabric Mail.
- **Ender Courier**: player-to-player parcels addressed from Contacts instead of typed coordinates.
- **Food delivery ("Uber Eats")**: players stock a Kitchen Counter with Farmer's Delight meals, and other players take courier jobs for tips.
- **Auction House**: the server holds items in escrow, the winner receives the item by mail, and bidders get outbid alerts.
- **Job Board**: player contracts with escrowed pay. Courier runs are one job type, and Bountiful NPC bounties can be listed next to player jobs.

All of this needs money, and no single Fabric economy dominates 1.21.1. Define a small **Wallet currency-provider interface** with adapters for:

- **Numismatic Overhaul**: physical coins, Fabric 1.21.1 builds ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/numismatic-overhaul/files/7019285)).
- **Patbox's Common Economy API**: reached through Common Bridge. A 1.21.1 build was not confirmed ([CurseForge Common Bridge](https://www.curseforge.com/minecraft/mc-mods/common-bridge)).
- **Impactor**: common on Cobblemon servers and supported by shop mods like PlayerShop ([CurseForge PlayerShop](https://www.curseforge.com/minecraft/mc-mods/playershop/files/7546456)).
- **An emerald or coin fallback** for worlds with no economy mod.

"Works with whatever economy your server runs" is a selling point on its own. Skip Lightman's Currency on Fabric, because the port is dead. With the Wallet in place, several more apps follow:

- **Bank**: deposit and withdraw only at an ATM block, transfers to contacts from anywhere, loans and interest per in-game day.
- **Shops Finder**: a Maps layer that indexes Universal Shops and PlayerShop blocks with stock and price, so you still walk there to buy ([Modrinth Universal Shops](https://modrinth.com/mod/cnIatHrN)).
- **Price Tracker / "Stonks"**: price charts built from real shop transactions.
- **Villager Market**: a read-only log of villagers you've traded with, their locations and trades. You still trade in person.
- **Villager Exchange**: a light stock-market minigame with small payouts.

## Original apps that translate real phones into Minecraft

The research supports one rule for original apps: **build apps that create interaction between players, or that surface information, without replacing physical survival actions**. Instant teleports, infinite remote storage and instant buying need gates such as signal range, cost, cooldowns or a block you have to stand at. GTA-style phones supply the template list, and most entries map onto Minecraft systems. GTA's Garage becomes a stable that finds your horse, boat or minecart. BAWSAQ stocks become the villager price index. Watch Dogs' traffic hacking becomes a redstone remote ([GTA Fandom iFruit](https://gta.fandom.com/wiki/IFruit); [GitHub NPWD](https://github.com/project-error/npwd); [Cfx.re LB Phone](https://forum.cfx.re/t/esx-qb-ox-standalone-lb-phone-advanced-performance-friendly-phone/4943569)).

| App | What it does | Difficulty |
|---|---|---|
| **Redstone Remote** | Pair a Phone Receiver block and toggle doors, lamps or pistons; range limited by cell towers (precedent: MrCrayfish Light Switch App) | Low-medium |
| **Clock+ / Weather** | Moon phase (slime and phantom odds), days survived, sleep alert, alarm; rain and thunder forecast from server weather timers (configurable, mildly spoilery) | Low |
| **SOS / Find My Phone** | SOS broadcasts coords and health to party and contacts, pings their Maps, starts a call if SVC is installed; locate your dropped phone and last death point | Low-medium |
| **Ride-hailing ("Uber, but horses")** | Request a ride; players with mounts, boats or minecarts accept; fare via Wallet; ratings | Medium |
| **News** | Auto-generated server feed (dragon kills, new shops, auctions) plus admin and player articles | Low-medium |
| **Events / Calendar** | Scheduled build contests and market days with reminders and RSVP in Messages | Low-medium |
| **Squad Finder / Pet Match** | Looking-for-group for raids and builds; a lighthearted pet-adoption parody instead of a dating app | Low |
| **Elytra / Boat Race creator** | Checkpoint courses with leaderboards on BlockSocial | Medium |
| **Death Recap, Health, Whisper board** | Death cause and location; hunger, steps and potion timers from vanilla stats; anonymous board for RP servers | Low |
| **AR-lite camera overlay** | Entity, biome and nearest-saved-place labels in camera view, with a "dex scan" reticle for WildDex and Cobble-Snap | Medium-high |

The player-authored web is a proven hook. Device Mod addons added Mineium, a browser for building your own in-game website, and the Ultreon fork kept GitWeb sites ([mc-mod.net](https://www.mc-mod.net/device-mod-apps-mod/); [GitHub Ultreon](https://github.com/Ultreon/devices-mod)). BlockPhone's in-game web can host player shop sites and server wikis that link straight into BlockDrop listings.

## Build three shared engines first, then ship in this order

Several addons share infrastructure, so build it into the addon API before the individual apps:

- **Mod Explorer engine**: turns any mod namespace's registries (items, entities, biomes, structures, recipes) into a "seen/collected" app. WildDex, Biome Collector, Dungeon Hunter, Delight Kitchen and the furniture catalog then become mostly config plus art.
- **Extended camera metadata**: add entities in view and the structure at the photo position to what BlockPhone already stores. Every collection, scavenger-hunt and Cobblemon feature reads from this.
- **Wallet provider and Mailbox/courier service**: every economy and delivery app depends on these.
- **Signal mechanic** (cell-tower blocks with range and dimension limits): balances calls, the redstone remote, storage access and delivery the same way AE2 range-limits its wireless access points.

| # | Addon | Why now | Fabric 1.21.1 | Difficulty |
|---|---|---|---|---|
| 1 | Mod Explorer engine + camera metadata | Unlocks most of the list | n/a | Medium |
| 2 | Biome Collector | Best effort-to-value; showcases the camera | Yes | Low |
| 3 | WildDex | Unique niche, works with every mob mod | Yes | Medium |
| 4 | Waystones Navigator | Huge reach, clean API events | Yes | Easy-medium |
| 5 | Recipes (EMI) + Delight Kitchen | Popular mods, data is all recipes | Yes (FD via fork) | Low-medium |
| 6 | Calls (Simple Voice Chat) | Open gap on Fabric 1.21.1 | Yes | Medium |
| 7 | Wallet + BlockDrop delivery + Post | Flagship original; no dependency | n/a | Medium-high |
| 8 | Cobble-Snap | Largest pack audience; differentiate from Smartphone | Yes | Medium-high |
| 9 | Quests (FTB) + JourneyMap Waypoint Sync | Modpack staples | Yes | Easy-medium |
| 10 | Dungeon Hunter, Farm Almanac, Fishing Log | Cheap content once engine exists | Yes | Low-medium |
| 11 | PowerGrid monitor + RS Grid | Tech audience on Fabric | Yes | Easy-medium / medium |
| 12 | Claims/Parties (OPAC), Bank, Auction, Job Board | Server-owner features | Yes | Medium |
| 13 | Spellbook, Origins card, Furniture catalog | Niche but easy | Yes (Origins pre-release) | Low-medium |
| Later | Create, AE2, Mekanism, Iron's/Ars, Twilight Forest, Sophisticated Backpacks | Wanted, but NeoForge-only or unofficial forks | No (official) | Medium-hard |

Two risks cut across the list. First, many mods are moving their active development to the newer "26.x" versions, as seen with Alex's Mobs Continued and BoP, and internal APIs shift, as Cobblemon's PC change showed. **Pin dependency versions and use soft dependencies everywhere.** Second, the demand evidence is indirect. No Reddit or forum threads with player requests were retrieved. Demand was inferred from which addons and integrations already exist, so early downloads and comments on the first addons are the real validation.

## Conclusion

The research points to a positioning BlockPhone's competitors have not taken. MCphone is a universal remote for other mods, and Cobblemon Smartphone is a PC shortcut. BlockPhone can be the device that **turns what you see into collections and what you do into posts**. The camera-plus-registry engine is the most valuable thing to build, because it turns dozens of Fabric content mods into collection games for little per-mod code. Remote-control compat apps should still exist, but as table stakes behind a signal mechanic, not as the headline.

Loader availability should shape architecture now rather than later. The mods players most associate with "phone integration", Create and AE2, are NeoForge-first on 1.21.1. Keeping the addon API loader-agnostic (for example via Architectury) leaves room for a NeoForge edition that can include them. Meanwhile, BlockDrop and the Wallet give BlockPhone an original multiplayer economy loop that depends on no other mod.
