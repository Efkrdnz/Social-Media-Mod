# Release plan

Each mod gets its own page on Modrinth and CurseForge. The pages are in [pages/](pages/), written in Markdown, which both sites accept. The GIFs they show are planned in [FOOTAGE.md](FOOTAGE.md).

| Mod | Page | Needs | Footage |
|---|---|---|---|
| BlockPhone | [blockphone.md](pages/blockphone.md) | Fabric API (MCEF optional, for the Browser) | P1 to P12 |
| BlockSocial | [blocksocial.md](pages/blocksocial.md) | BlockPhone | S1 to S7, W1 |
| BlockTech | [blocktech.md](pages/blocktech.md) | BlockPhone | T1 to T4 |
| Spy Tech | [spytech.md](pages/spytech.md) | BlockPhone, BlockTech | X1 to X7 |
| BlockBank | [blockbank.md](pages/blockbank.md) | BlockPhone | B1 to B3 |
| BlockCasino | [blockcasino.md](pages/blockcasino.md) | BlockPhone, BlockBank | C1 to C3 |

The GIFs are in [pages/media/](pages/media/), named by clip id, so the pages' image links work as they are. Filmed so far: P1 to P3, P5, P7 to P12, S1 to S7, W1, T1, T2, X7, B1 and C1. The rest (P4, P6, T3, T4, X1 to X6, B2, B3, C2, C3) are still to film; until then their images show as broken links. Upload the GIFs with the page (Modrinth's gallery or CurseForge's images) and swap in the hosted URLs.

The example app (`example-app/`) is not released. It is the template for other modders, and the BlockPhone page links to it.

## Every page follows the same layout

1. **Hero GIF**: the one clip that sells the mod, at the top.
2. **One-paragraph pitch**: what it is, in plain words.
3. **Needs**: the required mods, as links, near the top. People install add-ons separately, so this must be impossible to miss.
4. **Features**: one short section per feature, each with its GIF or screenshot.
5. **Crafting**: the recipes, so survival players can find them.
6. **For server owners**: gamerules and config. Every mod here must be installed on the server too.
7. **Add-ons / part of a family**: links to the other mods, marked optional.
8. **FAQ and known limits.**

## Shared settings for every project

- **Version**: 0.1.0 for Minecraft 1.21.1, Fabric. Mark the first files as **Beta**.
- **Environment**: client **and** server required, for all six.
- **License**: still All-Rights-Reserved in `fabric.mod.json`. Pick one before uploading; both sites ask for it.
- **Icon**: each mod needs a 512×512 icon (the app icon from its phone app, scaled up without smoothing).
- **Gallery**: still screenshots from `docs/images/` plus a frame from each GIF.
- **Links**: the GitHub repository is private right now. Leave the Source link out until it's public, and add an Issues link (GitHub issues or a Discord) so testers can report bugs.

## Placeholders to replace before pasting

- `<link: BlockPhone>` and the other `<link: ...>` tags: the mod's Modrinth or CurseForge URL. Each site wants links to its own pages.
- `![...](media/xx.gif)`: GIFs must be uploaded first (to the project's gallery, or anywhere with a public URL), then the path replaced with that URL. Relative paths don't work on either site.

## Release order

1. **BlockPhone** first: everything else needs it.
2. **BlockSocial** on the same day: it's the biggest reason to play with friends.
3. **BlockTech** and **BlockBank** a few days later, as "new add-on" news.
4. **BlockCasino** right after BlockBank, since it needs it.
5. **Spy Tech** last. It needs BlockTech, and it is the most shareable footage (satellite strikes, exploding cameras), so it makes a good second wave.

## To fix before release

- Spy Tech's `fabric.mod.json` description says "Minephone" while the mod is still called BlockPhone. Make it match whichever name you choose.
- Choose the license.
- Test once on a dedicated server (not just LAN).
