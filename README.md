# BlockPhone + BlockSocial

A pixel-art phone for Minecraft (Fabric 1.21.1), and a social media add-on for it.

- **BlockPhone** (`phone/`): camera, gallery, notes, maps with a coordinate saver, a real browser and an in-game web. Other mods can add apps.
- **BlockSocial** (`social/`): Blockgram, to share photos with players on your world, and later with everyone.

Status: early development. Working: the phone item, home screen, app API, **Camera** (zoom, filters, selfie) and **Gallery** (photos and screenshots, viewer). The other apps are placeholders. See [docs/DESIGN.md](docs/DESIGN.md) for the plan.

## Camera controls

| Key | Action |
|---|---|
| Left or right click | Take a photo |
| Mouse wheel | Zoom |
| R | Selfie on/off |
| V | Next filter |
| G | Open the Gallery |
| Esc | Back to the phone |

R, V and G can be changed under *Options → Controls → Key Binds → BlockPhone*. Photos are saved in `.minecraft/blockphone/photos/`.

## Build

Requires Java 21.

```bash
./gradlew build
```

Jars end up in `phone/build/libs/` and `social/build/libs/`.

## Run in development

```bash
./gradlew :social:runClient
```

This starts Minecraft with both mods. Craft a phone (iron ingots around a glass pane, redstone and a copper ingot), or find it in the Tools tab, then right-click it or press **P**.
