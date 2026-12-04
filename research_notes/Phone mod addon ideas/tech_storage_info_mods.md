# BlockPhone addon ideas: tech, automation, storage and information mods (Fabric 1.21.1)

Research method note: only WebSearch was usable in this session. Direct fetches of modrinth.com, api.modrinth.com (HTTP 403 / DNS refusal by the session proxy) failed, so exact current download counts and the full loader tabs could not be read directly. Everything under "Cited Findings" comes from search-result summaries of Modrinth, CurseForge, GitHub or wiki pages. Claims marked "(background knowledge, unverified)" in Inferences come from general knowledge of these mods and were NOT confirmed in this session. Check them before building.

## Q1. Which target mods are on Fabric 1.21.1, which are NeoForge-only, and which Fabric alternatives exist?

### Takeaway
On 1.21.1 the big tech/storage mods have mostly moved to NeoForge. Create (officially), AE2, Mekanism, Modern Industrialization, official Sophisticated Backpacks, Create Railways Navigator and (probably) Tom's Simple Storage are NeoForge-only on 1.21.1. On Fabric 1.21.1 you get Refined Storage 2, Oritech, Tech Reborn, Waystones, JourneyMap, FTB Quests, EMI, SecurityCraft (unofficial port), plus unofficial ports of Create and AE2. The best first targets for a Fabric 1.21.1 phone are information/navigation mods (Waystones, JourneyMap, FTB Quests, EMI), then Refined Storage 2 and Oritech/Tech Reborn on the tech side.

