<div align="center">

<img src="branding/banner.gif" alt="Create: Warp &amp; Weft. Punch the cards, thread the loom, and let Create weave your picture!" width="100%">

[![Minecraft LTS: 1.20.1, 1.21.1, 26.1.2, 26.2, 26.3](https://img.shields.io/badge/Minecraft%20LTS-1.20.1%20%7C%201.21.1%20%7C%2026.1.2%20%7C%2026.2%20%7C%2026.3-d23c40?style=for-the-badge&labelColor=182849)](#supported-versions)
[![Tests](https://img.shields.io/github/actions/workflow/status/ISenseHostility/Create-Warp-n-Weft/build.yml?branch=main&style=for-the-badge&label=Tests&labelColor=182849)](https://github.com/ISenseHostility/Create-Warp-n-Weft/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-dba13c?style=for-the-badge&labelColor=182849)](LICENSE)

<a href="https://www.curseforge.com/minecraft/mc-mods/create-warp-weft"><img src="branding/badges/curseforge.png" alt="Download on CurseForge" height="40"></a>
<a href="https://fabricmc.net/use/"><img src="branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/create"><img src="branding/badges/requires-create.png" alt="Requires Create" height="40"></a>
<br>
<a href="#supported-versions"><img src="branding/badges/lts-1.20.1.png" alt="Minecraft 1.20.1, long-term support" height="40"></a>
<a href="#supported-versions"><img src="branding/badges/lts-1.21.1.png" alt="Minecraft 1.21.1, long-term support" height="40"></a>
<a href="#supported-versions"><img src="branding/badges/lts-26.x.png" alt="Minecraft 26.1.2 to 26.3, long-term support" height="40"></a>

[Features](#features) · [How it works](#how-it-works) · [Punching the cards](#cards) · [Recipes](#recipes) · [Installation](#installation) · [Supported versions](#supported-versions) · [FAQ](#faq) · [Building](#building) · [Support](#support)

</div>

<a name="about"></a>
<img src="branding/headers/about.gif" alt="About" width="100%">

**Create: Warp & Weft** is an addon for [Create](https://www.curseforge.com/minecraft/mc-mods/create) about weaving, the way real mills did it two hundred years ago. You draw a picture by punching holes in a chain of **punch cards**. A **Jacquard Head** reads them, one card for every turn of the shaft, and the **Power Loom** below it weaves your picture into cloth. Then hang it on your wall, or use it as a carpet.

<div align="center">
<img src="branding/in-game/weaving.gif" alt="In the game: a Power Loom weaving a heart, row by row, while the punch cards turn above it" width="640">
</div>

<a name="features"></a>
<img src="branding/headers/features.gif" alt="Features" width="100%">

- **🃏 Draw your own patterns:** every punch card is one row of 16 stitches. Up to 16 cards make a chain, and shorter chains repeat. You can copy a chain onto another one.
- **🧵 Sixteen colors of thread:** give each of the 16 warp threads its own color, and change the shuttle's color between rows.
- **⚙️ Runs on rotation:** one turn of the shaft weaves one row. You can see it happen: the threads go up, the shuttle flies through, and the cloth grows.
- **🖼️ Cloth for every surface:** hang it on walls, floors and ceilings. Cloths next to each other join up, so you can make pictures as big as you like.
- **🌈 No cards, no problem:** without a Jacquard Head, the loom weaves stripes in the colors of the warp.
- **🔴 Cards for redstone:** a **Card Reader** reads the same punch cards, and gives a redstone signal as strong as the number of holes. Use it to switch your machines on and off in a fixed order.
- **📦 Made for factories:** funnels, hoppers and belts bring in thread and take out cloth. The loom has a slot for every color, and equal cloths stack.
- **🥽 At home in Create:** Ponder scenes, goggle readouts, stress, wrenches, clipboards, schematics and Create's own item tooltips.

<a name="how-it-works"></a>
<img src="branding/headers/how-it-works.gif" alt="How it works" width="100%">

<img src="branding/how-it-works.gif" alt="Punch a picture in the cards, thread the loom, spin it with a shaft, and hang up the cloth" width="100%">

1. **Place a Power Loom** and connect a shaft to its left or right side. Put a **Jacquard Head** on top.
2. **Punch the cards:** right-click with a Punch Card Chain in your hand, and draw your picture.
3. **Put the cards in the head** by right-clicking it. An empty hand takes them out again.
4. **Load thread** by right-clicking the loom with Thread Spools, or let a funnel, hopper or belt do it.
5. **Pick the colors:** right-click the loom to open its screen. Click a warp thread with a spool to change its color, or hold **Shift** to change all 16. Click the shuttle to change the other color. A Clipboard copies the colors to other looms.
6. **Spin it.** One cloth takes 16 rotations: a minute at 16 RPM, or less than four seconds at 256 RPM.

A cloth uses two spools of thread: one for the warp and one for the shuttle.

<div align="center">
<img src="branding/in-game/loom-screen.png" alt="The Power Loom's screen, with a half-finished heart" width="560">
</div>

> [!TIP]
> New to weaving? Hold **W** over the loom, the head, the card reader, the cards, a spool or a cloth in your inventory, and Ponder shows you how it works.
>
> Is the loom standing still? Look at it with goggles on. They tell you which color of thread it is waiting for. On the Jacquard Head, they show which card it is at.

<a name="cards"></a>
<img src="branding/headers/cards.gif" alt="Punching the cards" width="100%">

<img src="branding/cards-to-cloth.gif" alt="Where a card has a hole, the warp thread is lifted and you see its color. Where it has none, the shuttle's thread goes over it." width="100%">

The threads that run from top to bottom are the **warp**, and the thread that the shuttle carries from side to side is the **weft**. Where a card has a **hole**, the warp thread goes up and you see the warp's color. Where it has **no hole**, you see the shuttle's color.

Click or drag to punch holes, and do it again to close them. The buttons add and remove cards, and can invert, mirror or clear the whole picture. The card at the bottom is woven first.

**To copy a chain,** hold it in your offhand and another chain in your main hand. Right-click, and press **Copy offhand**.

<div align="center">
<img src="branding/in-game/card-screen.png" alt="The screen where you punch the cards, with a heart" width="560">
</div>

**Cards also work as redstone.** Right-click a **Card Reader** with a chain, and connect a shaft to its left or right side. Every rotation brings the next card, and the signal is as strong as the number of holes in it: none for a blank card, and 15 or 16 holes for the strongest. It comes out at the front and the back. After the last card, the first one comes again.

<a name="recipes"></a>
<img src="branding/headers/recipes.gif" alt="Recipes" width="100%">

<img src="branding/recipes.gif" alt="The crafting recipes. They are written out below." width="100%">

- **Power Loom:** a loom, two shafts, two andesite casings and two andesite alloy.
- **Jacquard Head:** four brass sheets, a cogwheel and three string.
- **Card Reader:** two brass sheets, an electron tube, two shafts and an andesite casing.
- **Punch Card Chain:** six paper and two string.
- **Thread Spools:** a stick and any wool make two spools of that color. Eight spools around a dye give them all that color.

<div align="center">
<img src="branding/in-game/wall.png" alt="In the game: woven cloths on a wall, with a big cogwheel made of four of them, and a red carpet" width="640">
</div>

<a name="installation"></a>
<img src="branding/headers/installation.gif" alt="Installation" width="100%">

Download the file for your Minecraft version and loader from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/create-warp-weft) and put it in your `mods` folder, together with what it needs:

| Minecraft | Loader | Also needs |
| --- | --- | --- |
| 26.1.2, 26.2, 26.3 | [Fabric](https://fabricmc.net/use/) | [Create Fly](https://www.curseforge.com/minecraft/mc-mods/create-fly) 6.0.9 or newer, [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 1.21.1 | [NeoForge](https://neoforged.net/) | [Create](https://www.curseforge.com/minecraft/mc-mods/create) 6.0.10 or newer |
| 1.20.1 | [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) | [Create](https://www.curseforge.com/minecraft/mc-mods/create) 6.0.8 or newer |
| 1.20.1 | [Fabric](https://fabricmc.net/use/) | [Create Fabric](https://www.curseforge.com/minecraft/mc-mods/create-fabric) 6.0.8 or newer, [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |

In multiplayer, both the server and the players need it, just like Create.

<a name="supported-versions"></a>
<img src="branding/headers/supported-versions.gif" alt="Supported versions" width="100%">

Every version below is a long-term support (**LTS**) version: they all have the same features, and all get new ones and bug fixes.

| Minecraft | Fabric | Forge | NeoForge | Support |
| --- | :---: | :---: | :---: | --- |
| 26.3 | ✅ |  |  | Latest, **LTS** |
| 26.2 | ✅ |  |  | **LTS** |
| 26.1.2 | ✅ |  |  | **LTS** |
| 1.21.1 |  |  | ✅ | **LTS** |
| 1.20.1 | ✅ | ✅ | ✅ | **LTS** |

The gaps are versions that Create isn't out for. There is no official Create for Minecraft 26.x yet, so those files are for [Create Fly](https://www.curseforge.com/minecraft/mc-mods/create-fly), an unofficial port of Create to Fabric.

<a name="faq"></a>
<img src="branding/headers/faq.gif" alt="FAQ" width="100%">

**My loom turns, but it doesn't weave.**<br>
It needs thread for all 16 warp threads and for the shuttle, in the colors you picked. Goggles and the loom's screen tell you what is missing. It also stops when the output is full of a different cloth.

**How do I use more than two colors?**<br>
Give the warp threads different colors for changes from left to right, and change the shuttle while the loom is weaving for changes from bottom to top. A new shuttle color starts with the next row. A new warp color starts with the next cloth, because those threads are already on the loom.

**How much thread fits in the loom?**<br>
It has 16 slots. Funnels, hoppers and belts fill one of them with each color, so there is always room for the others. You can fill more of them by hand.

**Can I make bigger pictures?**<br>
Yes. Weave one cloth for each piece, and hang them next to each other. There are no borders, so you won't see where one ends and the next begins.

**How much stress does it use?**<br>
A Power Loom uses 4 SU for every RPM, so 64 SU at 16 RPM. A Card Reader uses half of that.

**Can a Card Reader play more than 16 cards?**<br>
Yes, with more chains. Put a hopper full of them on top, and an empty one below. Hoppers, funnels and belts only take a chain out after all of its cards were read, and then the next one goes in. Redstone dust also powers the block it lies on, and that switches off a hopper next to it, so put the dust on glass.

**Can I give more looms the same colors?**<br>
Yes, with Create's Clipboard. Right-click a loom to copy the colors of its warp and shuttle, and left-click another loom to paste them.

**Does it work with schematics?**<br>
Yes. For every cloth, the Schematicannon needs one with the same picture and colors, so weave those first. Looms keep the colors you picked, but you add the thread and the punch cards yourself.

**What are the warp and the weft?**<br>
The two directions of thread in every woven cloth. The warp is stretched on the loom, and the weft goes over and under it.

<a name="building"></a>
<img src="branding/headers/building.gif" alt="Building from source" width="100%">

You need Java 25 to run Gradle, and Java 17 and 21 for the older versions of Minecraft. Gradle finds them itself if they are installed. On Windows, use `gradlew.bat` instead of `./gradlew`.

| Command | What it does |
| --- | --- |
| `./gradlew build` | Makes all six jars, in `versions/<version>/build/libs` |
| `./gradlew :neoforge-1.21.1:runClient` | Starts the game with Create and this mod |
| `./gradlew :neoforge-1.21.1:runGameTests` | Runs the in-game tests |
| `python3 tools/test_jars.py --accept-eula` | Tests the finished jars on real servers, with a world from the last release |
| `tools/client_test/run.sh neoforge-1.21.1` | Plays the game without a screen: it uses everything and takes screenshots |
| `python3 tools/make_resources.py` | Makes the models, textures and recipes again after changing the script |

Replace `neoforge-1.21.1` with the name of any other folder in [`versions/`](versions).

| Folder | What is in it |
| --- | --- |
| `shared/all` | Everything that is the same everywhere: the rules of weaving, how things look, the screens and the tests |
| `shared/create` | The code for 1.20.1 and 1.21.1, which use Create |
| `shared/create-fly` | The code for 26.x, which uses Create Fly |
| `shared/minecraft-1.20.1` | What 1.20.1 has in another place or format, such as the recipes |
| `versions` | One small project for every version, with its settings and what only that loader needs |

**Publishing:** the [publish](.github/workflows/publish.yml) workflow tests every version and uploads the files to CurseForge when you publish a release on GitHub. It needs a repository secret named `CURSEFORGE_TOKEN` (a [CurseForge API token](https://legacy.curseforge.com/account/api-tokens)) and a repository variable named `CURSEFORGE_PROJECT_ID` (`1914090`). Start it by hand for a dry run. The changelog comes from [`CHANGELOG.md`](CHANGELOG.md), and the text of the CurseForge page is in [`curseforge.html`](curseforge.html).

**Branding:** the images are drawn in code too. See [`branding/`](branding).

<a name="support"></a>
<img src="branding/headers/support.gif" alt="Support" width="100%">

Found a bug, or have an idea? Open an [issue](https://github.com/ISenseHostility/Create-Warp-n-Weft/issues). For a bug, please include your Minecraft, loader and Create versions, and your `latest.log`.

Create: Warp & Weft is a fan-made addon. It isn't made or endorsed by the Create team or Mojang.

<img src="branding/footer.gif" alt="Happy weaving. Psst: punch cards wove cloth long before computers." width="100%">

<div align="center">

© 2026 ISenseHostility, under the [MIT License](LICENSE)

</div>
