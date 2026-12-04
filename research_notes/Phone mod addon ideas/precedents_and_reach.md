# Precedents and Reach: In-Game Phones with App Systems (for BlockPhone addon ideas)

Research date: 2026-12-04. Network note: modrinth.com, api.modrinth.com, curseforge.com, docs.lbscripts.com and minecrafthub.io could NOT be fetched from this session (host blocked). Figures for those sites come from search-result snippets only and should be re-checked on the live pages. GitHub was reachable.

## Minecraft precedents: which phone/device app types exist and were popular?

### Takeaway
Every Minecraft phone/device mod converges on the same core set (camera + gallery, messaging/chat, music, notes, browser, app store, settings) and then differentiates through compat apps that act as a remote for other mods (Waystones teleport, Ender Chest, storage networks, quest books) and Simple Voice Chat calling. The closest direct competitor, MCphone, already ships on Fabric 1.21.1 with exactly this pattern and an addon SPI.

### Cited Findings
- MCphone (GitHub november521/mcphone) ships 15 built-in apps: Camera, Photos, Music, Chat, Clock, Weather, Notes, Ender Chest, Teleport Stone, Browser, Reader, Quest Book, Terminal, App Store, Settings. — [GitHub mcphone](https://github.com/november521/mcphone)
- MCphone optional integrations: Curios, Waystones, MCEF (embedded Chromium browser), NetMusic, Patchouli, GuideME, Immersive Engineering, FTB Quests, and AE2 / Refined Storage / Tom's Simple Storage. Builds for 1.21.1 NeoForge and Fabric, 1.20.1, 1.21.11 and 26.1.2. 127 GitHub stars. It has an Addon API document and a list of third-party mods built on its app SPI. Other features: offhand display, drag-to-reorder home pages, resource-pack reskinning. — [GitHub mcphone](https://github.com/november521/mcphone)
- Modern Phone (CurseForge): messaging, calls, photos, social media, PIN protection, server-saved data; lists 1.21.1 on NeoForge, Forge, Fabric. — [CurseForge Modern Phone](https://www.curseforge.com/minecraft/mc-mods/modern-phone) (via search snippet)
- MikasRevs Phone: multiplayer messages, social apps, GPS, optional Simple Voice Chat integration; 1.21.1 builds are NeoForge, Fabric only on 26.1.2. — [CurseForge MikasRevs Phone](https://www.curseforge.com/minecraft/mc-mods/mikasrevs-phone/files/all) (via search snippet)
- Cobblemon Smartphone: a Cobblemon-specific phone with a Fabric 1.21.1 build (1.0.5), which shows demand for a phone app themed on one large mod. — [CurseForge Cobblemon Smartphone](https://www.curseforge.com/minecraft/mc-mods/cobblemon-smartphone/files/7276067) (via search snippet)
- Phone: MC-Device has Fabric 1.21.1 jars (minedevice-fabric-1.21.1-1.1.3); its page calls it experimental and it adds electronic devices and household appliances. — [CurseForge Phone: MC-Device](https://www.curseforge.com/minecraft/mc-mods/phone-mc-device/files/8479438) (via search snippet)
- MrCrayfish's Device Mod (1.12.2 laptop) addon ecosystem: Device Mod Apps Mod adds the Mineium Web Browser (build your own in-game website), Minetunes (music player) and an Emoji Keyboard. — [mc-mod.net Device Mod Apps](https://www.mc-mod.net/device-mod-apps-mod/)
- Community-requested Device Mod addons included CalculatorPlus, Gitweb Builder, Craytunes, a Discord application and Super Mario (a user wishlist, not a verified catalogue). — [Aternos forum](https://board.aternos.org/thread/41079-mrcrayfish-s-device-mod-addons/)
- MrCrayfish's own "Light Switch App" addon adds lights you control remotely from an app, an early example of the redstone-remote idea. — [relatedrepos MrCrayfish Light-Switch-App](https://relatedrepos.com/gh/MrCrayfish/Light-Switch-App)
- The Ultreon devices-mod fork carries the Device Mod forward and includes GitWeb sites (a player-authored in-game web) and App Certificates. — [GitHub Ultreon devices-mod](https://github.com/Ultreon/devices-mod)
- CC:Tweaked pocket computers are handheld computers that take wireless or ender-modem upgrades. Ender modems have no range limit and work across dimensions. Rednet gives ID-based message passing. The pocket API manages upgrades. — [tweaked.cc modem](https://tweaked.cc/peripheral/modem.html); [tweaked.cc](https://tweaked.cc/)
- Simple Voice Chat phone-call addons are a whole category:
  - Simple Phone Call: a server plugin for 1.21–1.21.4 with /call, a ringtone, /answer and /decline. An answered call creates a private voice group.
  - RP Voice Additions (Fabric 1.21.8): phone calls, radio, emergency calls, optional cell towers.
  - Mobile Networks (NeoForge 1.21.1): calls with answer, decline, mute and hang-up.
  - An older Phone Mod (Forge 1.16.5): number-based calls.
  — [Modrinth Simple Phone Call](https://modrinth.com/plugin/simple-phone-call) (via search snippet), [Modrinth pixelphone](https://modrinth.com/mod/pixelphone) (snippet; which addon the snippet describes was not confirmed)

### Inferences
- MCphone is BlockPhone's direct Fabric 1.21.1 competitor. Its compat list is a ready-made reference for which integrations phone-mod users ask for: teleports (Waystones), remote storage (AE2/RS/Tom's), quests/guides (FTB Quests/Patchouli/GuideME), music, real web (MCEF). BlockPhone can stand out with the social layer (Blockgram/Messages) and with original, Minecraft-native fun apps rather than copying that list.
- The recurring app pattern is "remote control for something in the world": light switch, Ender Chest, storage terminal, teleport. These apps are the stickiest because they change gameplay; cosmetic apps don't.
- Voice calling through Simple Voice Chat is clearly wanted (at least four independent addons), but no Fabric 1.21.1 phone owns it. A "BlockPhone Calls" addon that uses SVC groups (ringtone, answer/decline, contacts from Messages) fills a gap.
- The player-authored web (Mineium, GitWeb) is a proven fun mechanic that BlockPhone's in-game web already maps to. Shop sites and server wikis are natural extensions.

### Gaps
- No download counts for any Minecraft phone mod could be retrieved (Modrinth/CurseForge blocked), so their relative popularity is unknown.
- No ranking of the most-used MrCrayfish Device Mod community apps or CC:Tweaked pocket programs was found.
- OpenComputers tablets, Bedrock Marketplace phone add-ons and roleplay-server phone plugins (e.g. Spigot phone GUIs) were not researched because the tool budget ran out.
- Create's Clipboard and the Waystones UI were not researched as UI precedents.

## Other games: which phone apps are standard and translate to Minecraft?

### Takeaway
GTA RP phones (LB Phone, qb-phone, NPWD) set the de facto "standard app list": social feed (Twitter clone), photo social (Instagram clone), messages/calls/contacts, camera/gallery, bank, garage/vehicles, marketplace/ads (Yellow Pages), dating (Tinder clone), mail, crypto, racing, houses, police records, plus short-video, music and radio. Most of these map cleanly onto Minecraft systems (economy, horses/boats/minecarts, homes/claims, trading, mobs/bosses).

### Cited Findings
- LB Phone built-ins include:
  - InstaPic: photo/video sharing and friends' live streams.
  - Birdy: likes, reposts, replies, trending and DMs.
  - Trendy: short videos with text-to-speech and music.
  - Spark: swipe to meet friends (dating).
  - Garage: see your cars and where they are, call a valet.
  Apps can be renamed or disabled, and developers add custom apps (with UI) through exports. — [Cfx.re LB Phone thread](https://forum.cfx.re/t/esx-qb-ox-standalone-lb-phone-advanced-performance-friendly-phone/4943569)
- LB Phone supports UI-less custom apps that simply trigger a function on open, and full UI apps. An official app template repo exists. — [LB Phone app template](https://github.com/lbphone/lb-phone-app-template); [LB custom apps docs](https://docs.lbscripts.com/phone/custom-apps) (snippet)
- Third-party app packs advertise extra LB Phone apps: Lookup, Music, Radio, News, PicChat (unverified bundle). — [FiveMX listing](https://fivemx.com/free/lb-phone-all-apps-free/)
- qb-phone features: Garages, Mails, Banking (balance/transfer), Racing (create races), App Store, MEOS (police record search), Houses. Screenshots also show Advert, Crypto, Gallery, Settings, Phone, Twitter, WhatsApp. — [GitHub qb-phone](https://github.com/qbcore-framework/qb-phone)
- NPWD default apps: Twitter, Matchmaker (dating), Marketplace, Messaging, Calling, Camera, Contacts, Notes, Calculator, Settings (themes, frames, icon sets). External apps hook in via npwd-hooks; reported tweets can be logged to Discord webhooks. — [GitHub NPWD](https://github.com/project-error/npwd)
- A separate "3-in-1 Job Phone – Eats | Rides | Parcel" FiveM resource shows delivery, ride-hailing and courier job apps as a category. — [Cfx.re 3-in-1 Job Phone](https://forum.cfx.re/t/3-in-1-job-phone-eats-rides-parcel-sleek-ui-custom-props-clothing/5371082)
- GTA V phone: email, texts, job checklist, quick save, contacts, settings, internet, Snapmatic (camera/selfies), Trackify (mission tracker). The internet app buys vehicles and trades stocks on BAWSAQ. Lifeinvader is a Facebook parody where you "stalk" people for in-game freebies. — [GTA Fandom iFruit](https://gta.fandom.com/wiki/IFruit)
- The real-world GTA V iFruit companion app offered Los Santos Customs car customisation and Chop the dog training, which fed back into the game. — [PhoneArena](https://www.phonearena.com/news/GTA-V-gets-two-companion-apps-including-iFruit-for-car-customization-and-doggy-training_id47535)
- Watch Dogs makes the phone a hacking tool: change traffic lights during chases, alter citizens' records. — [Game Informer best cellphones](https://www.gameinformer.com/b/features/archive/2017/05/01/the-best-cellphones-in-video-games.aspx) (via search snippet)
- The Sims 4 phone community mods add food-delivery apps and a language-learning app, and Plumfruit is a phone-style app suite. — [Snootysims Sims 4 phone apps](https://snootysims.com/wiki/sims-4/sims-4-phone-apps-and-mods/)

### Inferences (translation to Minecraft, as idea fodder)
- Twitter/Birdy becomes a "Blockgram text feed" or server-wide shoutbox. Instagram/InstaPic is already Blockgram; add stories and "live" spectate links.
- Garage becomes "Stable/Garage": find your horse, boat, minecart, elytra, or a mod's vehicles; "valet" summons a tamed mount.
- Bank becomes a wallet that hooks server economies (emeralds / economy mods). Marketplace/Advert/Yellow Pages becomes a player shop board or trade-request listings.
- Dating becomes a lighthearted "Pet Match" (adopt tamed animals) or a "Squad Finder" for looking-for-group play.
- Racing becomes elytra, boat or horse race creator with checkpoints and leaderboards. Houses becomes a home/claim manager (with claim-mod compat).
- MEOS/police records becomes a server moderation/ban-lookup app for roleplay servers. Dark web becomes an anonymous "Whisper" board or an illager black market.
- BAWSAQ stocks becomes a fluctuating villager-trade price index or crop market. Lifeinvader "stalk for freebies" becomes following a server's NPC shops for coupons.
- Watch Dogs hacking becomes a redstone remote (toggle doors, lamps, pistons from the phone with a range or tower requirement).
- Job apps (Eats/Rides/Parcel) become courier and delivery quests between players or villagers.

### Gaps
- Cyberpunk 2077 (messages from fixers), Bully and Sims core phone app lists were not found in reliable sources.
- The Roblox Brookhaven phone feature list wasn't found; search only returned unofficial apps.
- No "most-used app" usage data exists for FiveM phones; popularity is inferred from which apps every major phone ships by default.
- LB Phone's full built-in list (official docs) could not be loaded.

## Ranking: biggest Fabric 1.21.1 mods and modpacks for compat reach

### Takeaway
Modrinth's 1.21.1 search sorted by downloads is led by performance/library mods (Fabric API, Sodium, Iris, Entity Culling, Mod Menu, Lithium, ImmediatelyFast, YACL, Xaero's Minimap, Sodium Extra). Among content mods, the biggest reach targets for compat apps are Xaero's maps, JEI/REI/EMI, Cobblemon (which also anchors the biggest Fabric 1.21.1 modpacks) and Simple Voice Chat. Create has NO official Fabric 1.21.1 release, only unofficial ports, so a Create app is a weak target on Fabric 1.21.1.

### Cited Findings
- Modrinth 1.21.1 search snapshot, by downloads (order approximate; counts garbled in the snippet): Fabric API, Sodium, Iris Shaders, Entity Culling, Mod Menu, Lithium, ImmediatelyFast, YetAnotherConfigLib, Xaero's Minimap, Sodium Extra. — [Modrinth 1.21.1 search](https://modrinth.com/discover/mods?v=1.21.1) (via search snippet)
- All-version Modrinth totals (minecrafthub.io, read Oct 2026): Sodium ~237.9M, Iris ~185M, Xaero's Minimap ~114.6M, JEI ~80.7M, Cobblemon ~35.9M. — [minecrafthub.io best mods](https://minecrafthub.io/articles/best-minecraft-mods) (via search snippet)
- The most-downloaded 1.21.1 Fabric modpack (list checked Nov 2026) is the official Cobblemon modpack at ~11M downloads. Pocketcraft lists it at ~9.6M and Modrinth showed 4.21M in one snapshot, so the figures conflict by source and date. — [minecrafthub.io modpacks](https://minecrafthub.io/articles/best-minecraft-modpacks); [Pocketcraft](https://pocketcraft.net/cobblemon-modpacks); [Modrinth Cobblemon modpack](https://modrinth.com/modpack/minecraft_cobblemon)
- Other Fabric 1.21.1 Cobblemon packs: Cobblemon Definitive (+70 QoL/perf mods), CobblemonOP!, Cobbled Together, Even Better Cobblemon (50+ mods), Pokedachis, Cobblemon x Create (~91.1K). — [Pocketcraft](https://pocketcraft.net/cobblemon-modpacks); [CurseForge Cobblemon definitive](https://www.curseforge.com/minecraft/modpacks/cobblemon-definitive)
- Create 6.0.x for 1.21.1 is NeoForge. The Create Wiki marks the Create Fabric 1.21.1 row as "Skipped". Only unofficial Fabric 1.21.1 ports exist (e.g. LeDok's Create 6.0.11 port, a 6.0.10 port). — [Create Wiki supported versions](https://wiki.createmod.net/users/development-status); [LeDok port](https://github.com/ledokua/Create-1.21.1-fabric-unofficial); [Modrinth Create 1.21.1-6.0.1](https://modrinth.com/mod/create/version/1.21.1-6.0.1)
- Simple Voice Chat is a proximity voice mod with an addon ecosystem and an API used by phone-call addons. — [Modrinth Simple Voice Chat](https://www.modrinth.com/mod/simple-voice-chat) (via search snippet)

### Inferences
- Priority compat targets by reach x fit (unverified ordering, because 1.21.1-specific counts were unavailable):
  1. Xaero's Minimap/World Map: Maps app shows Xaero waypoints and shares waypoints in Messages.
  2. Cobblemon: Pokédex-style app, party/PC viewer, battle invites over Messages, "Pokégram" photo filters. Cobblemon Smartphone proves demand, and Cobblemon packs are the largest Fabric 1.21.1 pack audience.
  3. Simple Voice Chat: calls, voice notes, walkie-talkie and radio.
  4. JEI/REI/EMI: a recipe lookup app.
  5. Waystones: a teleport app.
  6. Farmer's Delight Refabricated: a recipe/cooking app.
  7. Sophisticated Backpacks or storage mods: an inventory/storage remote.
- Performance mods (Sodium/Iris) offer no app hooks, but BlockPhone must be compatible with them (Iris shaders with the camera/screenshot pipeline) because nearly every player has them.
- A "Cobblemon pack compat bundle" (Cobblemon + Xaero + SVC + JEI/EMI + Waystones) probably reaches the largest Fabric 1.21.1 modpack audience.
- Do not lead with Create on Fabric 1.21.1 because there is no official port.

### Gaps
- Exact Fabric-1.21.1-filtered download rankings and counts (Modrinth API/CurseForge blocked). Re-check modrinth.com/discover/mods?g=categories:fabric&v=1.21.1&s=downloads directly.
- Couldn't verify the Fabric 1.21.1 status of Fabulously Optimized, Better MC, Farmer's Delight Refabricated, Supplementaries, Sophisticated Backpacks, Waystones, or EMI download totals.

## Utility / quality-of-life app ideas

### Takeaway
Clock, weather, music, notes, camera and calculator are table stakes (MCphone, NPWD and GTA all ship them). Differentiation comes from Minecraft-native twists: a moon-phase/slime-chunk/raid clock, alarm-to-skip-night, jukebox-disc music, a redstone remote, and voice calls over SVC.

### Cited Findings
- MCphone already ships Clock, Weather, Music (NetMusic compat), Notes, Camera, Terminal. — [GitHub mcphone](https://github.com/november521/mcphone)
- NPWD ships Calculator and Notes as defaults. — [GitHub NPWD](https://github.com/project-error/npwd)
- Remote light control via an app existed in the MrCrayfish Device Mod ecosystem. — [relatedrepos Light-Switch-App](https://relatedrepos.com/gh/MrCrayfish/Light-Switch-App)
- SVC call addons implement ringtone, answer/decline, mute, hang-up, emergency calls, radio and cell towers. — [Modrinth Simple Phone Call](https://modrinth.com/plugin/simple-phone-call) (snippet); search summary of RP Voice Additions / Mobile Networks (snippet)
- LB Phone third-party packs include Radio and News apps. — [FiveMX](https://fivemx.com/free/lb-phone-all-apps-free/)

### Inferences (idea list; these are original suggestions, not sourced facts)
- Clock+: day/night, moon phase (slime and phantom odds), days survived, "time to sleep" alert, an alarm that wakes you at a set time.
- Weather: rain/thunder forecast (server-side weather timer), with a lightning-rod/trident alert.
- Compass/Finder: spawn, last death point, bed, lodestones, and structure hints from explorer maps.
- Flashlight: dynamic light while held (with LambDynamicLights compat).
- Music: play owned jukebox discs, Etched custom discs or AudioPlayer audio; a shared "listening party" through SVC.
- Radio: SVC broadcast channels or server stations. Walkie-talkie: push-to-talk groups. Voice notes in Messages.
- Redstone Remote: pair a "Phone Receiver" block and toggle it from the app; range limited by cell-tower blocks.
- Screenshot Share: post Iris-shaded shots to Blockgram, with Gallery albums per world.
- Fun originals inspired by the precedents: Pet Match (dating parody), Villager Stocks (BAWSAQ parody), Squad Finder, Elytra Race creator, Courier Jobs, Bounty Board, Mob Dex/bestiary, Boss Tracker, Server Ads/Yellow Pages, anonymous "Whisper" board, Home/Claim manager, Death Recap.

### Gaps
- Didn't verify the current Fabric 1.21.1 APIs or availability of Etched, AudioPlayer or LambDynamicLights.
- No usage data on which utility apps players actually open most in phone mods.
