# BlockPhone addon ideas for popular content mods (food, adventure, magic, mobs, building, worldgen)

> Research method note: Direct access to modrinth.com and api.modrinth.com was blocked by this session's network policy (both fetch and curl were refused). All facts below come from web-search result snippets of Modrinth/CurseForge pages, so download counts are sparse and sometimes snapshot-dated. To get exact numbers, modrinth.com must be allowed in the session's network settings, or the user can check each page by hand. Search date: 2026-12-04.

## Which mods are available on Fabric 1.21.1, and how popular are they?

### Takeaway
Fabric 1.21.1 is well covered for Cobblemon, the farming mods (through "Refabricated" forks), Naturalist, the worldgen mods, YUNG's structures, Origins, Macaw's, and the Spell Engine RPG magic family. It is weak for the classic Forge magic mods (Botania, Ars Nouveau, Iron's Spells), Twilight Forest, and Aquaculture 2. Those are NeoForge-only on 1.21.1 or unconfirmed. A BlockPhone addon has to target the Fabric fork or alternative, not the original mod.

### Cited Findings
**Food/farming**
- Farmer's Delight on Fabric is "Farmer's Delight Refabricated", described as a "Modern Fabric port". One page snapshot showed about 5.49M total downloads, and its 1.21.1-3.2.0 version alone had about 434.7K. Versions up to 1.21.1-3.3.2 exist, and 1.21.8 and 1.21.10 builds also exist — [Modrinth FD Refabricated](https://modrinth.com/project/farmers-delight-refabricated); [1.21.1-3.3.2](https://modrinth.com/mod/farmers-delight-refabricated/version/1.21.1-3.3.2?dep=1); [CurseForge file](https://www.curseforge.com/minecraft/mc-mods/farmers-delight-refabricated/files/7875693)
- Croptopia on Fabric 1.21.1 comes through "Croptopia Refabricated", a "fabric-only maintenance fork". Croptopia 3.0+ needs Epherolib. The original 1.21.1 build is NeoForge-only (croptopia_1.21.1_NEO-FORGE-4.2.1) — [Croptopia Refabricated (modpackindex)](https://www.modpackindex.com/mod/88260/croptopia-refabricated); [CurseForge Croptopia](https://www.curseforge.com/minecraft/mc-mods/croptopia)
- Seasons: Fabric Seasons has a 2.4.2-BETA build for 1.21.1 (Oct 2024) — [CurseForge Fabric Seasons](https://www.curseforge.com/minecraft/mc-mods/fabric-seasons/gallery). Serene Seasons Plus has Fabric 1.21.1 builds (4.0.2, 5.1.1), and 4.2.2 added a real-time calendar sync option — [Serene Seasons Plus Fabric-1.21.1-5.1.1](https://modrinth.com/mod/serene-seasons-plus/version/Fabric-1.21.1-5.1.1). A general "Seasons API" mod targets Fabric 1.21–1.21.1 (1.2-BETA-4) — [Seasons API](https://modrinth.com/mod/seasons-api)
- Tough As Nails: no Fabric 1.21.1 build was found — [search result set, Croptopia/TAN query](https://www.curseforge.com/minecraft/mc-mods/croptopia-fabric) (absence of evidence; see Gaps)

**Mobs/pets**
- Cobblemon 1.7.x targets 1.21.1 on Fabric. Release history: 1.7.0 "Set Course Update" (Cobblemon-fabric-1.7.0+1.21.1.jar, Nov 21, 2025), which added riding, Campfire Pot cooking, visible held items, herd AI, and the `/pcsearch` command. Then 1.7.1 (Nov 29, 2025), 1.7.2 (Jan 25, 2026), and 1.7.3 (Jan 31, 2026) — [CurseForge Cobblemon file](https://www.curseforge.com/minecraft/mc-mods/cobblemon/files/7247586); [Modrinth Cobblemon version](https://modrinth.com/mod/cobblemon/version/s64m1opn)
- Popularity: the Cobbled Studios Modrinth organization shows 15.40M downloads and 6,305 followers (probably combined across its projects). The official Fabric modpack alone shows 4.52M — [Cobbled Studios org](https://modrinth.com/organization/cobbled-studios). I found no reliable core-mod count.
- Alex's Mobs: Fabric 1.21.1 comes through a port, "Alex's Mobs Fabric 1.21.1 v1.4.0", which requires Citadel (Fabric). The "Alex's Mobs (Unofficial Port)" is NeoForge, and "Alex's Mobs Continued" targets 26.1.2 — [CurseForge alexs-mobs-fabric files](https://www.curseforge.com/minecraft/mc-mods/alexs-mobs-fabric/files/all); [NeoForge unofficial port](https://www.curseforge.com/minecraft/mc-mods/alexs-mobs-1-21-1-port)
- Naturalist: Fabric 1.21.1 builds exist (2.0.2+1.21.1-fabric) and add "47 animals (and 66 variants)" — [Modrinth Naturalist](https://modrinth.com/mod/naturalist/version/2.0.2+1.21.1-fabric); [CurseForge Naturalist](https://www.curseforge.com/minecraft/mc-mods/naturalist/files/8524132)
- Aquaculture 2: only NeoForge 1.21.1 builds were found (e.g. 2.7.21) — [Modrinth Aquaculture](https://modrinth.com/mod/aquaculture/version/2.7.17). Fabric fishing alternatives seen for 1.21.1: Fish of Thieves (21.1.1.0-fabric) and Tide — [Fish of Thieves](https://modrinth.com/mod/fish-of-thieves/version/21.1.1.0-fabric); [Tide](https://www.curseforge.com/minecraft/mc-mods/tide/files/7438947)

**World generation / structures**
- YUNG's Better Dungeons: about 19.4M total downloads on Modrinth, all loaders — [Modrinth collection listing](https://modrinth.com/collection/wj37E43i)
- Terralith: about 3.12M on the Modrinth project page per a snippet, and its CurseForge 1.21.x file (v2.5.5) has 177.3K downloads and supports 1.21.1 — [CurseForge Terralith file](https://www.curseforge.com/minecraft/mc-mods/terralith/files/5720166)
- Oh The Biomes We've Gone has a Fabric 1.21.1 file (2.2.2) — [CurseForge OTBWG](https://www.curseforge.com/minecraft/mc-mods/oh-the-biomes-weve-gone/files/8245249)
- Terralith works with BoP, but using both "can result in very small biomes". BoP, Terralith, and OTBWG share the climate map through TerraBlender — [CurseForge blog Terralith FAQ](https://blog.curseforge.com/terralith-mod-faqs/); [Terravale](https://www.curseforge.com/minecraft/mc-mods/terravale)
- Biomes O' Plenty: no Fabric 1.21.1 download count was found. Only a 26.1.2 Fabric file appeared — [CurseForge BoP](https://www.curseforge.com/minecraft/mc-mods/biomes-o-plenty/files/8239931)

**Adventure / progression / magic**
- Twilight Forest 1.21.1 is NeoForge (4.8.3281). No Fabric 1.21.1 build was found — [CurseForge Twilight Forest](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest/files/7382493/dependencies)
- Origins has Fabric 1.21.1 builds (1.13.0-pre.1 dated Dec 22, 2025, and 1.13.0-pre.2). Note these are pre-releases — [CurseForge Origins](https://www.curseforge.com/minecraft/mc-mods/origins/files/7821327)
- Botania: the 1.21.1 build is "Botania Revived", an unofficial NeoForge port. An official Fabric/Quilt Botania listing exists, but I couldn't confirm a 1.21.1 build of it — [Botania Revived](https://www.curseforge.com/minecraft/mc-mods/botania-revived); [Botania Fabric](https://curseforge.com/minecraft/mc-mods/botania-fabric)
- Iron's Spells 'n Spellbooks and Ars Nouveau: 1.21.1 builds found are NeoForge only (e.g. Iron's 3.4.0 NeoForge). I found no Fabric 1.21.1 port — [CurseForge Iron's Spells](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks/files/5610328); [Ars 'n Spells](https://www.curseforge.com/minecraft/mc-mods/ars-n-spells/files/8794931)
- The Fabric-native magic ecosystem on 1.21.1 is the Spell Engine family: Spell Engine, described as a "data-driven magic library" (latest 1.9.15+1.21.1 Fabric, Aug 2, 2026), plus Wizards/Elemental Wizards RPG (2.6.2+1.21.1-fabric), Paladins, and More RPG Classes — [CurseForge Spell Engine](https://www.curseforge.com/minecraft/mc-mods/spell-engine/gallery); [Elemental Wizards RPG](https://modrinth.com/mod/elemental-wizards-rpg/version/2.6.2+1.21.1-fabric); [LNE Paladins](https://modrinth.com/mod/lne-paladins/version/1.0.0-1.21.1); [More RPG Classes](https://modrinth.com/mod/more-rpg-classes/version/2.2.0-1.21.1)

**Building/decoration**
- Macaw's Furniture 3.4.1 lists Fabric 1.21.1 (client and server) — [Modrinth Macaw's](https://modrinth.com/project/dtWC90iB/version/x2pXgG0s); [CurseForge Macaw's](https://www.curseforge.com/minecraft/mc-mods/macaws-furniture/files/7197895)
- Every Compat (Fabric, 1.21–1.21.1) has compat code for Chipped and Handcrafted, which suggests both exist on 1.21.x Fabric. Not directly confirmed — [Every Compat 1.21-2.10.13-fabric](https://modrinth.com/mod/every-compat/version/1.21-2.10.13-fabric)
- Other Fabric 1.21.1 furniture mods: Immersive Furniture (0.2.1+1.21.1), Let's Do Furniture, and Skniro's Furniture (1.2.0-1.21.1-Fabric) — [Immersive Furniture](https://modrinth.com/mod/immersive-furniture/version/0.2.1+1.21.1); [Skniro's](https://modrinth.com/mod/skniros-furniture/version/1.2.0-1.21.1-Fabric)

### Inferences
- **Best Fabric 1.21.1 targets**, in priority order: Cobblemon (largest community, active 1.21.1 line); Farmer's Delight Refabricated plus its many "Delight" addons; YUNG's structures and Terralith/OTBWG; Naturalist plus the Alex's Mobs Fabric port; Spell Engine RPG mods; Origins; Macaw's furniture; and Fabric Seasons or Serene Seasons Plus.
- **Low-priority or not-on-Fabric targets** for a Fabric 1.21.1 mod: Botania, Ars Nouveau, Iron's Spells, Twilight Forest, Aquaculture 2, and Tough As Nails. Design these addons so they could be ported to NeoForge later (e.g. via Architectury or Sinytra Connector), or swap in Fabric equivalents: Spell Engine instead of Iron's/Ars, and Tide or Fish of Thieves instead of Aquaculture.
- Because Minecraft has moved to newer "26.x" version numbering (seen in the Alex's Mobs Continued and BoP results), many mods are shifting their active development away from 1.21.1. Each addon should pin specific dependency versions.

### Gaps
- Exact current download counts per mod could not be retrieved because Modrinth was blocked. Most numbers above are snapshots from search snippets, and some may be months old.
- I couldn't confirm Fabric 1.21.1 builds for Supplementaries, Handcrafted, Chipped, Comforts, Better Combat, Immersive Portals, Explorify, When Dungeons Arise, Bosses of Mass Destruction, Tough As Nails, or Biomes O' Plenty (not searched individually or no result). From prior knowledge, Better Combat, Immersive Portals, Supplementaries, and BoP have historically shipped Fabric builds, but this is unverified for 1.21.1.

## Which mods expose public APIs or data a phone app could read?

### Takeaway
Cobblemon has a real event bus (CobblemonEvents) and data APIs for party, PC, and Pokédex. Spell Engine is data-driven. Seasons mods expose season state through APIs. Most other content mods are best read through vanilla registries, tags, recipes, and advancements, which needs no special API.

### Cited Findings
- Cobblemon's events go through a static `CobblemonEvents` bus. `POKEMON_CAPTURED` fires on a successful capture and can't be cancelled. The source is DeepWiki, an unofficial auto-generated wiki, so verify against the code — [DeepWiki Cobblemon](https://deepwiki.com/YuaZer/cobblemon/5-gameplay-mechanics)
- The Cobblemon KubeJS bridge exposes `CobblemonEvents.pokemonCaptured` (player, species, level) plus party/PC and Pokédex APIs. Its Fabric module is a compile-time stub only, so it works on NeoForge only — [Cobblemon KubeJS](https://www.curseforge.com/minecraft/mc-mods/cobblemon-kubejs)
- Fabric addon precedent: Cobblemon Capture Notification 1.6 was refactored to use the PokemonCapturedEvent API on Fabric, and Cobblemon Spawn Notification exists. Both are good reference implementations — [Capture Notification](https://modrinth.com/mod/cobblemon-capture-notification/version/1.6-fabric-1.3.0); [Spawn Notification](https://www.curseforge.com/projects/890745)
- Cobblemon's maintainers publish code snippets on GitLab (cable-mc/cobblemon) — [GitLab snippets](https://gitlab.com/cable-mc/cobblemon/-/snippets)
- Cobblemon 1.7.0 changed the internal function that opens the PC, which forced Cobblemon Smartphone 1.0.4 to require Cobblemon 1.7.0. Internal APIs shift between versions — [Cobblemon Smartphone](https://www.curseforge.com/minecraft/mc-mods/cobblemon-smartphone)
- Seasons API: "You can create your own set of seasons, weathers and challenges in your mod", with a wiki for implementation details — [Seasons API](https://modrinth.com/mod/seasons-api)
- Spell Engine is a "data-driven magic library" and has a Passive API (Paladins moved its passive spells onto it). Spell Engine 1.5 had breaking changes — [Spell Engine](https://www.curseforge.com/minecraft/mc-mods/spell-engine/gallery); [LNE Paladins](https://modrinth.com/mod/lne-paladins/version/1.0.0-1.21.1)
- Botania documentation is indexed (VazkiiMods/botania) — [Botania docs](https://docsearch.algolia.com/mcp/docs/repo/vazkiimods/botania)

### Inferences
- **Generic, API-free data sources** that work for almost every content mod:
  - the item, block, entity-type, and biome registries, filtered by namespace (e.g. `farmersdelight:`, `terralith:`, `naturalist:`)
  - the recipe manager, including mod recipe types like Farmer's Delight cooking pot and cutting board recipes, which are datapack JSON
  - the structure registry and `/locate`-style lookups
  - advancements, which most adventure mods use for progression
  - item tags such as `c:foods`
  - These let one generic "Mod Explorer" engine power many per-mod skins.
- **The camera hook is the key differentiator.** BlockPhone already stores biome and coordinates in photo metadata. Adding "entities in frustum" and "structure at position" to that metadata enables a wildlife dex, a structure collector, and a biome collector across all mods without per-mod APIs.
- For seasons, a soft dependency that reads the current season from whichever mod is installed (Fabric Seasons, Serene Seasons Plus, or Seasons API) behind one abstraction would be one "Weather & Seasons" app.

### Gaps
- I couldn't fetch official Cobblemon developer docs (GitLab) to confirm the exact Fabric event class names for 1.7.x.
- I didn't verify whether Farmer's Delight Refabricated, Naturalist, or the Alex's Mobs Fabric port expose any API beyond registries and recipes. They likely don't, so the inference is that registries suffice.

## What do players of these mods want, and what companion apps or tablets already exist?

### Takeaway
The Cobblemon phone niche is already crowded: Cobblemon Smartphone (Fabric + NeoForge 1.21.1, with PC access) and Rotom Phone both exist, plus Box Link. BlockPhone should integrate with Cobblemon rather than clone those. For example, it could make camera photos feed a dex or social posts, which no existing phone does. Outside Cobblemon, I found no photo-based mob bestiary mod for Fabric 1.21.1, so that is an open niche.

### Cited Findings
- **Cobblemon Smartphone** (RapidMesck) is a Fabric and NeoForge 1.21.1 addon with "PC Access - Open your Pokémon PC storage system on the go" (default 5-second cooldown). It has a 1.1.0 Fabric file and requires Cobblemon 1.7.0+ — [CurseForge](https://www.curseforge.com/minecraft/mc-mods/cobblemon-smartphone); [Modrinth](https://modrinth.com/mod/cobblemon-smartphone); [GitHub](https://github.com/RapidMesck/cobblemon_smartphone_main)
- **Rotom Phone Cobblemon** (Forge/Fabric) offers a Pokémon spawn checker and a storage chest. **Cobblemon Box Link** is a held item that opens the PC. **CobblePhone** is a Fabric clan-management mod — [Rotom Phone](https://www.curseforge.com/minecraft/mc-mods/rotom-phone-cobblemon); [Box Link](https://www.curseforge.com/minecraft/mc-mods/cobblemon-box-link/install); [CobblePhone](https://www.curseforge.com/minecraft/mc-mods/cobblephone)
- Cobblemon 1.7.0 added `/pcsearch` to find a specific Pokémon in a player's PC, which suggests demand for better PC navigation — [CurseForge Cobblemon 1.7.0](https://www.curseforge.com/minecraft/mc-mods/cobblemon/files/7247586)
- Notification addons (capture and spawn notifications) are popular enough to exist as standalone mods, which shows demand for phone-style alerts — [Capture Notification](https://modrinth.com/mod/cobblemon-capture-notification/version/1.6-fabric-1.3.0); [Spawn Notification](https://www.curseforge.com/projects/890745)
- **Camera mods for 1.21.1:**
  - Photographica (Fabric 1.21.1, film and digital cameras, darkroom, mob/terrain radar HUD)
  - Camerapture (Fabric 1.21–1.21.1)
  - Realm Finder (Fabric 1.21.1, turns photos into blocks and mobs, "Capture Living Mobs")
  - Photo Screen (photographing a Yeti, its fur, and its footprint turns frames golden, a collection mechanic; version unconfirmed)
  - None is clearly a photo bestiary.
  - Sources: [Photographica](https://shuntilettuce.github.io/photographica/); [Realm Finder](https://www.curseforge.com/minecraft/mc-mods/realm-finder); [Photo Screen](https://www.curseforge.com/minecraft/mc-mods/photo-screen); [Exposure](https://modrinth.com:2053/mod/exposure)

### Inferences
- **Existing in-mod guidebooks a phone could unify.** These come from prior knowledge and were not verified in this session:
  - Cobblemon's Pokédex item (added in the 1.6 line)
  - Alex's Mobs' Animal Dictionary
  - Botania's Lexica Botania and Ars Nouveau's Worn Notebook (both Patchouli-based)
  - Twilight Forest's Magic Map / progression book
  - Farmer's Delight's lack of an in-game recipe book (players rely on EMI/JEI)

  A phone "Guides" hub that deep-links into these books, or renders Patchouli books inside the phone screen, would unify them.
- **Recommendation for Cobblemon:**
  - Avoid a straight PC-access clone; Cobblemon Smartphone already does that.
  - Make PC access optional or compatible: detect Cobblemon Smartphone and defer to it.
  - Focus on what only BlockPhone has: camera, Blockgram, Messages, Maps, and notifications.

### Gaps
- I didn't retrieve Reddit (r/Cobblemon, r/feedthebeast) threads quoting player wishes. Statements about desired features are inferred from the existence of addons, not from direct player quotes.
- Download counts for Cobblemon Smartphone and Rotom Phone weren't obtained.

## Concrete phone-app ideas per mod (with data used and difficulty)

### Takeaway
The highest-value, most feasible addons combine BlockPhone's unique camera and social features with mod registries:
- "Cobble-Snap" for Cobblemon
- "WildDex" for the Naturalist and Alex's Mobs Fabric port, plus vanilla mobs
- "Delight Kitchen" recipe app for the Farmer's Delight family
- "Atlas/Biome Collector" for Terralith, OTBWG, and BoP
- "Dungeon Hunter" for YUNG's structures

Difficulty ratings are my own estimates.

### Cited Findings
- Facts each idea relies on, cited above:
  - Farmer's Delight Refabricated and Croptopia Refabricated are on Fabric 1.21.1.
  - Cobblemon 1.7 adds Campfire Pot cooking, riding, held items, herds, and `/pcsearch` ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/cobblemon/files/7247586)).
  - Naturalist has 47 animals and 66 variants ([Modrinth](https://modrinth.com/mod/naturalist/version/2.0.2+1.21.1-fabric)).
  - Serene Seasons Plus has a real-time calendar sync ([Modrinth](https://modrinth.com/mod/serene-seasons-plus/version/Fabric-1.21.1-5.1.1)).
  - Spell Engine is data-driven ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/spell-engine/gallery)).
  - YUNG's Better Dungeons has about 19.4M downloads ([Modrinth](https://modrinth.com/collection/wj37E43i)).

### Inferences
**Mobs/pets**
- **Cobble-Snap / Rotom Camera (Cobblemon)**
  - What it does:
    - Photograph a Pokémon to register "seen" in a photo-dex with species, shiny status, biome, time, and coords from photo metadata.
    - Post the shot to Blockgram with an auto species tag.
    - Run a "Pokémon Snap"-style photo score: centered, size, action pose.
    - Party viewer, plus a spawn and capture notification feed that uses CobblemonEvents.
    - Trainer card profile and trade requests over Messages.
    - Optional PC access, deferring to Cobblemon Smartphone if present.
    - "Ride map" of saved places for 1.7 mounts.
  - Data: Cobblemon species registry, party/PC store, Pokédex data, events.
  - Difficulty: medium-high. Internal APIs change between versions (the 1.7.0 PC change).
- **WildDex (Naturalist, Alex's Mobs Fabric, vanilla)**
  - What it does:
    - A generic "photograph any living entity to catalog it" app.
    - Per-mod completion tracked by namespace, with rarity and biome-where-seen pulled from photo metadata.
    - Badges for a full set, and a Blockgram share card.
  - Data: entity-type registry, spawn biome lists, and the entities in camera view at capture time.
  - Difficulty: medium, and it works with any mob mod. Unique, because no Fabric 1.21.1 photo bestiary was found.
- **Pet Tracker (any tamed entity)**
  - What it does: lists owned or tamed mobs by UUID with last-known position on the Maps app, health, name, and a "pet went missing / is hurt" notification.
  - Data: the vanilla `TamableAnimal` owner field, plus Cobblemon sent-out Pokémon.
  - Difficulty: medium. It needs server-side tracking for unloaded chunks.

**Food/farming**
- **Delight Kitchen (Farmer's Delight Refabricated plus Delight addons, Croptopia Refabricated)**
  - What it does:
    - Recipe browser for cooking pot, cutting board, and skillet recipes, and for Cobblemon's Campfire Pot.
    - "What can I cook with my inventory" filter.
    - Favorites and a shopping list in Notes.
    - Nutrition and effect info.
    - Photograph plated food for a Blockgram "#foodie" feed.
  - Data: the recipe manager (datapack recipe types) and item food components.
  - Difficulty: low-medium.
  - Food delivery (multiplayer): a player lists cooked meals as a "restaurant", others order via Messages, and delivery is fulfilled in person or via a courier quest board. Difficulty: medium-high, because it needs server economy and trust.
- **Farm Almanac / Season Calendar (Fabric Seasons, Serene Seasons Plus, Seasons API)**
  - What it does:
    - Current season and day, with a countdown to the next season.
    - Which crops grow this season (from season crop tags), plus a planting reminder notification.
    - Weather forecast widget.
  - Data: season mod APIs and crop fertility tags.
  - Difficulty: low-medium with a soft dependency.

**Adventure/exploration**
- **Dungeon Hunter / Structure Explorer (YUNG's, Explorify, When Dungeons Arise, vanilla)**
  - What it does:
    - Structure checklist from the structure registry, grouped by mod.
    - "Visited" is confirmed when the player enters structure bounds, or when a photo taken inside one carries a "structure" tag.
    - Saved places pins and explorer achievements.
    - Optional "rumor" hint giving a vague direction to the nearest unvisited structure, rate-limited and server-configurable to avoid trivializing exploration.
  - Data: structure registry, server-side `StructureManager.getStructureAt`.
  - Difficulty: medium.
- **Biome Collector / Travel Guide (Terralith, OTBWG, BoP, vanilla)**
  - What it does:
    - Completion grid of biomes, filled by visiting or photographing them (BlockPhone already stores biome per photo).
    - Each biome page shows the user's best photo, coords, and climate.
    - A "Travel Guide" Blockgram account auto-posts the first discovery.
    - Postcards are sendable through Messages.
  - Data: the biome registry filtered by namespace.
  - Difficulty: low (best effort-to-value ratio).
- **Boss Tracker (Bosses of Mass Destruction, Twilight Forest, Cataclysm-style bosses, vanilla)**
  - What it does: a bestiary of boss entities with kill count, first-kill date, a "trophy" photo, and server-wide "boss defeated" notifications.
  - Data: entity registry, with boss lists in a config or tag; kill events.
  - Difficulty: low-medium.
- **Progression Guide (Twilight Forest)**
  - What it does: a checklist mirroring TF's advancement chain, with next-step hints.
  - Data: advancements.
  - Difficulty: low, but TF isn't on Fabric 1.21.1, so the value only appears if BlockPhone ships on NeoForge.
- **Fishing Log (Tide, Fish of Thieves on Fabric; Aquaculture on NeoForge)**
  - What it does:
    - Catch journal with species, size, biome, time, and weather, plus a photo of the catch.
    - Leaderboards via BlockSocial.
  - Data: fishing loot event, item registry.
  - Difficulty: low-medium.

**Magic/class**
- **Spellbook app (Spell Engine family: Wizards, Paladins, More RPG Classes; Iron's/Ars on NeoForge)**
  - What it does:
    - Learned spells, cooldown widget, and the spell school or class tree.
    - "Spell of the day" tips.
    - Photo mode for spell effects on Blockgram.
  - Data: Spell Engine's data-driven spell registry and player spell containers.
  - Difficulty: medium.
- **Mana monitor**: only meaningful with Botania, Ars, or Iron's (all NeoForge on 1.21.1).
- **Character app (Origins)**
  - What it does: shows the player's origin, its powers, and impact; lets players browse other players' origins on profiles and add an origin badge on Blockgram.
  - Data: Origins component and layer registry.
  - Difficulty: low-medium (Origins 1.21.1 is pre-release).
- **Combat stats (Better Combat)**: weapon attributes and combo info. Low value; optional.

**Building/decoration**
- **Interior Design Catalog / "IKEA" app (Macaw's, Handcrafted, Chipped, Supplementaries, Immersive Furniture)**
  - What it does:
    - Browsable furniture catalog by mod and category, with 3D item renders.
    - Moodboards in Notes.
    - Photograph your build and tag the furniture used.
    - "Home tour" Blockgram posts with likes.
    - Chipped variant browser.
  - Data: item registry by namespace, block tags, Chipped workbench recipes.
  - Difficulty: low-medium. A creative/server "order" option that hands out items is optional and config-gated.

**Camera-driven cross-mod features**
- **Photo Scavenger Hunt**
  - A server admin or player posts a list such as "photograph a Terralith Moonlight Grove, a Naturalist bear, a YUNG's dungeon".
  - Submissions are validated by photo metadata (biome, entity, structure tags), with rewards.
  - Difficulty: medium.
- **Geocaching**
  - Hide a cache (container plus coords), publish a photo clue on Blockgram, and log finds in a guest book.
  - Difficulty: medium.
- **AR-lite overlay**
  - In camera view, show labels for entity names, biome name, and the nearest saved place's distance.
  - Optional "Dex scan" reticle for Cobblemon or WildDex.
  - Difficulty: medium-high (rendering in the camera HUD).
- **Shared Generic "Mod Explorer" engine**
  - One addon-API helper that turns any namespace's registries into a collection app with "seen/collected via photo".
  - Every per-mod addon above becomes mostly config plus art.

**Suggested build order (effort vs. value)**
1. Biome Collector (low)
2. WildDex (medium, unique)
3. Delight Kitchen (low-medium)
4. Structure Explorer (medium)
5. Season Almanac (low-medium)
6. Cobble-Snap (medium-high, biggest audience, but competitors exist)
7. Furniture Catalog (low-medium)
8. Spellbook for Spell Engine (medium)

### Gaps
- Difficulty estimates are my judgment, not sourced.
- I didn't verify the exact Cobblemon 1.7.x Pokédex data API, or whether Cobblemon Smartphone exposes an integration point.
- I didn't check Comforts, Immersive Portals, or Explorify/When Dungeons Arise availability. An Immersive Portals idea ("see through a portal" camera shots) wasn't researched.
