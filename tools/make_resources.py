#!/usr/bin/env python3
"""Writes the models, textures, recipes and other data files for every version of Minecraft.

Recipes, loot tables and tags have a slightly different format in each version, so don't edit them by hand: change this
file and run it again. Needs Python 3 and Pillow. The texts in "lang" and the mod's icon are normal files.
"""
import gzip
import json
import random
import struct
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ID = "warpweft"
COLORS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
          "blue", "brown", "green", "red", "black"]
# The same as in ThreadColors.java
RGB = [0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52, 0x9D9D97, 0x169C9C, 0x8932B8,
       0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21]

ALL = ROOT / "shared/all/resources"
CREATE = ROOT / "shared/create/resources"
CREATE_FLY = ROOT / "shared/create-fly/resources"
ASSETS = f"assets/{ID}"


def write(folder, path, content):
    file = folder / path
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(content, indent=2) + "\n")


# ---------------------------------------------------------------------------------------------------------------- Models
# The front of all machines is the south side (+Z).

def box(start, end, texture, sides="north south east west up down", against=""):
    """A part of a model. The sides in "against" touch the next block, so they are hidden if it is a full one."""
    faces = {}
    for side in sides.split():
        faces[side] = {"texture": "#" + texture}
        if side in against.split():
            faces[side]["cullface"] = side
    return {"from": start, "to": end, "faces": faces}


LOOM_TEXTURES = {
    "casing": "create:block/andesite_casing",
    "wood": "minecraft:block/stripped_spruce_log",
    "planks": "minecraft:block/spruce_planks",
    "particle": "create:block/andesite_casing",
}
LOOM = [
    box([0, 0, 1], [16, 2, 15], "casing", against="down"),
    # Posts in the corners
    *[box([x, 2, z], [x + 2, 13, z + 3], "wood") for x in (0, 14) for z in (1, 12)],
    # Rails, and what holds the shaft
    *[box([x, 2, 4], [x + 2, 4, 12], "planks") for x in (0, 14)],
    *[box([x, 5, 5], [x + 1.5, 11, 11], "casing") for x in (0.5, 14)],
    *[box([x, 4, 7], [x + 1, 5, 9], "wood") for x in (0.75, 14.25)],
    # Where the shuttle lands
    *[box([x, 11, 7.5], [x + 2.2, 11.5, 12], "planks") for x in (0, 13.8)],
    # The beam that the cloth goes over, and the one for the warp
    box([2, 10, 13], [14, 12, 15], "wood"),
    box([2, 10, 2], [14, 11.2, 3.2], "wood"),
    # The frame that carries the Jacquard Head
    *[box([x, 11.5, 5.5], [x + 1.5, 14, 7.5], "wood") for x in (0, 14.5)],
    box([0, 14, 5], [16, 16, 9], "casing", against="up"),
]
# The placed block draws its warp and cloth in the right colors, but the item only has a model.
LOOM_ITEM = LOOM + [
    box([2, 9.2, 1.2], [14, 12, 4], "warp"),
    box([2, 11.9, 4], [14, 12, 13], "warp"),
    box([2, 4, 15], [14, 12.2, 15.2], "cloth"),
    box([2, 12, 11.5], [14, 12.2, 15.2], "cloth"),
]

HEAD_TEXTURES = {
    "casing": "create:block/brass_casing",
    "brass": "create:block/brass_block",
    "wood": "minecraft:block/stripped_spruce_log",
    "planks": "minecraft:block/spruce_planks",
    "particle": "create:block/brass_casing",
}
HEAD = [
    *[box([x, 0, 4], [x + 2, 12, 9], "wood", against="down") for x in (0, 14)],
    box([0, 12, 3], [16, 16, 10], "casing", against="up"),
    # The frame around the hooks
    box([2, 0, 4], [14, 1, 5.5], "planks", against="down"),
    box([2, 0, 8.5], [14, 1, 9], "planks", against="down"),
    # What holds the loop of cards, at the top and the bottom
    *[box([x, 11.5, 10], [x + 1.3, 13.5, 14.2], "brass") for x in (0.2, 14.5)],
    *[box([x, 1.5, 9], [x + 0.8, 2.5, 13.4], "brass") for x in (0.6, 14.6)],
    box([1.4, 2.1, 12.6], [14.6, 2.9, 13.4], "brass"),
]
HEAD_ITEM = HEAD + [
    box([1.5, 11.2, 11.7], [14.5, 13.8, 14.3], "wood"),
    box([2, 0.6, 14.8], [14, 14.4, 15], "card"),
]

