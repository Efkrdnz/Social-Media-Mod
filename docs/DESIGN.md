# BlockPhone + BlockSocial: design

Two Fabric mods for Minecraft 1.21.1, built from this one repository.

| Mod | Folder | Mod id | What it is |
|---|---|---|---|
| **BlockPhone** | `phone/` | `blockphone` | The phone: camera, gallery, notes, maps, browsers, settings. Works on its own, offline, single-player or multiplayer. |
| **BlockSocial** | `social/` | `blocksocial` | Add-on that requires BlockPhone. Adds **Blockgram**, a photo-sharing app with a World feed and a Global feed. |

Players who want only the phone, or servers that want no online features, install BlockPhone alone.

## Look and feel

- **Pixel-art style**: the phone body, status bar and app chrome are drawn as flat pixel rectangles so they stay crisp at every GUI scale. App icons are 16×16 textures drawn at 2× size.
- **The phone** is an item (`blockphone:phone`). Right-click it, or press **P** (rebindable) while it is in your inventory, to open the home screen.
- **Home button** at the bottom of the phone goes back one screen. On the home screen it closes the phone.
- The game keeps running while the phone is open (no pause).

## BlockPhone apps

| App | Plan |
|---|---|
| **Camera** | *Built.* Takes over the view while you keep moving and looking around. Click to take a photo; scroll to zoom (1×–8×); selfie mode (front view of your player); filters (Vivid, Mono, Sepia, Warm, Cool). Saves to the Gallery with where and when it was taken. |
| **Gallery** | *Built.* Photos and F2 screenshots in two tabs, thumbnail grid, photo viewer with previous/next, full screen and delete. Later: albums, favourites, print a photo as an item or show it in an item frame. |
| **Notes** | Text notes stored per player. Export a note to a written book. |
| **Maps** | Minimap and full map of explored terrain. **Coordinate saver**: name, dimension, icon, colour. Distance and direction to a saved spot, optional in-world waypoint beam, send coordinates to a friend. |
| **Browser** | The real web through **MCEF** (Chromium for Minecraft). Optional dependency: the app says what to install if MCEF is missing. Server owners can disable it. |
| **BlockWeb** | An in-game web. Players build simple sites (pages of text, images from their gallery, links) and host them on the server. No real internet needed. |
| **Settings** | Wallpaper, sounds, key hints, phone options. |

Later ideas: calculator, flashlight, clock/weather, battery and charger block, phone tiers and cases.

### App API

Other mods add apps to the home screen from their client entrypoint:

```java
PhoneApps.register(id, name, icon, home -> new MyAppScreen(home));
```

or implement `PhoneApp` directly. App screens extend `AppScreen` (phone body, status bar, coloured title bar) or `PhoneScreen` (full screen). BlockSocial uses this API to add Blockgram, so the API is proven by a real consumer from day one.

### How the camera works

- **Entering the camera** closes the phone. The HUD and hand are hidden and a pixel-art viewfinder is drawn instead (corner brackets, focus box, mode, zoom, filter, zoom bar, last photo, key hints).
- **Controls**: attack or use (left/right click) takes a photo, mouse wheel zooms, **R** toggles selfie, **V** cycles filters, **G** opens the Gallery, **Esc** goes back to the phone. R, V and G are rebindable under *Controls → BlockPhone*.
- **Selfie** switches to the front third-person view, the same view as F5 pressed twice.
- **Capture**: the frame is read just before the HUD would be drawn, so the photo shows only the world (no viewfinder, HUD or hand). It is scaled to at most 1920 px, the filter is applied exactly, and it is written off the render thread.
- **Viewfinder filter preview** is a colour tint that approximates the filter; the saved photo has the exact filter.
- **Files**: `.minecraft/blockphone/photos/<date>.png`, with a `<date>.json` next to it holding time, world, dimension, coordinates, photographer, filter, selfie and zoom. The JSON is what Blockgram posts will use for captions and locations.
- **Mixins** (client only): input (`MinecraftClient.handleInputEvents`), Escape (`Keyboard.onKey`), scroll (`Mouse.onMouseScroll`), zoom (`GameRenderer.getFov`), HUD replacement and capture (`InGameHud.render`).

## BlockSocial: Blockgram

- **Post** a photo from the Gallery with a caption.
- **Feed**, **likes**, **comments**, **profiles**, **follows**. Later: **DMs**, **stories**, notifications.
- Two feeds in the app, as tabs:

### World feed (first)

- Posts belong to the world or server they were made on.
- Stored by the Minecraft server in the world save (`<world>/blocksocial/`), as SQLite or JSON plus image files.
- Images travel client → Minecraft server → other clients over Fabric networking, compressed and capped in size (for example 512×512), sent in chunks and cached on the client.
- Identity is the Minecraft player; there are no extra accounts.
- Works in single-player and LAN too.

### Global feed (later)

Posts visible to every player of the mod, on any server, like a social network in the game.

```
Minecraft client  ⇄  BlockSocial API (HTTPS + WebSocket)  ⇄  Database + image storage
```

- **Accounts with no passwords**: the mod proves the player owns their Minecraft account through Mojang's session server, the same check Minecraft servers do. The account is tied to the player's UUID.
- **Backend**: a small API server, Postgres, and object storage for images (such as Cloudflare R2 or S3).
- **Uploads only from the in-game camera**: the client sends images it captured itself rather than files from disk. That does not stop a modified client, so server-side checks are still needed.
- **Server owners** can turn the Global feed off in the config.

**Before launching the Global feed**, these must be in place:
- Report, block and mute; admin tools to remove posts and ban accounts.
- Automated image screening.
- Terms of service and a privacy policy. Many players are children, so child-privacy laws (such as COPPA and GDPR) apply.
- A check against Mojang's usage guidelines for services built around Minecraft.
- Someone to run and pay for the service for as long as the mod is used.

The World feed and the Global feed share one data model (post, author, image, caption, likes, comments), so the Global feed is a new storage backend rather than a rewrite.

## Roadmap

1. **Phone 0.1**: phone item, home screen, app API, Camera, Gallery, Notes, Maps with the coordinate saver. *(Done: item, home screen, app API, Camera with selfie, zoom and filters, Gallery with viewer.)*
2. **Phone 0.2**: BlockWeb, Browser (MCEF), Settings.
3. **Social 0.1**: World feed with posts, likes, comments and profiles.
4. **Social 0.2**: DMs, stories, notifications.
5. **Social 1.0**: Global feed, backend, Mojang login, moderation tools.

## Build setup

- Minecraft 1.21.1, Fabric Loader 0.19.5, Fabric API 0.116.19+1.21.1, Yarn 1.21.1+build.3.
- Loom 1.17.21 on Gradle 9.9.3 (wrapper), Java 21. Newer Loom versions need Java 25.
- `./gradlew build` builds both jars into `phone/build/libs/` and `social/build/libs/`.
- `./gradlew :social:runClient` starts a dev client with both mods. `:phone:runClient` starts one with the phone only.

## Open questions

- **License**: `fabric.mod.json` says `All-Rights-Reserved` as a placeholder until one is chosen.
- **Names**: BlockPhone, BlockSocial, Blockgram and BlockWeb are working names.
- **Photo items**: a new item that renders its image, or vanilla maps?
- **Zoom sensitivity**: lower mouse sensitivity while zoomed in, like the spyglass?
- **Battery**: on by default, or a config option?