### Cited Findings
**Create (and Create addons)**
- Create Wiki support table: 1.21.1 is "Continued Support" on NeoForge, while the official Fabric port is listed as "Skipped" for 1.21.1. Create is developed mainly on NeoForge, and a separate team maintains the Fabric port. — [Create Wiki: Supported Game Versions](https://wiki.createmod.net/users/development-status)
- Latest official Create for 1.21.1 is 6.0.10 (Modrinth, published April 21, 2026). — [Creators-of-Create GitHub releases](https://github.com/Creators-of-Create/Create/releases); [Modrinth Create changelog](https://modrinth.com/mod/create/changelog)
- Unofficial community Fabric ports of Create 6.0.10 for 1.21.1 exist on GitHub. Their completeness is self-claimed and unverified. — [sanufsoiii/create-unofficial v6.0.10-fabric-1.21.1](https://github.com/sanufsoiii/create-unofficial/releases/tag/v6.0.10-fabric-1.21.1); [Livinglive234/createfabric v6.0.10](https://github.com/Livinglive234/createfabric/releases/tag/v6.0.10)
- "Create Fly" is an independent Fabric port of Create. It lists 1.21.8 through 1.21.11 and 26.x, NOT 1.21.1. — [Create Fly (Modrinth)](https://modrinth.com/mod/create-fly); [Create Fly (CurseForge)](https://www.curseforge.com/minecraft/mc-mods/create-fly)
- Create Railways Navigator: the latest 1.21.1 builds (0.9.0/0.9.1-C6, about April 2026) are NeoForge. An older changelog promised Fabric builds "after the update of Create Fabric", and I found no later confirmation. A known, possibly outdated, issue: it does not find connections across Steam 'n' Rails waypoints. — [CRN 1.21.1-beta-0.9.1-C6](https://modrinth.com/mod/create-railways-navigator/version/1.21.1-beta-0.9.1-C6?dep=1); [CRN changelog](https://modrinth.com/mod/create-railways-navigator/changelog)

**Applied Energistics 2**
- Official AE2 for 1.21.1 is NeoForge-only (for example 19.2.12). — [AE2 19.2.12 on Modrinth](https://modrinth.com/mod/ae2/version/19.2.12?dep=1)
- "Applied Energistics 2: Fabricated" is an unofficial community Fabric port (1.21.1 build 19.2.18). It keeps the same mod ID, and its fluid units are 81,000 per bucket, so worlds are not portable between loaders. The AE2 team does not support it. — [Modpack Index: AE2 Fabricated](https://www.modpackindex.com/mod/228868/applied-energistics-2-fabricated)
- Extended AE 1.21.1 is a NeoForge build. — [Extended AE 1.21.1-2.0.1-neoforge](https://modrinth.com/mod/extended-ae/version/1.21.1-2.0.1-neoforge)

**Refined Storage**
- Refined Storage 2 has Fabric 1.21.1 builds (for example refinedstorage-fabric-2.0.9.jar). Recent changelogs mention the Portable Grid, and the Autocrafting Monitor now showing crafting-task state. — [Refined Storage on Modrinth](https://modrinth.com/mod/refined-storage/version/eWiykVl5); [Refined Storage on CurseForge](https://www.curseforge.com/minecraft/mc-mods/refined-storage/files/6391988)

**Mekanism and Fabric tech alternatives**
- Mekanism 1.21.1 is NeoForge-only, and its CurseForge page calls it "currently in alpha, not recommended for widespread use in modpacks". "Dead's Mekanism Port" is an unofficial NeoForge fork and not a Fabric option. — [Mekanism CurseForge file](https://www.curseforge.com/minecraft/mc-mods/mekanism/files/6297061); [Dead's Mekanism Port](https://www.curseforge.com/minecraft/mc-mods/deads-mekanism-port)
- Modern Industrialization is "now exclusive to NeoForge as of Minecraft 1.20.4", so it is not a Fabric 1.21.1 option. About 1.1M total downloads (SkinMC aggregate). — [SkinMC: Modern Industrialization](https://skinmc.net/project/modern-industrialization)
- Oritech has both Fabric and NeoForge 1.21.1 builds (oritech-fabric-1.21.1-1.0.1.jar). About 30.2M CurseForge downloads at capture time. Open source. Newer builds target 26.1.2. It added compat recipes for Tech Reborn. — [Oritech CurseForge](https://www.curseforge.com/minecraft/mc-mods/oritech); [Oritech GitHub](https://github.com/Rearth/Oritech); [Oritech 0.9.1](https://modrinth.com/mod/oritech/version/0.9.1?dep=1)
- Tech Reborn is Fabric-only ("A Forge version is not planned going forward"), MIT-licensed, and uses Team Reborn Energy. — [Tech Reborn CurseForge](https://www.curseforge.com/minecraft/mc-mods/techreborn); [Tech Reborn Forge port page (mentions TR Energy)](https://www.curseforge.com/minecraft/mc-mods/tech-reborn-port)

**Storage / backpacks**
- Official Sophisticated Backpacks for 1.21.1 (3.24.7.1223) is NeoForge. An unofficial Fabric port has 1.21.1 builds (3.21.1.x) and needs Sophisticated Core (Unofficial Fabric Port). — [SB official 1.21.1](https://modrinth.com/mod/sophisticated-backpacks/version/1.21.1-3.24.7.1223); [SB unofficial Fabric port](https://www.curseforge.com/minecraft/mc-mods/sophisticated-backpacks-unofficial-fabric-port/files/6099411)
- Tom's Simple Storage: one third-party compatibility list names it under 1.21.1 NeoForge only. This is weak evidence. — (search summary of a CurseForge compatibility list; no direct page confirmed)

**Information / navigation / quests**
- JourneyMap has Fabric 1.21.1 builds (6.0.x) that implement "JourneyMap API v2.0.0". It can import Xaero waypoints. JourneyMap Integration (Fabric 1.21.1) shows FTB Chunks claims. — [JourneyMap 1.21.1-6.0.1+fabric](https://modrinth.com/mod/journeymap/version/1.21.1-6.0.1+fabric); [JourneyMap Integration 1.21.1 fabric](https://modrinth.com/mod/journeymap-integration/version/1.21.1-1.7.1+fabric)
- Waystones has Fabric 1.21.1 builds (21.1.x, up to about 21.1.45) that require Balm. It runs on client and server. 21.1.35 added a scrollable list and personal aliases. — [Waystones 21.1.33+fabric-1.21.1](https://modrinth.com/mod/waystones/version/21.1.33+fabric-1.21.1?dep=1); [Waystones CurseForge files](https://www.curseforge.com/minecraft/mc-mods/waystones/files/all)
- FTB Quests (Fabric) has 1.21.1 builds (2101.1.28 dated Jul 27, 2026; 2101.1.35 referenced by QuestBridge). It requires FTB XMod Compat. — [FTB Quests Fabric file](https://www.curseforge.com/minecraft/mc-mods/ftb-quests-fabric/files/8520043); [QuestBridge](https://www.curseforge.com/minecraft/mc-mods/questbridge)
- EMI has Fabric 1.21.1 builds (1.1.23) with a published API classifier. EmiApi exposes EmiRecipeManager "with lookup methods for all recipes EMI knows about". — [EMI CurseForge](https://www.curseforge.com/minecraft/mc-mods/emi); [EMI on Modrinth](https://modrinth.com/project/emi/)
- JEI 1.21.1 files surfaced are NeoForge. TMRV (JEI plugins on EMI) is NeoForge for 1.21.1. — [JEI CurseForge file](https://www.curseforge.com/minecraft/mc-mods/jei/files/5846880); [TMRV](https://www.curseforge.com/minecraft/mc-mods/tmrv/files/8336857)
- SecurityCraft: an unofficial Fabric port lists 1.21.1 (Java 21, Fabric API). The original has a Camera Monitor and Mine/Sentry Remote Access Tool. — [SecurityCraft Fabric (CurseForge)](https://www.curseforge.com/minecraft/mc-mods/securitycraft-fabric); [SecurityCraft releases](https://github.com/Geforce132/SecurityCraft/releases)
- CC: Restitched is a Fabric port of CC:Tweaked with fewer peripheral addons. CC:C Bridge (Create to CC peripherals) is claimed for 1.21.1 on both loaders, but other listings show NeoForge only for 1.21.1, so this conflicts. — [CC: Restitched](https://www.github.com/cc-tweaked/cc-restitched); [CC:C Bridge](https://curseforge.com/minecraft/mc-mods/cccbridge)

### Inferences
- Availability table (Fabric 1.21.1):
  - **Confirmed Fabric 1.21.1:** Refined Storage 2, Oritech, Tech Reborn, Waystones, JourneyMap, FTB Quests, EMI.
  - **Unofficial Fabric ports only:** Create 6.0.10 (GitHub forks), AE2 ("Fabricated"), Sophisticated Backpacks/Core, SecurityCraft.
  - **NeoForge-only:** official Create and its addons (Steam 'n' Rails, Create Big Cannons and Railways Navigator likely follow Create), official AE2 and its addons (ExtendedAE, AE2WTLib-NeoForge), Mekanism, Modern Industrialization, JEI (probably), Tom's Simple Storage (probably).
- (Background knowledge, unverified) Jade, WTHIT, REI, Xaero's Minimap / World Map, Patchouli, FTB Chunks (Fabric), Heracles/Argonauts, CC:Tweaked and Powah are believed to have shipped Fabric 1.21.1 builds. Check each Modrinth versions tab before committing.
- Strategic implication: the Create and AE2 addons are the most "wanted" but, on Fabric 1.21.1, they would target unofficial forks with unstable internals. Alternatives: (a) make BlockPhone's addon API loader-agnostic (Architectury/multiloader) so the addons can also ship on NeoForge, or (b) build Fabric-native addons for RS2, Oritech, Tech Reborn and the info mods first.
- Energy-agnostic approach: on Fabric most tech mods expose Team Reborn Energy (`EnergyStorage`) and Fabric Transfer API (`Storage<ItemVariant>` / `Storage<FluidVariant>`) (background knowledge, unverified). One generic "Power and Tanks Monitor" app built on those standard APIs would cover Tech Reborn, Oritech, Industrial Revolution and others at once.

### Gaps
- Exact current Modrinth/CurseForge download totals for most mods could not be retrieved (Modrinth blocked in this session). Only Oritech (~30.2M CF) and Modern Industrialization (~1.1M aggregate) surfaced.
- Not confirmed via sources in this session: Fabric 1.21.1 status of Jade, WTHIT, REI, Xaero's Minimap/World Map, Patchouli, FTB Chunks, Heracles, Tom's Simple Storage, Steam 'n' Rails, Create Big Cannons, Powah, CC:Tweaked.
- Whether Create's official Fabric port will ever backfill 1.21.1 (wiki says "Skipped").

## Q2. Per-mod phone-app ideas, the data/API each would use, API ecosystem and difficulty

### Takeaway
The highest value-to-effort apps are read-only "dashboard" apps tied to a linked block (pair the phone with a controller/terminal/station, then read its state remotely), plus push notifications through BlockPhone's notification system. Remote control (crafting requests, teleports, train dispatch) is higher effort and needs server-side validation.

### Cited Findings
- EMI exposes a public recipe-lookup API (EmiApi / EmiRecipeManager) with an api-classifier artifact for compile-only use. — [EMI CurseForge](https://www.curseforge.com/minecraft/mc-mods/emi)
- JourneyMap ships a versioned public API (v2.0.0 for 1.21.1). — [JourneyMap 1.21.1-6.0.1+fabric](https://modrinth.com/mod/journeymap/version/1.21.1-6.0.1+fabric)
- Refined Storage 2 has a Portable Grid and an Autocrafting Monitor that shows task state. Modrinth projects are available through Modrinth's Maven for build dependencies. — [Refined Storage Modrinth](https://modrinth.com/mod/refined-storage/version/eWiykVl5)
- Waystones supports personal aliases and a scrollable list (21.1.35). — [Waystones CurseForge files](https://www.curseforge.com/minecraft/mc-mods/waystones/files/all)
- Create Railways Navigator already implements a "DB Navigator"-style route planner and a station Schedule Board (arrivals/departures, clock time or minutes-until). — [CRN CurseForge](https://www.curseforge.com/minecraft/mc-mods/create-railways-navigator)
- Oritech is open source on GitHub. — [Oritech GitHub](https://github.com/Rearth/Oritech)

### Inferences (app ideas; data sources partly background knowledge, verify against each mod's code)

**Create** (NeoForge official; Fabric only via unofficial forks on 1.21.1)
- "CreateRail" / train app: live train list, positions on the BlockPhone map, next-stop ETA per station, alerts like "train arriving at your saved station". Data: Create's global railway manager (trains, schedules, stations, signals) (background knowledge). Precedent: CRN. Difficulty: **medium-hard**, because Create internals are not a stable API and differ in the Fabric forks.
- "Kinetics" app: pair with a Stressometer/Speedometer or a Display Link target and show SU capacity vs usage, with an overstress push alert. Difficulty: **medium**.
- "Logistics" (Create 6 stock keeper / packager network, background knowledge): browse network stock and order packages from the phone, like a Create-flavored wireless terminal. Difficulty: **hard**.
- Clipboard sync: mirror Create Clipboard text into BlockPhone Notes. Difficulty: **easy**, since the clipboard stores data in item components.
- Steam 'n' Rails: extra track types and conductors on the train map. Create Big Cannons: "Artillery" app showing cannon loadouts, or a fire-control spotter that uses the phone camera to mark coordinates (gate behind server config). Both are **hard** and NeoForge-first.

**Applied Energistics 2** (NeoForge; unofficial Fabric port)
- "ME Network" app: phone acts as a wireless terminal linked to a Wireless Access Point. It shows network contents with search, storage cell usage and power, and lets you request crafts. Data: AE2's public `appeng.api` (grid, storage service, crafting service) (background knowledge: AE2 has a long-standing public API and the AE2WTLib addon ecosystem). Difficulty: **medium** for read-only, **hard** for full terminal.
- "Crafting Jobs" notifications: CPU status, job done/failed pushed to BlockPhone notifications. Difficulty: **medium**.

**Refined Storage 2** (Fabric 1.21.1 confirmed). **Best storage target.**
- "RS Grid" app: link to a Controller or Wireless Transmitter, then search items, view storage disk usage and energy, and request autocrafting. Show the Autocrafting Monitor task states plus a completion notification. Data: RS2 API module (background knowledge: RS2 publishes an API artifact). Difficulty: **medium**.

**Mekanism** (NeoForge-only, alpha on 1.21.1). Flag as a NeoForge addon.
- "Mek Control" app: Fission/Fusion reactor temperature, damage and burn rate, with a SCRAM button and meltdown alerts. Also induction matrix charge, turbine and boiler status. Data: multiblock tile data, or its existing CC:Tweaked computer integration (background knowledge). Difficulty: **medium-hard**.

**Fabric tech alternatives**: Oritech, Tech Reborn, Industrial Revolution (background knowledge).
- "PowerGrid" generic app: pair with any block that exposes Team Reborn Energy or Fabric Transfer API storage, and show stored/max energy, fluid tank contents, inventory fullness and a machine active/idle flag. One addon would cover many Fabric mods. Difficulty: **easy-medium**.
- Oritech-specific: fusion reactor / particle accelerator status, drone port delivery tracking ("your package arrived") (background knowledge of Oritech features). Difficulty: **medium**.

**Sophisticated Backpacks / Storage** (NeoForge official; unofficial Fabric port)
- "Backpack" app: view your backpack contents and upgrades, and use the "Storage Finder" to search linked Sophisticated Storage chests and controllers for an item and get a map pin. Difficulty: **medium**.

**Tom's Simple Storage** (likely NeoForge-only on 1.21.1)
- Phone acts as a "Wireless Terminal" (the mod already has wireless/adv. wireless terminals per background knowledge). Difficulty: **easy-medium**.

**Recipe viewers** (EMI confirmed Fabric 1.21.1; REI likely; JEI NeoForge)
- "Recipes" app: search any item, browse recipes and uses, bookmark a recipe into Notes, and share a recipe card via BlockSocial Messages. EMI's EmiRecipeManager makes this **easy-medium**. Could plug into the in-game browser as a "wiki".

**Jade / WTHIT** (unconfirmed Fabric 1.21.1 in this session)
- "Scanner" app: point the phone camera at a block and get a Jade/WTHIT-style info card (machine progress, energy, growth stage), then save it as a photo caption. Reuse their plugin data providers. Difficulty: **medium**.

**Maps**: Xaero's Minimap/World Map, JourneyMap, FTB Chunks.
- Two-way waypoint sync: BlockPhone "saved places" become map-mod waypoints and vice versa. Share a waypoint in Messages and the receiver gets a one-tap "add waypoint". JourneyMap has a public API (**easy-medium**). Xaero has no documented public API (background knowledge), so integration is **medium-hard** (mixins or reading its waypoint files).
- FTB Chunks: "Claims" app showing your team's claimed and force-loaded chunks, plus claim/unclaim from the phone. Difficulty: **medium**.

**Quests**: FTB Quests (Fabric 1.21.1 confirmed), Heracles.
- "Quests" app: quest book on the phone, with progress and "quest completed" notifications, plus a share-achievement post to Blockgram. Difficulty: **easy-medium**.

**Waystones** (Fabric 1.21.1 confirmed)
- "Waystones" app: list activated waystones on the phone map with their aliases. Optional teleport from the phone, gated by XP cost or a "needs signal" rule. Difficulty: **easy** for listing, **medium** for teleport. Blay09 publishes a Waystones API, and Balm is required (background knowledge for the API).

**Patchouli** (unconfirmed 1.21.1 Fabric)
- "Books" app: open any Patchouli guidebook in the phone browser without carrying the book. Difficulty: **easy-medium**.

**SecurityCraft** (unofficial Fabric 1.21.1 port)
- "CCTV" app: view linked Security Cameras through BlockPhone's camera rendering. Alarm and intrusion push notifications. Difficulty: **medium-hard**, because of render-to-texture from remote cameras.

**CC:Tweaked / CC: Restitched**
- "Pocket Terminal" app: run a linked pocket computer or a rednet chat bridge in a phone window. Optionally let Lua scripts send BlockPhone notifications. That makes the phone the general "glue" for any machine CC can read. Difficulty: **medium**.

### Gaps
- Not verified in this session: exact API package/class names for Create, AE2, RS2, Mekanism, Waystones, Jade/WTHIT, Xaero, FTB Chunks/Quests, Patchouli. All API statements other than EMI and JourneyMap rest on background knowledge.
- No source confirmed whether Xaero's mods have an official addon API in 1.21.1.

## Q3. Precedents (wireless terminals, display links, pocket computers, tablets), and what remote monitoring/control players ask for

### Takeaway
"Access my base from anywhere" items are a proven pattern: AE2 wireless terminals (with a whole addon library), RS portable/wireless grids, CC pocket computers, SecurityCraft camera/remote tools, and CRN's train navigator item. The one gap with an existing workaround is push notifications. Someone built a mod just to forward AE2 crafting-complete toasts to desktop OS notifications, which suggests demand for completion alerts that a phone notification system could serve natively.

### Cited Findings
- AE2 Wireless Terminal Library (AE2WTLib) is a whole addon library around wireless terminals. Players also had a Wireless Crafting Terminal (3x3 grid integrated). — [AE2WTLib](https://www.curseforge.com/minecraft/mc-mods/ae2wtlib); [Wireless Crafting Terminal](https://www.curseforge.com/minecraft/mc-mods/wireless-crafting-terminal)
- "AE2 Desktop Notifications" forwards AE2 crafting-completion toasts to the OS notification system. This is evidence of demand for completion alerts. — [AE2 Desktop Notifications](https://www.curseforge.com/minecraft/mc-mods/ae2-desktop-notifications)
- AEA-AEE addon added more detailed crafting-monitor states ("Blocked", "Pattern Times"). — [AEA-AEE](https://www.curseforge.com/minecraft/mc-mods/aea-aee)
- Refined Storage has a Portable Grid, and RS2's Autocrafting Monitor shows task state. — [Refined Storage Modrinth](https://modrinth.com/mod/refined-storage/version/eWiykVl5)
- Create Railways Navigator offers a route planner "inspired by the DB Navigator" and a Schedule Board for arrivals/departures with clock or countdown times. It is basically a train app on a handheld item. — [CRN CurseForge](https://www.curseforge.com/minecraft/mc-mods/create-railways-navigator)
- SecurityCraft has a Camera Monitor and Mine/Sentry Remote Access Tool. A separate "Camera Monitoring" mod has a portable item to view authorized cameras away from the station. — [SecurityCraft releases](https://github.com/Geforce132/SecurityCraft/releases); [Camera Monitoring](https://www.curseforge.com/minecraft/mc-mods/camera-monitoring-fully-customizable)
- CC:C Bridge lets CC:Tweaked monitor and interact with Create machines, and CC: CreateCompat Plus adds peripherals for tanks, boilers and power meters. These are players' current DIY route to remote dashboards. — [CC:C Bridge](https://curseforge.com/minecraft/mc-mods/cccbridge)
- Waystones players got personal aliases and a scrollable list in 21.1.35. — [Waystones files](https://www.curseforge.com/minecraft/mc-mods/waystones/files/all)
- Map users want cross-mod waypoint sharing. Third-party bridges exist (JourneyMap imports Xaero waypoints; Ember's Atlas imports Xaero/JourneyMap/FTB Chunks; WayLink shares chat waypoints across JourneyMap/Xaero for 1.21.4+). — [JourneyMap changelog](https://modrinth.com/mod/journeymap/changelog?page=9); [Ember's Atlas](https://www.curseforge.com/minecraft/mc-mods/embers-atlas); [WayLink](https://modrinth.com/mod/waylink)

### Inferences
- Player-valued traits of precedents (from what features got added): access from anywhere with a range or "booster" limit, search, and status at a glance. Players also want alerts when a long task ends (AE2 Desktop Notifications), and existing gaps are often filled by CC scripting, which is powerful but high-friction.
- BlockPhone's distinct advantages: one device instead of many terminals; a shared notification center; social sharing (post a factory screenshot with live stats, share waypoints/recipes in Messages); and a "signal" mechanic (range tied to a cell tower or wireless access point) for balance, similar to AE2 WAP range.
- Recommended starter addons by value and feasibility on Fabric 1.21.1:
  1. Waystones app (easy).
  2. Quests app for FTB Quests (easy-medium).
  3. EMI Recipes app (easy-medium).
  4. JourneyMap waypoint sync (easy-medium).
  5. Generic PowerGrid/Tanks monitor via Fabric Transfer API and Team Reborn Energy (easy-medium).
  6. Refined Storage 2 grid and crafting alerts (medium).
  7. Create and AE2 apps later, ideally via a multiloader build targeting NeoForge.

### Gaps
- I could not retrieve specific Reddit (r/feedthebeast, r/CreateMod) threads with remote-monitoring feature requests. The searches returned no relevant posts. Demand evidence above is indirect: it comes from addons that exist, not from quoted player requests.
- No direct evidence found on what players disliked about existing wireless terminals (range limits, battery charging, etc.). That is background knowledge only.
- OpenComputers tablets and Integrated Dynamics were not researched (neither is believed to be on Fabric 1.21.1; unverified).
