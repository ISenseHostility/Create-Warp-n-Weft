<img src="logo.gif" alt="Create: Warp &amp; Weft" width="520">

# Branding

The logo, banners, diagrams, section headers and badges for Create: Warp & Weft. They are all drawn in code, from the
HTML pages in [`src/`](src), and rendered with Chromium, so they stay crisp and can be rendered again when something
changes.

## Assets

| File | Size | Used for |
| --- | --- | --- |
| [`icon.png`](icon.png) | 512 × 512 | Project avatar on CurseForge |
| [`icon.gif`](icon.gif) | 512 × 512 | The same icon, animated. Its first frame is `icon.png` |
| [`logo.gif`](logo.gif) | 1473 × 300 | Icon and wordmark, transparent background |
| [`banner.gif`](banner.gif) | 1600 × 512 | Animated banner at the top of the README and the CurseForge page. Sixteen frames, one for every row of the cloth |
| [`banner.png`](banner.png) | 1600 × 512 | The same banner, standing still |
| [`how-it-works.gif`](how-it-works.gif) | 1600 × 464 | The four steps |
| [`cards-to-cloth.gif`](cards-to-cloth.gif) | 1600 × 560 | How holes become a picture |
| [`recipes.gif`](recipes.gif) | 1600 × 1432 | The crafting recipes |
| [`footer.gif`](footer.gif) | 1600 × 208 | Closing banner |
| [`headers/`](headers) | 1600 × 160 | Section headers |
| [`badges/`](badges) | 80 px high | Download, loader, LTS, dependency and GitHub badges. Show them at `height="40"` |
| [`in-game/`](in-game) | 640 to 960 px wide | Pictures and a clip from the game |
| [`warpweft.png`](../shared/all/resources/warpweft.png) | 256 × 256 | The mod icon in the game |

Every GIF has a PNG of the same name next to it, for places that don't show GIFs. It is the first frame, except for the
banner. Don't delete the PNGs, because older versions of the CurseForge page load them.

The badges are rendered at twice their display size, so they stay sharp on high-density screens.

## Where they're used

- [`README.md`](../README.md) uses relative paths.
- [`curseforge.html`](../curseforge.html) loads the images from
  `https://raw.githubusercontent.com/ISenseHostility/Create-Warp-n-Weft/main/branding/…`, so changes show up there once
  they are on the `main` branch.

## Rendering

```bash
cd branding
npm install
npx playwright install chromium
npm run render              # everything
npm run render -- headers/  # only outputs whose path contains "headers/"
npm run render -- .gif      # only what moves
```

[`render.js`](render.js) lists every output. To add a section header or badge, add a line to its `headers` or `badges`
list and render again.

| Source | What it draws |
| --- | --- |
| [`src/lib/pixel.js`](src/lib/pixel.js) | The palette, the patterns, the sprites, and helpers for movement, cloth, looms, dithering, glows and frames. The 32 × 32 mod icon is `PX.icon()` |
| [`src/lib/base.css`](src/lib/base.css) | Fonts, the wordmark style and chips |
| [`src/banner.html`](src/banner.html) | The banner (200 × 64 pixel scene at 8×), `?frame=0` to `15` |
| [`src/header.html`](src/header.html) | Section headers, `?title=…&icon=…` |
| [`src/badge.html`](src/badge.html) | The badges |
| [`src/how-it-works.html`](src/how-it-works.html), [`src/cards.html`](src/cards.html), [`src/recipes.html`](src/recipes.html) | The diagrams |
| [`src/icon.html`](src/icon.html), [`src/logo.html`](src/logo.html), [`src/footer.html`](src/footer.html) | The rest |

## Movement

A page that moves hands its drawing to `show` in [`pixel.js`](src/lib/pixel.js), which draws one frame at a time. `clock`
holds the current frame, and everything that moves reads it, mostly through `loop` and `sway`. A frame takes 80 ms. The
banner and the icon are older, and get their frame from the address.

- The first frame has to be the picture without any movement, because it is also the PNG.
- At the end of the loop, everything has to be back in its place.
- To add movement to a page, list it with `moving` in [`render.js`](render.js).

## Palette

| Color | Hex | Used for |
| --- | --- | --- |
| Ink | `#090d18` | Outlines |
| Indigo | `#182849` `#21365e` `#3d5f95` | Panels, walls, badges |
| Madder red | `#c4323a` `#ea5a4f` `#ff9a7c` | Thread, the second half of the wordmark |
| Brass | `#dba13c` `#ffd978` | The ampersand, icons, rails |
| Cream | `#f4e4c1` | Text, punch cards, cloth |

## Credits

- Fonts: Jersey 10, Silkscreen and Pixelify Sans, under the SIL Open Font License ([`src/fonts/OFL.txt`](src/fonts/OFL.txt)).
- CurseForge and GitHub glyphs: [Simple Icons](https://simpleicons.org) (CC0).
- Everything else is drawn for this mod, under its [MIT License](../LICENSE). No Minecraft or Create textures are used,
  apart from what is visible in the pictures in `in-game/`.