READER_TEXTURES = {
    "casing": "create:block/andesite_casing",
    "box": "create:block/brass_casing",
    "brass": "create:block/brass_block",
    "wood": "minecraft:block/stripped_spruce_log",
    "planks": "minecraft:block/spruce_planks",
    "particle": "create:block/brass_casing",
}
READER = [
    box([0, 0, 1], [16, 2, 10], "casing", against="down"),
    # Posts, and what holds the shaft
    *[box([x, 2, 2], [x + 2, 14, 4.5], "wood") for x in (0, 14)],
    *[box([x, 2, 4.5], [x + 2, 4, 10], "planks") for x in (0, 14)],
    *[box([x, 5, 5], [x + 1.5, 11, 11], "casing") for x in (0.5, 14)],
    *[box([x, 4, 7], [x + 1, 5, 9], "wood") for x in (0.75, 14.25)],
    *[box([x, 11, 4.5], [x + 2, 14, 10], "planks") for x in (0, 14)],
    # The box that the needles go through, and what the bar for the signal lies on
    box([2, 11.2, 4.5], [14, 13.8, 9], "box"),
    box([1.2, 13.8, 5.2], [14.8, 14.4, 7.8], "wood"),
    *[box([x, 14, 5], [x + 1.2, 16, 8], "brass") for x in (0.8, 14)],
    # What holds the loop of cards, at the top and the bottom. The same as on the head.
    *[box([x, 11.5, 10], [x + 1.3, 13.5, 14.2], "brass") for x in (0.2, 14.5)],
    *[box([x, 1.5, 9], [x + 0.8, 2.5, 13.4], "brass") for x in (0.6, 14.6)],
    box([1.4, 2.1, 12.6], [14.6, 2.9, 13.4], "brass"),
]
READER_ITEM = READER + [
    box([0, 6, 6], [16, 10, 10], "shaft"),
    box([1.5, 11.2, 11.7], [14.5, 13.8, 14.3], "wood"),
    box([2, 0.6, 14.8], [14, 14.4, 15], "card"),
    box([2, 14.4, 5.8], [14, 15.6, 7.2], "signal"),
]


def scaled(scale, rotation=None, translation=None):
    pose = {"scale": [scale] * 3}
    if rotation:
        pose["rotation"] = rotation
    if translation:
        pose["translation"] = translation
    return pose


BLOCK_IN_HAND = {
    "gui": scaled(0.625, [30, 45, 0]),
    "ground": scaled(0.25, translation=[0, 3, 0]),
    "fixed": scaled(0.5),
    "thirdperson_righthand": scaled(0.375, [75, 45, 0], [0, 2.5, 0]),
    "firstperson_righthand": scaled(0.4, [0, 45, 0]),
    "firstperson_lefthand": scaled(0.4, [0, 225, 0]),
}
CLOTH_IN_HAND = {
    "gui": scaled(0.875),
    "ground": scaled(0.5, translation=[0, 2, 0]),
    "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7]},
    "thirdperson_righthand": scaled(0.55, translation=[0, 3, 1]),
    "firstperson_righthand": scaled(0.68, [0, -90, 25], [1.13, 3.2, 1.13]),
    "fixed": {"rotation": [0, 180, 0]},
}


