# BlockPhone + BlockSocial

A pixel-art phone for Minecraft (Fabric 1.21.1), and a social media add-on for it.

- **BlockPhone** (`phone/`): camera, gallery, notes, maps with a coordinate saver, a real browser and an in-game web. Other mods can add apps.
- **BlockSocial** (`social/`): Blockgram, to share photos with players on your world, and later with everyone.

Status: early skeleton. The phone item, home screen and app API work; the apps are placeholders. See [docs/DESIGN.md](docs/DESIGN.md) for the plan.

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
