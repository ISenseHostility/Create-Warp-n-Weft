/*
 * Create: Warp & Weft: a tiny pixel-art engine shared by every branding page.
 *
 * Art is drawn on small canvases (1 canvas pixel = 1 art pixel) and scaled up
 * with nearest-neighbour sampling, so every output image stays crisp.
 * Everything is deterministic: random scenery uses a seeded generator.
 */
(function (global) {
  'use strict';

  // ---------------------------------------------------------------- palette
  const C = {
    ink: '#090d18',        // outlines

    // Indigo: the weaver's workshop after dark.
    w0: '#0b1224',
    w1: '#111c36',
    w2: '#182849',
    w3: '#21365e',
    w4: '#2d4877',
    w5: '#3d5f95',
    w6: '#5579ae',
    w7: '#7c9cc8',

    // Madder: the red thread that runs through everything.
    r0: '#571322',
    r1: '#8a1f2e',
    r2: '#c4323a',
    r3: '#ea5a4f',
    r4: '#ff9a7c',

    brass: '#dba13c',
    brassLight: '#ffd978',
    brassPale: '#fff3c4',
    brassDark: '#a26a22',
    brassDeep: '#613b16',

    white: '#ffffff',
    cream: '#f4e4c1',
    creamLight: '#fffaea',
    creamDim: '#dcc499',
    creamDark: '#ae8f66',
    creamDeep: '#735839',

    // Andesite.
    a0: '#24272f',
    a1: '#3b3f49',
    a2: '#555a65',
    a3: '#727880',
    a4: '#93999d',
    a5: '#b8bdbe',

    green: '#74c05a',
    greenLight: '#b6ec93',
    greenDark: '#47883d',

    wood: '#8a5a36',
    woodLight: '#b98450',
    woodPale: '#d9a86c',
    woodDark: '#5f3a22',
    woodDeep: '#3a2115',
  };

  /** Thread colors as [dark, normal, light]. */
  const DYES = {
    cream: ['#c9ad7f', '#f0dfba', '#fffaea'],
    red: ['#8a1f2e', '#d23c40', '#ff8068'],
    orange: ['#a84d16', '#ee8330', '#ffb668'],
    yellow: ['#a8761c', '#f0bb3e', '#ffe48c'],
    green: ['#3a7434', '#6fbb56', '#b0ea90'],
    cyan: ['#14606a', '#2fa3a6', '#7fdcd2'],
    blue: ['#223f80', '#3f6cc4', '#86aef0'],
    purple: ['#4f2c7c', '#8a55c2', '#c49af0'],
    pink: ['#a34068', '#ea7fa4', '#ffbdd0'],
    black: ['#0d1220', '#252d42', '#48536e'],
  };

  // ----------------------------------------------------------------- random
  function rng(seed) {
    let a = seed >>> 0;
    return function () {
      a = (a + 0x6d2b79f5) >>> 0;
      let t = a;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ---------------------------------------------------------------- canvas
  function canvas(w, h) {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    return c;
  }

  function px(ctx, x, y, color) {
    if (!color) return;
    ctx.fillStyle = color;
    ctx.fillRect(x, y, 1, 1);
  }

  function rect(ctx, x, y, w, h, color) {
    ctx.fillStyle = color;
    ctx.fillRect(x, y, w, h);
  }

  /** Nearest-neighbour upscale of an art canvas into a new canvas. */
  function scaled(src, s) {
    const c = canvas(src.width * s, src.height * s);
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(src, 0, 0, c.width, c.height);
    return c;
  }

  /** Shades a hex colour by factor `f` (below 1 darkens, above 1 lightens). */
  function shade(hex, f) {
    return '#' + [0, 2, 4].map((i) => Math.max(0, Math.min(255,
      Math.round(parseInt(hex.slice(1 + i, 3 + i), 16) * f))).toString(16).padStart(2, '0')).join('');
  }

  // ------------------------------------------------------------- dithering
  const BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
  ];

  /** Picks between two colours using an ordered dither (t in 0..1). */
  function dither(x, y, t, a, b) {
    return (BAYER4[y & 3][x & 3] + 0.5) / 16 < t ? b : a;
  }

  /** Vertical gradient through `stops` (array of colours) with ordered dithering. */
  function vGradient(ctx, x0, y0, w, h, stops) {
    const n = stops.length - 1;
    for (let y = 0; y < h; y++) {
      const f = (y / Math.max(1, h - 1)) * n;
      const i = Math.min(n - 1, Math.floor(f));
      const t = f - i;
      for (let x = 0; x < w; x++) {
        px(ctx, x0 + x, y0 + y, dither(x0 + x, y0 + y, t, stops[i], stops[i + 1]));
      }
    }
  }

  /** Soft circular glow made of dithered rings, drawn only where `mask` allows. */
  function glow(ctx, cx, cy, radius, colors, mask, squash = 1) {
    const n = colors.length;
    for (let y = Math.floor(cy - radius); y <= cy + radius; y++) {
      for (let x = Math.floor(cx - radius); x <= cx + radius; x++) {
        if (mask && !mask(x, y)) continue;
        const d = Math.hypot(x + 0.5 - cx, (y + 0.5 - cy) / squash) / radius;
        if (d >= 1) continue;
        const f = (1 - d) * n; // 0 at the rim, n at the centre
        const i = Math.floor(f);
        const t = f - i;
        if (i === 0) {
          if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < t) px(ctx, x, y, colors[0]);
        } else {
          px(ctx, x, y, dither(x, y, t, colors[i - 1], colors[Math.min(i, n - 1)]));
        }
      }
    }
  }

  // ---------------------------------------------------------------- sprites
  /**
   * A sprite from an ASCII map. `.` and space are transparent; every other
   * character is looked up in `pal`.
   */
  function sprite(rows, pal) {
    const w = rows[0].length;
    rows.forEach((r, i) => {
      if (r.length !== w) throw new Error(`sprite row ${i} is ${r.length} wide, expected ${w}`);
      [...r].forEach((ch) => {
        if (ch !== '.' && ch !== ' ' && !(ch in pal)) throw new Error(`no colour for '${ch}'`);
      });
    });
    const data = rows.map((r) => [...r].map((ch) => (ch === '.' || ch === ' ' ? null : pal[ch])));
    return { w, h: rows.length, data };
  }

  /**
   * A shaded sprite from an inside-test: pixels touching the outside on the top
   * or left get the light shade, on the bottom or right the dark shade, and a
   * one-pixel outline is added around the shape (so the sprite grows by 2).
   */
  function bevel(w, h, inside, col) {
    const ins = (x, y) => x >= 0 && y >= 0 && x < w && y < h && inside(x, y);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = null;
        if (ins(x, y)) {
          if (!ins(x, y - 1) || !ins(x - 1, y)) c = col.light || col.fill;
          else if (!ins(x, y + 1) || !ins(x + 1, y)) c = col.dark || col.fill;
          else c = col.fill;
          if (col.paint) c = col.paint(x, y, c) || c;
        } else if (col.outline && (ins(x - 1, y) || ins(x + 1, y) || ins(x, y - 1) || ins(x, y + 1))) {
          c = col.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Shaded sprite from a mask drawn with `#` (inside) and `.` (outside). */
  function mask(rows, col) {
    const w = rows[0].length;
    return bevel(w, rows.length, (x, y) => rows[y][x] === '#', col);
  }

  function draw(ctx, spr, x, y, opts = {}) {
    for (let j = 0; j < spr.h; j++) {
      for (let i = 0; i < spr.w; i++) {
        const c = spr.data[j][opts.flip ? spr.w - 1 - i : i];
        if (c) px(ctx, x + i, y + j, opts.tint || c);
      }
    }
  }

  /** Stacks sprites into one: each part is [sprite, x, y]; later parts sit on top. */
  function compose(w, h, parts) {
    const data = Array.from({ length: h }, () => Array(w).fill(null));
    parts.forEach(([spr, ox, oy]) => spr.data.forEach((row, j) => row.forEach((c, i) => {
      const X = ox + i, Y = oy + j;
      if (c && X >= 0 && Y >= 0 && X < w && Y < h) data[Y][X] = c;
    })));
    return { w, h, data };
  }

  /** Adds a one-pixel outline around every opaque pixel (the sprite grows by 2). */
  function outline(spr, color = C.ink) {
    const at = (x, y) => (x >= 0 && y >= 0 && x < spr.w && y < spr.h ? spr.data[y][x] : null);
    const data = [];
    for (let y = -1; y <= spr.h; y++) {
      const row = [];
      for (let x = -1; x <= spr.w; x++) {
        const c = at(x, y);
        row.push(c || (at(x - 1, y) || at(x + 1, y) || at(x, y - 1) || at(x, y + 1) ? color : null));
      }
      data.push(row);
    }
    return { w: spr.w + 2, h: spr.h + 2, data };
  }

  /** Draws a sprite onto its own canvas, scaled by `s`. */
  function spriteCanvas(spr, s) {
    const c = canvas(spr.w, spr.h);
    draw(c.getContext('2d'), spr, 0, 0);
    return scaled(c, s);
  }

  /**
   * A sprite from an ASCII map of materials: each character names a material
   * ({ fill, light, dark }). Pixels on the top or left edge of the shape get the
   * light shade, on the bottom or right edge the dark shade, and the shape gets
   * a one-pixel outline (so the sprite grows by 2). `flat` lists characters that
   * keep their fill colour wherever they are (for hand-placed details).
   */
  function shaded(rows, mats, opts = {}) {
    const h = rows.length, w = rows[0].length;
    rows.forEach((r, i) => { if (r.length !== w) throw new Error(`row ${i} is ${r.length} wide, expected ${w}`); });
    const at = (x, y) => (x >= 0 && y >= 0 && x < w && y < h && rows[y][x] !== '.' ? rows[y][x] : null);
    const flat = opts.flat || '';
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        const ch = at(x, y);
        let c = null;
        if (ch) {
          const m = mats[ch];
          if (!m) throw new Error(`no material for '${ch}'`);
          if (flat.includes(ch)) c = m.fill;
          else if (!at(x, y - 1) || !at(x - 1, y)) c = m.light || m.fill;
          else if (!at(x, y + 1) || !at(x + 1, y)) c = m.dark || m.fill;
          else c = m.fill;
        } else if (at(x - 1, y) || at(x + 1, y) || at(x, y - 1) || at(x, y + 1)) {
          c = opts.outline === undefined ? C.ink : opts.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }
  /** Mixes two hex colours: 0 is all `a`, 1 is all `b`. */
  function mix(a, b, t) {
    return '#' + [1, 3, 5].map((i) => Math.round(parseInt(a.slice(i, i + 2), 16) * (1 - t) + parseInt(b.slice(i, i + 2), 16) * t)
      .toString(16).padStart(2, '0')).join('');
  }

  /** Reads back what is drawn: at(x, y) gives the colour there. */
  function reader(ctx, w, h) {
    const d = ctx.getImageData(0, 0, w, h).data;
    return (x, y) => '#' + [0, 1, 2].map((k) => d[(y * w + x) * 4 + k].toString(16).padStart(2, '0')).join('');
  }

  // -------------------------------------------------------- sprite library
  const S = {};

  S.star = () => mask([
    '....#....',
    '....#....',
    '...###...',
    '..#####..',
    '#########',
    '..#####..',
    '...###...',
    '....#....',
    '....#....',
  ], { fill: C.brass, light: C.brassLight, dark: C.brassDark, outline: C.ink });

  S.arrow = () => mask([
    '..#####..',
    '..#####..',
    '..#####..',
    '..#####..',
    '#########',
    '.#######.',
    '..#####..',
    '...###...',
    '....#....',
  ], { fill: C.brass, light: C.brassLight, dark: C.brassDark, outline: C.ink });

  S.tray = () => mask([
    '#.........#',
    '#.........#',
    '###########',
  ], { fill: C.cream, light: C.creamLight, dark: C.creamDark, outline: C.ink });

  S.next = () => mask([
    '....#...',
    '....##..',
    '#######.',
    '########',
    '#######.',
    '....##..',
    '....#...',
  ], { fill: C.cream, light: C.creamLight, dark: C.creamDark, outline: C.ink });

  S.question = () => mask([
    '.#####.',
    '###.###',
    '##...##',
    '....###',
    '...###.',
    '..###..',
    '..##...',
    '.......',
    '..##...',
    '..##...',
  ], { fill: C.cream, light: C.creamLight, dark: C.creamDark, outline: C.ink });

  S.gear = (d = 13, turned = 0) => {
    const c = d / 2;
    const inside = (x, y) => {
      const dx = x + 0.5 - c, dy = y + 0.5 - c;
      const r = Math.hypot(dx, dy);
      const a = Math.atan2(dy, dx) + Math.PI / 8 - turned;
      const tooth = ((a / (Math.PI / 4)) % 1 + 1) % 1 < 0.5;
      if (r < d * 0.16) return false;
      return r <= d * 0.36 || (r <= d * 0.5 && tooth);
    };
    return bevel(d, d, inside, { fill: C.brass, light: C.brassLight, dark: C.brassDark, outline: C.ink });
  };

  S.puzzle = () => mask([
    '....####........',
    '...######.......',
    '...######.......',
    '....####........',
    '############....',
    '############....',
    '############....',
    '############.##.',
    '..##############',
    '..##############',
    '..##############',
    '..##############',
    '############.##.',
    '############....',
    '############....',
    '############....',
  ], { fill: C.green, light: C.greenLight, dark: C.greenDark, outline: C.ink });

  S.bubble = (typed = 3) => {
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      const inRect = (X >= 1 && X <= 14 && Y >= 0 && Y <= 9) && !(
        (X < 2 && Y < 1) || (X > 13 && Y < 1) || (X < 2 && Y > 8) || (X > 13 && Y > 8));
      const tail = Y > 9 && Y <= 12 && X >= 3 && X <= 3 + (12 - Y) * 1.4 + 0.5;
      return inRect || tail;
    };
    const dots = [[4, 4], [5, 4], [4, 5], [5, 5], [7, 4], [8, 4], [7, 5], [8, 5], [10, 4], [11, 4], [10, 5], [11, 5]].slice(0, typed * 4);
    return bevel(15, 12, inside, {
      fill: C.cream, light: C.creamLight, dark: C.creamDark, outline: C.ink,
      paint: (x, y) => (dots.some(([a, b]) => a === x && b === y) ? C.w3 : null),
    });
  };

  S.hammer = () => {
    const head = mask([
      '.##########.',
      '############',
      '############',
      '.##########.',
    ], { fill: C.a3, light: '#a1958a', dark: C.a1, outline: C.ink });
    const handle = mask(['##', '##', '##', '##', '##', '##', '##', '##'],
      { fill: C.wood, light: C.woodLight, dark: C.woodDark, outline: C.ink });
    return compose(head.w, head.h + handle.h - 1, [[handle, 5, head.h - 1], [head, 0, 0]]);
  };

  S.craftingTable = () => sprite([
    'oooooooooooooooo',
    'oTtTtTtTTtTtTtTo',
    'otDtttDttttDtttO',
    'oTDDDDDDDDDDDDTo',
    'otttDtttDtttDtto',
    'oDDDDDDDDDDDDDDo',
    'oWwwwwwwWwwwwwwo',
    'oWwsswwwWwwhhwwo',
    'oWwsSswwWwwhHwwo',
    'oWwwsSswWwwlhwwo',
    'oWwwwsSwWwwlwwwo',
    'oWwwwwswWwwlwwwo',
    'oWwwwwwwWwwlwwwo',
    'oWwwwwwwWwwwwwwo',
    'oWWWWWWWWWWWWWWo',
    'oooooooooooooooo',
  ], {
    o: C.ink, O: C.ink, T: '#d8a86a', t: '#c08550', D: C.woodDark,
    W: C.woodDark, w: C.wood, s: C.a3, S: '#b8aea2', h: C.a2, H: C.a3, l: C.woodLight,
  });
  /** A shield with a tick: versions that are looked after. */
  S.shield = () => mask([
    '.#########.',
    '###########',
    '#######..##',
    '##..##..###',
    '###....####',
    '####..#####',
    '###########',
    '.#########.',
    '..#######..',
    '...#####...',
    '....###....',
    '.....#.....',
  ], { fill: C.brass, light: C.brassLight, dark: C.brassDark, outline: C.ink });

  // ---------------------------------------------------------------- weaving
  /** Turns a picture into rows of true and false. `#` is a hole in the card. */
  const pattern = (rows) => rows.map((r) => [...r].map((ch) => ch === '#'));

  const P = {
    heart: pattern([
      '................',
      '..###......###..',
      '.#####....#####.',
      '.######..######.',
      '.##############.',
      '.##############.',
      '.##############.',
      '..############..',
      '...##########...',
      '....########....',
      '.....######.....',
      '......####......',
      '.......##.......',
      '................',
      '................',
      '................',
    ]),
    creeper: pattern([
      '................',
      '................',
      '..####....####..',
      '..####....####..',
      '..####....####..',
      '..####....####..',
      '......####......',
      '......####......',
      '....########....',
      '....########....',
      '....########....',
      '....########....',
      '....##....##....',
      '....##....##....',
      '................',
      '................',
    ]),
    star: pattern([
      '.......##.......',
      '......####......',
      '#.....####.....#',
      '##...######...##',
      '###..######..###',
      '.##############.',
      '..############..',
      '...##########...',
      '...##########...',
      '..############..',
      '.##############.',
      '###..######..###',
      '##...######...##',
      '#.....####.....#',
      '......####......',
      '.......##.......',
    ]),
    /** 14 rows high, and it repeats every 28 columns. For the section headers. */
    band: pattern([
      '############################',
      '............................',
      '#......##......##......##...',
      '##....####....####....####..',
      '.##..##..##..##..##..##..##.',
      '..####....####....####....##',
      '...##..##..##..##..##..##..#',
      '...##..##..##..##..##..##..#',
      '..####....####....####....##',
      '.##..##..##..##..##..##..##.',
      '##....####....####....####..',
      '#......##......##......##...',
      '............................',
      '############################',
    ]),
  };

  /**
   * Woven cloth, `s` pixels per stitch. `isWarp(col, row)` tells which thread is on top;
   * `warp(col)` and `weft(row)` name its color from DYES.
   */
  function cloth(ctx, x0, y0, cols, rows, s, isWarp, warp, weft, mask_) {
    for (let r = 0; r < rows; r++) for (let q = 0; q < cols; q++) {
      const up = isWarp(q, r), [dark, normal, light] = DYES[up ? warp(q) : weft(r)];
      for (let j = 0; j < s; j++) for (let i = 0; i < s; i++) {
        const x = x0 + q * s + i, y = y0 + r * s + j;
        if (mask_ && !mask_(x, y)) continue;
        // Warp threads stand up, so their shadow is on the right. The weft lies flat, with its shadow below.
        let c = normal;
        if (s === 1) c = (q + r) % 2 ? normal : mix(normal, up ? light : dark, 0.35);
        else if (up) c = i === s - 1 ? mix(normal, dark, 0.55) : i === 0 && (r + j) % 2 === 0 ? mix(normal, light, 0.6) : normal;
        else c = j === s - 1 ? mix(normal, dark, 0.5) : j === 0 && (q + i) % 2 === 0 ? mix(normal, light, 0.6) : normal;
        px(ctx, x, y, c);
      }
    }
  }

  /** A picture in which every hole is one stitch larger. */
  const grown = (picture) => picture.map((row, r) => row.map((_, q) => [[0, 0], [1, 0], [-1, 0], [0, 1], [0, -1]].some(([i, j]) => picture[r + j] && picture[r + j][q + i])));

  /** Whether thread on a spool shows its other side now. */
  const winding = () => Math.floor(loop(4) * 2);

  /** The same, but hanging from a wooden rod, with a border and tassels. */
  function tapestry(ctx, x0, y0, picture, s, warp, weft) {
    const w = 16 * s, h = 16 * s;
    rect(ctx, x0 - 1, y0 - 1, w + 2, h + 2, C.ink);
    cloth(ctx, x0, y0, 16, 16, s, (q, r) => picture[r][q], () => warp, () => weft);
    // The rod.
    rect(ctx, x0 - 4, y0 - 4, w + 8, 4, C.ink);
    rect(ctx, x0 - 3, y0 - 3, w + 6, 1, C.woodPale);
    rect(ctx, x0 - 3, y0 - 2, w + 6, 1, C.wood);
    [x0 - 4, x0 + w + 2].forEach((x) => { rect(ctx, x, y0 - 5, 2, 6, C.ink); px(ctx, x, y0 - 3, C.brassLight); px(ctx, x + 1, y0 - 3, C.brass); px(ctx, x, y0 - 2, C.brass); px(ctx, x + 1, y0 - 2, C.brassDark); });
    // Tassels.
    for (let x = x0; x < x0 + w; x += 3) { const [dark, normal] = DYES[warp]; px(ctx, x, y0 + h, normal); px(ctx, x, y0 + h + 1, normal); px(ctx, x, y0 + h + 2, dark); }
  }

  /** One punch card, `cols` holes wide. `holes(col)` tells where they are. */
  function card(ctx, x0, y0, cols, s, high, holes, lit = false) {
    const w = cols * s + 4;
    rect(ctx, x0, y0, w, high, lit ? C.cream : C.creamDim);
    rect(ctx, x0, y0, w, 1, lit ? C.creamLight : C.cream);
    rect(ctx, x0, y0 + high - 1, w, 1, C.creamDark);
    for (let q = 0; q < cols; q++) if (holes(q)) rect(ctx, x0 + 2 + q * s, y0 + Math.floor((high - 1) / 2), Math.max(1, s - 1), Math.max(1, high - 3), C.woodDeep);
  }

  /** A spool of thread standing on its foot, 10 by 12 pixels. `turned` (0 or 1) makes it look like it winds. */
  S.spool = (dye = 'red', turned = 0) => {
    const [dark, normal, light] = DYES[dye];
    return shaded([
      'wwwwwwwwww',
      'wwwwwwwwww',
      ...Array.from({ length: 6 }, (_, k) => ((k + turned) % 2 ? '.dnllnnnd.' : '.dnlnnndd.')),
      'wwwwwwwwww',
      'wwwwwwwwww',
    ], { w: { fill: C.wood, light: C.woodPale, dark: C.woodDark }, d: { fill: dark }, n: { fill: normal }, l: { fill: light } }, { flat: 'dnl' });
  };

  /** A smaller one for on a shelf, 8 by 9 pixels. */
  S.smallSpool = (dye = 'red') => {
    const [dark, normal, light] = DYES[dye];
    return shaded(['wwwwww', '.nlnd.', '.nlnd.', '.nlnd.', '.nlnd.', 'wwwwww'],
      { w: { fill: C.woodLight, light: C.woodPale, dark: C.woodDark }, d: { fill: dark }, n: { fill: normal }, l: { fill: light } }, { flat: 'dnl' });
  };

  /** The shuttle: a wooden boat with thread in it. */
  S.shuttle = (dye = 'red') => {
    const [dark, normal, light] = DYES[dye];
    return shaded([
      '...wwwwwwwww...',
      '.wwwlnlnlnwwww.',
      'wwwwndndndwwwww',
      '..wwwwwwwwwww..',
    ], { w: { fill: C.woodLight, light: C.woodPale, dark: C.woodDark }, d: { fill: dark }, n: { fill: normal }, l: { fill: light } }, { flat: 'dnl' });
  };

  /** A little chain of punch cards, moved up by `up` rows of pixels. After 12 it looks the same again. */
  S.cards = (up = 0) => {
    const holes = ['.#.##..#.', '#..#.##..', '.##..#.#.'];
    const rows = [];
    holes.forEach((h, k) => { rows.push('ccccccccccc', 'c' + [...h].map((ch) => (ch === '#' ? 'h' : 'c')).join('') + 'c', 'ddddddddddd'); rows.push('..t.....t..'); });
    return shaded(rows.map((_, j) => rows[(j + up) % 12]).slice(0, 11), { c: { fill: C.cream }, h: { fill: C.woodDeep }, d: { fill: C.creamDark }, t: { fill: C.r2 } }, { flat: 'chdt' });
  };

  /** A piece of cloth with a heart on it, one pixel per stitch. */
  S.cloth = (picture = P.heart, warp = 'red', weft = 'cream') => outline({
    w: 14, h: 14, data: picture.slice(0, 14).map((r, j) => r.slice(1, 15).map((up, i) => { const d = DYES[up ? warp : weft]; return (i + j) % 2 ? d[1] : mix(d[1], up ? d[2] : d[0], 0.35); })),
  });

  // Things in the recipes, 10 or so pixels across.
  const INGOT = ['...TTTTTTT', '..LLLLLLLR', '.LLLLLLLRR', 'FFFFFFFRRR', 'FFFFFFFRR.', 'DDDDDDDR..'];
  const ingot = (top, light, fill, base, side) => shaded(INGOT, { T: { fill: top }, L: { fill: light }, F: { fill }, D: { fill: base }, R: { fill: side } }, { flat: 'TLFDR' });
  S.andesiteAlloy = () => ingot('#d5d8d2', C.a5, '#9a9f9a', C.a3, C.a2);

  S.shaft = () => shaded([
    '.......##.',
    '......####',
    '.....####.',
    '....####..',
    '...####...',
    '..####....',
    '.####.....',
    '####......',
    '.##.......',
  ], { '#': { fill: C.a4, light: C.a5, dark: C.a2 } });

  S.andesiteCasing = () => bevel(10, 10, () => true, {
    fill: C.wood, light: C.a5, dark: C.a2, outline: C.ink,
    paint: (x, y, c) => (x < 1 || y < 1 || x > 8 || y > 8 ? c : x === 1 || y === 1 || x === 8 || y === 8 ? C.a3 : x === y || x === 9 - y ? C.woodDark : y % 3 === 0 ? C.woodDark : C.wood),
  });

  S.brassSheet = () => shaded([
    '...#######',
    '..########',
    '..#######.',
    '.########.',
    '.#######..',
    '########..',
    '#######...',
  ], { '#': { fill: C.brass, light: C.brassLight, dark: C.brassDark } });

  S.electronTube = () => shaded([
    '...gg...',
    '..gggg..',
    '..gLgg..',
    '..grrg..',
    '..grrg..',
    '..gggg..',
    '.bbbbbb.',
    '.bbbbbb.',
    '..b..b..',
  ], { g: { fill: C.r3, light: C.r4, dark: C.r2 }, L: { fill: C.white }, r: { fill: C.r4 }, b: { fill: C.brass, light: C.brassLight, dark: C.brassDark } }, { flat: 'Lr' });

  S.dye = (dye = 'red') => {
    const [dark, normal, light] = DYES[dye];
    return shaded([
      '....##....',
      '..#####...',
      '.#######..',
      '.########.',
      '##########',
      '.########.',
    ], { '#': { fill: normal, light, dark } });
  };

  S.string = () => shaded([
    '.......##.',
    '..##..#..#',
    '.#..##...#',
    '.#....#.#.',
    '..#..#.#..',
    '.##.#...#.',
    '#..#.#..#.',
    '#....#.#..',
    '.####.....',
  ], { '#': { fill: C.creamLight, light: C.white, dark: C.creamDim } });

  S.paper = () => bevel(8, 10, () => true, {
    fill: C.creamLight, light: C.white, dark: C.creamDim, outline: C.ink,
    paint: (x, y, c) => (y % 3 === 2 && x > 1 && x < 6 ? C.creamDim : c),
  });

  S.wool = (dye = 'red') => {
    const [dark, normal, light] = DYES[dye];
    return bevel(10, 10, () => true, { fill: normal, light, dark, outline: C.ink, paint: (x, y, c) => (x < 1 || y < 1 || x > 8 || y > 8 ? c : (x * 3 + y * 5) % 7 === 0 ? mix(normal, dark, 0.5) : (x * 2 + y * 3) % 7 === 0 ? mix(normal, light, 0.5) : c) });
  };

  S.stick = () => shaded(['........##', '.......###', '......###.', '.....###..', '....###...', '...###....', '..###.....', '.###......', '###.......', '##........'],
    { '#': { fill: C.wood, light: C.woodLight, dark: C.woodDark } });

  /** The loom that comes with the game. */
  S.vanillaLoom = () => bevel(10, 10, () => true, {
    fill: C.woodLight, light: C.woodPale, dark: C.woodDark, outline: C.ink,
    paint: (x, y, c) => (y < 3 ? c : x < 2 || x > 7 ? (x === 0 ? c : C.wood) : y === 3 ? C.woodDark : y > 7 ? C.wood : (x + y) % 2 ? C.creamLight : C.creamDim),
  });

  S.cogwheel = () => {
    const spr = canvas(12, 12), ctx = spr.getContext('2d');
    cog(ctx, 6, 6, 5.9, 8, 0.2, { fill: C.wood, light: C.woodLight, dark: C.a4 });
    const at = ctx.getImageData(0, 0, 12, 12).data, data = [];
    for (let y = 0; y < 12; y++) data.push(Array.from({ length: 12 }, (_, x) => { const i = (y * 12 + x) * 4; return at[i + 3] ? '#' + [0, 1, 2].map((k) => at[i + k].toString(16).padStart(2, '0')).join('') : null; }));
    return { w: 12, h: 12, data };
  };

  /** A cogwheel seen face on, drawn straight onto the canvas so it can turn. */
  function cog(ctx, cx, cy, r, teeth, angle, col, mask_) {
    for (let y = Math.floor(cy - r - 2); y <= cy + r + 2; y++) for (let x = Math.floor(cx - r - 2); x <= cx + r + 2; x++) {
      if (mask_ && !mask_(x, y)) continue;
      const dx = x + 0.5 - cx, dy = y + 0.5 - cy, d = Math.hypot(dx, dy);
      const a = Math.atan2(dy, dx) - angle;
      const tooth = ((a / (2 * Math.PI / teeth)) % 1 + 1) % 1 < 0.52;
      const spoke = [0, Math.PI / 2].some((o) => Math.abs(Math.sin(a - o)) * d < 1.6);
      let c = null;
      const ring = Math.min(3.5, r * 0.35);
      if (d <= r - 2.5 && d > r - 2.5 - ring) c = d > r - 3.6 ? col.light : col.fill;
      else if (d > r - 2.5 && d <= r && tooth) c = col.light;
      else if (d <= r - 2.5 - ring && (spoke || d < Math.min(3.4, r * 0.3))) c = col.fill;
      if (d < 1.4) c = col.dark;
      if (c) px(ctx, x, y, c);
    }
  }

  /**
   * The Power Loom with a Jacquard Head on top, 50 by 52 pixels. Every `frame` is one row of cloth. The shuttle is on
   * the other side each time, the cards move up by one and so does the cloth, so 16 frames make a loop.
   */
  function loom(ctx, x0, y0, opts = {}) {
    const { frame = 0, picture = P.heart, warp = 'red', weft = 'cream', head = true } = opts;
    const row = (k) => picture[(((15 - k) % 16) + 16) % 16]; // the bottom of the picture is woven first
    const mid = x0 + 25, left = mid - 16; // 16 threads, 2 pixels apart
    const box = (x, y, w, h, fill, light, dark) => {
      rect(ctx, x - 1, y - 1, w + 2, h + 2, C.ink);
      rect(ctx, x, y, w, h, fill); rect(ctx, x, y, w, 1, light); rect(ctx, x, y, 1, h, light);
      rect(ctx, x, y + h - 1, w, 1, dark); rect(ctx, x + w - 1, y, 1, h, dark);
    };
    const grain = (x, y, w, h) => { for (let j = y + 2; j < y + h - 1; j++) for (let i = x + 1; i < x + w - 1; i++) if ((i * 7 + Math.floor(j / 5) * 3) % 5 === 0) px(ctx, i, j, C.woodDark); };

    if (head) {
      // The frame around the cards.
      box(x0 + 3, y0, 4, 25, C.wood, C.woodLight, C.woodDark); grain(x0 + 3, y0, 4, 25);
      box(x0 + 43, y0, 4, 25, C.wood, C.woodLight, C.woodDark); grain(x0 + 43, y0, 4, 25);
      rect(ctx, x0 + 7, y0, 36, 24, C.w0);
      // The cards: the one at the bottom is being read.
      for (let k = -1; k < 5; k++) {
        const y = y0 + 18 - k * 5, r = row(frame + k);
        if (y < y0 + 2) continue;
        [left + 3, left + 27].forEach((x) => px(ctx, x, y + 4, C.r2));
        if (k >= 0) card(ctx, left - 2, y, 16, 2, 4, (q) => r[q], k === 0);
      }
      box(x0, y0 - 1, 50, 3, C.brass, C.brassLight, C.brassDark);
      box(x0, y0 + 23, 50, 3, C.a3, C.a5, C.a1);
    }

    // The space where the threads are.
    const top = y0 + 27, fell = y0 + 36;
    rect(ctx, x0 + 2, top, 46, 24, C.w0);
    const now = row(frame), [wd, wn, wl] = DYES[warp];
    for (let q = 0; q < 16; q++) {
      const x = left + q * 2, up = head ? now[q] : true;
      // Lifted threads are lighter. The others are behind the shuttle.
      for (let y = top; y < fell; y++) px(ctx, x, y, up ? (y < top + 3 ? wl : wn) : mix(wd, C.w0, 0.35));
      if (up) px(ctx, x, top, C.a5);
    }
    // The shuttle on its way through.
    const spr = S.shuttle(weft), over = frame % 2 ? mid + 7 : mid - 7 - spr.w;
    const [fd, fn] = DYES[weft];
    for (let x = Math.min(over + 8, mid); x < Math.max(over + 8, mid); x++) px(ctx, x, top + 5, fn);
    draw(ctx, spr, over, top + 1);
    for (let q = 0; q < 16; q++) if (head ? now[q] : true) for (let y = top; y < fell; y += 1) if (y < top + 2 || y > top + 6) px(ctx, left + q * 2, y, wn);

    // The cloth comes towards you, over the beam and down. The newest row is at the top.
    rect(ctx, left - 1, fell - 1, 34, 1, C.ink);
    cloth(ctx, left, fell, 16, 6, 2, (q, r) => (head ? row(frame - 1 - r)[q] : true), () => warp, () => weft);
    rect(ctx, left, fell + 12, 32, 1, mix(wd, C.w0, 0.4));

    // The frame of the loom, with its casing at the bottom.
    box(x0 + 1, y0 + 27, 6, 22, C.wood, C.woodLight, C.woodDark); grain(x0 + 1, y0 + 27, 6, 22);
    box(x0 + 43, y0 + 27, 6, 22, C.wood, C.woodLight, C.woodDark); grain(x0 + 43, y0 + 27, 6, 22);
    box(x0 + 7, y0 + 49, 36, 1, C.a3, C.a4, C.a2);
    box(x0, y0 + 48, 50, 4, C.a3, C.a5, C.a1);
    for (let x = x0 + 2; x < x0 + 48; x += 5) px(ctx, x, y0 + 50, C.a2);
  }

  /** A shelf with spools of thread. */
  function shelf(ctx, x0, y0, dyes) {
    const w = dyes.length * 9 + 3;
    dyes.forEach((d, k) => { if (d) draw(ctx, S.smallSpool(d), x0 + 2 + k * 9, y0 - 8); });
    rect(ctx, x0 - 1, y0 - 1, w + 2, 4, C.ink);
    rect(ctx, x0, y0, w, 1, C.woodLight); rect(ctx, x0, y0 + 1, w, 1, C.woodDark);
    [x0 + 3, x0 + w - 5].forEach((x) => { rect(ctx, x - 1, y0 + 3, 4, 3, C.ink); rect(ctx, x, y0 + 2, 2, 3, C.a3); });
  }

  /** Floorboards from `y0` down. */
  function floor(ctx, w, y0, h, inner, near = () => true) {
    for (let x = 1; x < w - 1; x++) for (let y = y0; y < h; y++) {
      if (!inner(x, y)) continue;
      let col = y === y0 ? C.woodLight : (y - y0) % 3 === 0 ? C.woodDeep : (x * 3 + (Math.floor((y - y0) / 3) % 2) * 40) % 87 < 3 ? C.woodDeep : C.woodDark;
      if (!near(x, y) && col !== C.woodDeep) col = y === y0 ? C.woodDark : '#472a1b';
      px(ctx, x, y, col);
    }
  }

  /** Threads from one place to another, hanging down a little. `pulled` is how many pixels they have moved along. */
  function threads(ctx, x0, y0, x1, y1, dyes, sag, mask_, pulled = 0) {
    dyes.forEach((d, k) => {
      for (let x = x0; x <= x1; x++) {
        const t = (x - x0) / (x1 - x0), y = Math.round(y0 + (y1 - y0) * t + Math.sin(t * Math.PI) * sag + k * 2);
        if (!mask_ || mask_(x, y)) px(ctx, x, y, DYES[d][((x + pulled) >> 1) % 4 === 0 ? 0 : 1]);
      }
    });
  }

  /** Rounded-rectangle frame: clears the corners and draws a 1px outline. */
  function frame(ctx, w, h, r, outlineColor, inner) {
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r : x + 0.5;
      const cy = y < r ? r : y >= h - r ? h - r : y + 0.5;
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r;
    };
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (!inside(x, y)) ctx.clearRect(x, y, 1, 1);
        else if (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) px(ctx, x, y, outlineColor);
        else if (inner && (!inside(x, y - 2) || !inside(x - 2, y) || !inside(x + 2, y))) px(ctx, x, y, inner);
      }
    }
    return inside;
  }

  /** The icon moves in icon.gif: this many frames, then it starts over. The first frame is icon.png. */
  const ICON_FRAMES = 24;

  /** The 32×32 mod icon: a woven heart that is still on the loom, with the shuttle in front of it. */
  function icon(f = 0) {
    // The threads run down from the beam, eight pixels per loop.
    const wound = Math.floor(f / 3);
    const thread = (y) => ((y - wound + 8) % 4 < 2 ? C.r2 : C.r3);
    const W = 32, H = 32;
    const sub = canvas(W, H);
    const c = sub.getContext('2d', { willReadFrequently: true });
    rect(c, 0, 0, W, H, C.w1);
    const inside = frame(c, W, H, 3, C.ink, null);
    const inner = (x, y) => inside(x, y) && x > 0 && y > 0 && x < W - 1 && y < H - 1;
    glow(c, 16, 15, 23, [C.w2, C.w3, C.w4, C.w5], inner);

    // The threads that still have to be woven, from the beam down to the cloth.
    rect(c, 6, 8, 20, 17, C.ink);
    for (let x = 7; x < 25; x += 2) for (let y = 8; y < 12; y++) { px(c, x, y, thread(y)); px(c, x + 1, y, C.w1); }

    // The cloth: 18 by 13 stitches of cream, and a red heart.
    const HEART = ['..................', '...####....####...', '..######..######..', '..##############..', '..##############..', '..##############..', '...############...', '....##########....', '.....########.....', '......######......', '.......####.......', '........##........', '..................'];
    // Two beats per loop, on which the heart grows by a stitch.
    const beat = (f > 3 && f < 7) || (f > 8 && f < 12), heart = beat ? grown(pattern(HEART)) : pattern(HEART);
    cloth(c, 7, 12, 18, 13, 1, (q, r) => heart[r][q], () => 'red', () => 'cream');
    // Light on the heart.
    [[10, 14], [11, 14], [10, 15]].forEach(([x, y]) => px(c, x, y, C.r4));
    rect(c, 7, 11, 18, 1, C.creamDark);
    // The fringe.
    rect(c, 6, 25, 20, 3, C.ink);
    for (let x = 7; x < 25; x++) if (x % 3 !== 0) { px(c, x, 25, C.creamDim); px(c, x, 26, C.creamDark); }

    // The beam.
    rect(c, 3, 3, 26, 6, C.ink);
    rect(c, 4, 4, 24, 4, C.wood); rect(c, 4, 4, 24, 1, C.woodPale); rect(c, 4, 7, 24, 1, C.woodDark);
    [4, 26].forEach((x) => { rect(c, x, 4, 2, 4, C.brass); px(c, x, 4, C.brassPale); px(c, x + 1, 4, C.brassLight); rect(c, x, 7, 2, 1, C.brassDark); });
    for (let x = 7; x < 25; x += 2) for (let y = 5; y < 7; y++) px(c, x, y, thread(y + 3));

    // The shuttle, flying to the left and back.
    draw(c, S.shuttle('red'), 13 - Math.round(5.5 * (1 - Math.cos(2 * Math.PI * f / ICON_FRAMES))), 23);

    // Bevelled edge: lit along the top and left, in shadow along the bottom and right.
    frame(c, W, H, 3, C.ink, null);
    for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
      if (!inner(x, y)) continue;
      const tl = !inner(x - 1, y) || !inner(x, y - 1), br = !inner(x + 1, y) || !inner(x, y + 1);
      if (tl && !br) px(c, x, y, C.w7);
      else if (br && !tl) px(c, x, y, C.w2);
    }
    return sub;
  }

  // --------------------------------------------------------------- movement
  /** Where the loop is: frame `at` of `frames`. `show` sets it and everything that moves reads it. A PNG is frame 0. */
  const clock = { at: 0, frames: 24 };

  /** How far (0..1) something is on its way that starts over `times` times per loop. It is `phase` on the first frame. */
  function loop(times = 1, phase = 0) {
    return ((clock.at * times / clock.frames + phase) % 1 + 1) % 1;
  }

  /** A sine wave from -1 to 1 with `times` periods per loop. It is 0 on the first frame. */
  function sway(times = 1) {
    return Math.sin(2 * Math.PI * loop(times));
  }

  /** A shine that sweeps over a sprite once per loop, from the top left. */
  function glint(spr, t = loop(), keep = C.ink) {
    const at = Math.round(t * 2.2 * (spr.w + spr.h)) - 3;
    return { w: spr.w, h: spr.h, data: spr.data.map((row, y) => row.map((c, x) => (
      c && c !== keep && at > 0 && x + y >= at && x + y < at + 3 ? mix(c, '#ffffff', x + y === at + 1 ? 0.6 : 0.3) : c))) };
  }

  /** 1 while it is the turn of ingredient `i` to hop, and 0 otherwise. They go one after another. */
  function hop(i) {
    const turn = clock.at - 3 - i * 4;
    return turn >= 0 && turn < 3 ? 1 : 0;
  }

  /** Paints the art `scale` times as big into the page, and lets the renderer ask for every other frame of the loop. */
  function show(w, h, scale, paint, frames = 24, into = document.getElementById('art')) {
    const big = canvas(w * scale, h * scale), out = big.getContext('2d');
    out.imageSmoothingEnabled = false;
    into.prepend(big);
    global.FRAMES = frames;
    global.renderFrame = (at) => {
      clock.at = at;
      clock.frames = frames;
      const art = canvas(w, h);
      paint(art.getContext('2d', { willReadFrequently: true }));
      out.clearRect(0, 0, big.width, big.height);
      out.drawImage(art, 0, 0, big.width, big.height);
    };
    global.renderFrame(0);
    ready();
  }

  /** Marks the page as finished once fonts are loaded (the renderer waits on this). */
  function ready() {
    document.fonts.ready.then(() => requestAnimationFrame(() => { document.body.dataset.ready = '1'; }));
  }

  function param(name, fallback) {
    const v = new URLSearchParams(location.search).get(name);
    return v === null ? fallback : v;
  }
  global.PX = {
    C, DYES, P, S, rng, canvas, px, rect, scaled, shade, mix, reader, dither, vGradient, glow, sprite, bevel, mask, draw,
    compose, outline, shaded, spriteCanvas, cloth, grown, winding, tapestry, card, cog, loom, shelf, floor, threads, frame, icon, clock, loop, sway, glint, hop, show, ready, param,
  };
})(window);