def make_models():
    def block(name, textures, parts):
        write(ALL, f"{ASSETS}/models/block/{name}.json", {"parent": "minecraft:block/block", "textures": textures,
                                                         "elements": parts})
        write(ALL, f"{ASSETS}/blockstates/{name}.json", {"variants": {
            f"facing={side}": {"model": f"{ID}:block/{name}", **({"y": turn} if turn else {})}
            for side, turn in {"south": 0, "west": 90, "north": 180, "east": 270}.items()}})

    def block_item(name, textures, parts):
        write(ALL, f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:block/block", "textures": textures,
                                                        "elements": parts, "display": BLOCK_IN_HAND})

    def flat_item(name):
        write(ALL, f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:item/generated",
                                                        "textures": {"layer0": f"{ID}:item/{name}"}})

    block("power_loom", LOOM_TEXTURES, LOOM)
    block_item("power_loom", {**LOOM_TEXTURES, "warp": "minecraft:block/white_wool", "cloth": "minecraft:block/red_wool"},
               LOOM_ITEM)
    block("jacquard_head", HEAD_TEXTURES, HEAD)
    block_item("jacquard_head", {**HEAD_TEXTURES, "card": "minecraft:block/birch_planks"}, HEAD_ITEM)
    block("card_reader", READER_TEXTURES, READER)
    block_item("card_reader", {**READER_TEXTURES, "card": "minecraft:block/birch_planks", "shaft": "create:block/axis",
                               "signal": "minecraft:block/redstone_block"}, READER_ITEM)
    spools = [f"{color}_thread_spool" for color in COLORS]
    for name in ["card_chain", *spools]:
        flat_item(name)

    # The game draws cloth with code, so the model only has the color of the particles.
    particle = {"particle": "minecraft:block/white_wool"}
    write(ALL, f"{ASSETS}/blockstates/woven_cloth.json", {"variants": {"": {"model": f"{ID}:block/woven_cloth"}}})
    write(ALL, f"{ASSETS}/models/block/woven_cloth.json", {"textures": particle})
    cloth_item = {"gui_light": "front", "textures": particle, "display": CLOTH_IN_HAND}
    write(CREATE, f"{ASSETS}/models/item/woven_cloth.json", {"parent": "builtin/entity", **cloth_item})
    write(CREATE_FLY, f"{ASSETS}/models/item/woven_cloth.json", cloth_item)

    # Newer versions have another file for each item.
    for name in ["power_loom", "jacquard_head", "card_reader", "card_chain", *spools]:
        write(CREATE_FLY, f"{ASSETS}/items/{name}.json", {"model": {"type": "minecraft:model",
                                                                   "model": f"{ID}:item/{name}"}})
    write(CREATE_FLY, f"{ASSETS}/items/woven_cloth.json", {"model": {
        "type": "minecraft:special", "base": f"{ID}:item/woven_cloth", "model": {"type": f"{ID}:woven_cloth"}}})


# -------------------------------------------------------------------------------------------------------------- Textures

def save(name, image):
    file = ALL / ASSETS / "textures" / f"{name}.png"
    file.parent.mkdir(parents=True, exist_ok=True)
    image.save(file)


def shade(rgb, light):
    return tuple(min(255, int((rgb >> shift & 0xFF) * light)) for shift in (16, 8, 0)) + (255,)


def draw(rows, palette):
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, letter in enumerate(row):
            if letter in palette:
                image.putpixel((x, y), palette[letter])
    return image


WOOD = {"o": (58, 38, 24, 255), "a": (121, 85, 52, 255), "b": (160, 116, 73, 255), "c": (191, 146, 97, 255)}
SPOOL = [
    "                ",
    "    oooooooo    ",
    "   occcbbbaao   ",
    "   obbbaaaaao   ",
    "    oooooooo    ",
    "   o........o   ",
    "   o........o   ",
    "   o........o   ",
    "   o........o   ",
    "   o........o   ",
    "   o........o   ",
    "    oooooooo    ",
    "   occcbbbaao   ",
    "   obbbaaaaao   ",
    "    oooooooo    ",
    "                ",
]
CARD = {"o": (92, 66, 43, 255), "c": (227, 205, 156, 255), "d": (201, 175, 124, 255), "h": (58, 42, 30, 255),
        "s": (150, 60, 50, 255)}
CARDS = [
    "                ",
    "  oooooooooooo  ",
    "  ochchhchchho  ",
    "  oddddddddddo  ",
    "  oosoooooosoo  ",
    "  ochhchchhcho  ",
    "  oddddddddddo  ",
    "  oosoooooosoo  ",
    "  ohchhchhchco  ",
    "  oddddddddddo  ",
    "  oosoooooosoo  ",
    "  ochchhchhcho  ",
    "  oddddddddddo  ",
    "  oooooooooooo  ",
    "                ",
    "                ",
]


def make_textures():
    save("item/card_chain", draw(CARDS, CARD))
    # A round spool, so it is the brightest left of the middle. Every other row of thread is a bit darker.
    roundness = [0.62, 0.86, 1.02, 1.1, 1.0, 0.9, 0.76, 0.58]
    for color, rgb in zip(COLORS, RGB):
        image = draw(SPOOL, WOOD)
        for y in range(5, 11):
            for x in range(4, 12):
                light = roundness[x - 4] * (0.86 if (y + (x - 4) // 3) % 2 else 1)
                # Black thread needs some light to look like more than a hole.
                image.putpixel((x, y), shade(max(rgb, 0x2B2B31) if color == "black" else rgb, light))
        save(f"item/{color}_thread_spool", image)

    # Wool, wood and metal next to each other. The code gives the wool its color.
    noise = random.Random(16)
    parts = Image.new("RGBA", (64, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            twist = (x + y) % 4
            wool = 0.9 if twist == 0 else 1 if twist < 3 else 0.95
            parts.putpixel((x, y), shade(0xFFFFFF, wool - noise.random() * 0.04))
            grain = 0.92 if y % 5 == 0 else 1.04 if y % 5 == 2 else 1
            parts.putpixel((16 + x, y), shade(0xA9814D, grain - noise.random() * 0.06))
            parts.putpixel((32 + x, y), shade(0xD8D8DC, (0.9 if (x + y) % 7 == 0 else 1) - noise.random() * 0.03))
    save("block/loom_parts", parts)


# ------------------------------------------------------------------------------------------------------------------ Data

class Format:
    """How one group of versions writes its data files."""

    def __init__(self, folder, plural, result, ingredient):
        self.folder = folder
        # Older versions have folders like "recipes" and "tags/items", and newer ones "recipe" and "tags/item".
        self.s = "s" if plural else ""
        self.result = result
        self.ingredient = ingredient

    def recipe(self, name, content):
        write(self.folder, f"data/{ID}/recipe{self.s}/{name}.json", content)

    def shaped(self, name, pattern, key, item, count=1):
        self.recipe(name, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                           "key": {letter: self.ingredient(thing) for letter, thing in key.items()},
                           "result": {self.result: item, "count": count}})

    def shapeless(self, name, ingredients, item, count=1):
        self.recipe(name, {"type": "minecraft:crafting_shapeless", "category": "misc", "group": name.split("/")[0],
                           "ingredients": [self.ingredient(thing) for thing in ingredients],
                           "result": {self.result: item, "count": count}})

    def tag(self, namespace, kind, name, values):
        write(self.folder, f"data/{namespace}/tags/{kind}{self.s}/{name}.json", {"values": values})


def as_object(thing):
    return {"tag": thing[1:]} if thing.startswith("#") else {"item": thing}


FORMATS = [
    Format(ROOT / "shared/minecraft-1.20.1/resources", True, "item", as_object),
    Format(ROOT / "versions/neoforge-1.21.1/src/main/resources", False, "id", as_object),
    Format(CREATE_FLY, False, "id", str),
]


def make_recipes_and_tags():
    for form in FORMATS:
        form.shaped("power_loom", [" L ", "SCS", "ACA"],
                    {"L": "minecraft:loom", "S": "create:shaft", "C": "create:andesite_casing",
                     "A": "create:andesite_alloy"}, f"{ID}:power_loom")
        form.shaped("jacquard_head", ["BGB", "TTT", "B B"],
                    {"B": "create:brass_sheet", "G": "create:cogwheel", "T": "minecraft:string"}, f"{ID}:jacquard_head")
        form.shaped("card_reader", ["BEB", "SCS"],
                    {"B": "create:brass_sheet", "E": "create:electron_tube", "S": "create:shaft",
                     "C": "create:andesite_casing"}, f"{ID}:card_reader")
        form.shaped("card_chain", ["PPP", "S S", "PPP"], {"P": "minecraft:paper", "S": "minecraft:string"},
                    f"{ID}:card_chain")
        for color in COLORS:
            form.shapeless(f"thread_spool/{color}_from_wool", ["minecraft:stick", f"minecraft:{color}_wool"],
                           f"{ID}:{color}_thread_spool", 2)
            form.shaped(f"thread_spool/{color}_dyeing", ["SSS", "SDS", "SSS"],
                        {"S": f"#{ID}:thread_spools", "D": f"minecraft:{color}_dye"}, f"{ID}:{color}_thread_spool", 8)
        form.tag(ID, "item", "thread_spools", [f"{ID}:{color}_thread_spool" for color in COLORS])
        form.tag("minecraft", "block", "mineable/axe", [f"{ID}:power_loom", f"{ID}:jacquard_head", f"{ID}:card_reader"])
        # Create moves these with the wall they hang on.
        form.tag("create", "block", "brittle", [f"{ID}:woven_cloth"])


def make_loot_tables():
    old = {"conditions": [{"condition": "minecraft:survives_explosion"}]}
    new = {"condition": {"type": "minecraft:survives_explosion"}}
    folders = {
        "shared/minecraft-1.20.1/resources/data/warpweft/loot_tables": old,
        "versions/neoforge-1.21.1/src/main/resources/data/warpweft/loot_table": old,
        "versions/fabric-26.1.2/src/main/resources/data/warpweft/loot_table": old,
        "versions/fabric-26.2/src/main/resources/data/warpweft/loot_table": old,
        "versions/fabric-26.3/src/main/resources/data/warpweft/loot_table": new,
    }
    for folder, condition in folders.items():
        # The cloth isn't here, because it drops itself with code.
        for name in ("power_loom", "jacquard_head", "card_reader"):
            write(ROOT / folder, f"blocks/{name}.json", {"type": "minecraft:block", "pools": [
                {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{ID}:{name}"}], **condition}]})


# ------------------------------------------------------------------------------------------------------- Blocks in files

def write_structure(files, size, blocks):
    """Writes blocks the way the game saves structures. Every block is a position, a name and its properties."""
    def text(value):
        return struct.pack(">H", len(value)) + value.encode()

    def tag(kind, name, content):
        return bytes([kind]) + text(name) + content

    def numbers(*values):
        return bytes([3]) + struct.pack(">i", len(values)) + b"".join(struct.pack(">i", v) for v in values)

    def compounds(contents):
        return bytes([10]) + struct.pack(">i", len(contents)) + b"".join(content + b"\0" for content in contents)

    def state(name, properties):
        """Minecraft 26.3 has other names for these. Nobody minds the ones they don't know."""
        content = tag(8, "Name", text(name)) + tag(8, "id", text(name))
        if properties:
            values = b"".join(tag(8, key, text(value)) for key, value in properties) + b"\0"
            content += tag(10, "Properties", values) + tag(10, "properties", values)
        return content

    states = list(dict.fromkeys([(name, tuple(properties.items())) for _, name, properties in blocks]))
    content = (bytes([10]) + text("") + tag(3, "DataVersion", struct.pack(">i", 3465))
               + tag(9, "size", numbers(*size))
               + tag(9, "palette", compounds([state(*entry) for entry in states] or [tag(8, "Name", text("minecraft:air"))]))
               + tag(9, "blocks", compounds([
                   tag(3, "state", struct.pack(">i", states.index((name, tuple(properties.items())))))
                   + tag(9, "pos", numbers(*pos)) for pos, name, properties in blocks]))
               + tag(9, "entities", compounds([])) + b"\0")
    for file in files:
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_bytes(gzip.compress(content, mtime=0))


def make_test_room(width, height, depth):
    write_structure([ROOT / f"shared/gametest-resources/data/{ID}/{folder}/empty.nbt"
                     for folder in ("structure", "structures")], (width, height, depth), [])


def make_ponder_scenes():
    """The blocks in the scenes of Scenes.java. Their front is the north side."""
    floor = [((x, 0, z), "minecraft:snow_block" if (x + z) % 2 else "minecraft:white_concrete", {})
             for x in range(5) for z in range(5)]
    shaft = [((3, 1, 2), "create:shaft", {"axis": "x", "waterlogged": "false"}),
             ((4, 1, 2), "create:cogwheel", {"axis": "x", "waterlogged": "false"})]
    loom = [((2, 1, 2), f"{ID}:power_loom", {"facing": "north"})] + shaft
    scenes = {
        "power_loom": loom + [
            ((2, 2, 2), "minecraft:hopper", {"enabled": "true", "facing": "down"}),
            ((2, 1, 1), "create:andesite_funnel", {"extracting": "true", "facing": "north", "powered": "false",
                                                   "waterlogged": "false"})],
        "jacquard_head": loom + [((2, 2, 2), f"{ID}:jacquard_head", {"facing": "north"})],
        "card_reader": [((2, 1, 2), f"{ID}:card_reader", {"facing": "north"})] + shaft + [
            ((2, 1, 1), "minecraft:redstone_wire", {"east": "none", "north": "none", "power": "0", "south": "side",
                                                    "west": "side"}),
            ((1, 1, 1), "create:nixie_tube", {"face": "floor", "facing": "west", "waterlogged": "false"}),
            ((2, 2, 2), "minecraft:hopper", {"enabled": "true", "facing": "down"})],
        "woven_cloth": [((x, y, 3), "minecraft:spruce_planks", {}) for y in (1, 2, 3) for x in (1, 2, 3, 4)]
        + [((x, y, 2), f"{ID}:woven_cloth", {"face": "wall", "facing": "north"}) for y in (1, 2) for x in (2, 3)]
        + [((x, 1, 0), f"{ID}:woven_cloth", {"face": "floor", "facing": "south"}) for x in (1, 2, 3)],
    }
    for name, blocks in scenes.items():
        write_structure([ALL / f"{ASSETS}/ponder/{name}.nbt"], (5, 4, 5), floor + blocks)


make_models()
make_textures()
make_recipes_and_tags()
make_loot_tables()
make_test_room(7, 5, 7)
make_ponder_scenes()
