#!/usr/bin/env python3
"""Tests the finished jars on real servers: every jar, on every loader it is for.

Run "gradlew build" first. This downloads each server with the newest Create that fits, starts it three times, and checks
through its console what looms, cards and cloths do:

  1. With the last release, it builds a small mill and stops halfway through a cloth.
  2. With the new jar, everything in that world has to be the same. New looms weave with and without cards,
     a Card Reader turns cards into redstone, and a Schematicannon builds cloth and a loom.
  3. After a restart, a half-finished cloth goes on.

The servers and their logs are in build/test_jars. Needs Java 17, 21 and 25, and only what comes with Python.
"""
import argparse
import gzip
import json
import os
import re
import shutil
import struct
import subprocess
import sys
import threading
import time
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
WORK = ROOT / "build/test_jars"
DOWNLOADS = WORK / "downloads"
# How long to wait for something, in seconds. Generous, so a slow machine doesn't fail.
START_LIMIT = 900
WAIT_LIMIT = 240
DOWNLOAD_TRIES = 4

COLORS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
          "blue", "brown", "green", "red", "black"]
FULL_ROW = 0xFFFF
# Different in both directions, so a mirrored or upside down cloth isn't the same. The bottom row comes first.
LETTER_F = [sum(1 << column for column, stitch in enumerate(row) if stitch == "#") for row in reversed([
    "................",
    "................",
    "..##########....",
    "..##########....",
    "..##............",
    "..##............",
    "..#######.......",
    "..#######.......",
    "..##............",
    "..##............",
    "..##............",
    "..##............",
    "..##............",
    "..##............",
    "................",
    "................"])]


class Failure(Exception):
    pass


def check(is_right, what):
    if not is_right:
        raise Failure(what)


def check_equals(actual, expected, what):
    check(actual == expected, f"Expected {what} to be {expected}, but it is {actual}")


# ------------------------------------------------------------------------------------------------------------ Downloads

download_lock = threading.Lock()


def fetch(url):
    for attempt in range(1, DOWNLOAD_TRIES + 1):
        try:
            request = urllib.request.Request(url, headers={"User-Agent": "test_jars"})
            with urllib.request.urlopen(request, timeout=120) as answer:
                return answer.read()
        except OSError as error:
            if attempt == DOWNLOAD_TRIES:
                raise Failure(f"Could not download {url}: {error}") from error
            time.sleep(30 * attempt)


def fetch_json(url):
    return json.loads(fetch(url))


def download(url, name=None):
    """Returns the file. It is only downloaded once."""
    file = DOWNLOADS / (name or urllib.parse.unquote(url.rsplit("/", 1)[1]))
    with download_lock:
        if not file.exists():
            DOWNLOADS.mkdir(parents=True, exist_ok=True)
            part = file.with_name(file.name + ".part")
            part.write_bytes(fetch(url))
            part.rename(file)
    return file


def numbers(version):
    return tuple(int(number) for number in version.split("."))


def newest_mod(project, minecraft, loader, version_range=None):
    """The newest file on Modrinth, which is what players have."""
    query = urllib.parse.urlencode({"game_versions": json.dumps([minecraft]), "loaders": json.dumps([loader])})
    limits = [numbers(limit) for limit in re.findall(r"\d+\.\d+\.\d+", version_range or "")]
    found = []
    for version in fetch_json(f"https://api.modrinth.com/v2/project/{project}/version?{query}"):
        # Such as "mc1.20.1-6.0.8", "6.0.10+mc1.21.1" or "26.3-6.0.9-3"
        name = re.sub(rf"(mc)?{re.escape(minecraft)}(?![\d.])", "", version["version_number"])
        number = re.search(r"\d+\.\d+\.\d+(\.\d+)?", name)
        if not number:
            continue
        number = numbers(number[0])
        if limits and (number < limits[0] or len(limits) > 1 and number >= limits[1]):
            continue
        found.append((number, version["date_published"], version))
    check(found, f"There is no {project} for Minecraft {minecraft} on {loader}")
    version = max(found, key=lambda entry: entry[:2])[2]
    file = next((file for file in version["files"] if file["primary"]), version["files"][0])
    return download(file["url"], f"{project}-{file['filename']}")


def newest_maven_version(url, prefix):
    versions = re.findall(r"<version>([^<]+)</version>", fetch(f"{url}/maven-metadata.xml").decode())
    fitting = [version for version in versions if version.startswith(prefix) and re.fullmatch(r"[\d.\-]+", version)]
    check(fitting, f"There is no version {prefix} in {url}")
    return max(fitting, key=lambda version: [int(number) for number in re.findall(r"\d+", version)])


# ----------------------------------------------------------------------------------------- What the console says (SNBT)

def parse_snbt(text):
    """Reads what "data get" shows. Numbers lose their type, because that differs between versions."""
    tokens = re.findall(r'"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|[{}\[\],:]|[BIL];|[^\s{}\[\],:;"\']+', text)
    position = 0

    def plain(token):
        if token[0] in "\"'":
            return re.sub(r"\\(.)", r"\1", token[1:-1])
        number = re.fullmatch(r"(-?\d+)[bsLlB]?", token)
        if number:
            return int(number[1])
        number = re.fullmatch(r"(-?\d*\.?\d+(?:[eE][-+]?\d+)?)[fdFD]?", token)
        return float(number[1]) if number else token

    def value():
        nonlocal position
        token = tokens[position]
        position += 1
        if token == "{":
            result = {}
            while tokens[position] != "}":
                name = str(plain(tokens[position]))
                position += 2
                result[name] = value()
                if tokens[position] == ",":
                    position += 1
            position += 1
            return result
        if token == "[":
            result = []
            if tokens[position] in ("B;", "I;", "L;"):
                position += 1
            while tokens[position] != "]":
                result.append(value())
                if tokens[position] == ",":
                    position += 1
            position += 1
            return result
        return plain(token)

    return value()


class Long(int):
    """A number that is saved with 64 bits. Other numbers have 32."""


def nbt_file(content):
    """What Create reads as a schematic."""
    def text(value):
        return struct.pack(">H", len(value.encode())) + value.encode()

    def tag(value):
        """Returns the number of its type, and the value itself."""
        if isinstance(value, Long):
            return 4, struct.pack(">q", value)
        if isinstance(value, int):
            return 3, struct.pack(">i", value)
        if isinstance(value, str):
            return 8, text(value)
        if isinstance(value, dict):
            parts = [(text(name), *tag(part)) for name, part in value.items()]
            return 10, b"".join(bytes([kind]) + name + part for name, kind, part in parts) + b"\0"
        parts = [tag(part) for part in value]
        return 9, bytes([parts[0][0] if parts else 0]) + struct.pack(">i", len(parts)) + b"".join(part for _, part in parts)

    kind, body = tag(content)
    return gzip.compress(bytes([kind]) + text("") + body)


# -------------------------------------------------------------------------------------------------------------- Versions

class Combination:
    """A jar on a loader."""

    def __init__(self, folder, loader, port):
        self.folder = folder
        self.loader = loader
        self.port = port
        self.settings = read_properties(ROOT / "versions" / folder / "gradle.properties")
        self.minecraft = self.settings["minecraft_version"]
        self.name = folder if folder.startswith(loader) else f"{folder}-on-{loader}"
        self.home = WORK / self.name
        self.is_old = self.minecraft == "1.20.1"

    # Items are written differently before 1.21

    def item(self, name, count, **data):
        content = ",".join(f'"warpweft:{key}":{value}' if not self.is_old else f"{key.capitalize()}:{value}"
                           for key, value in data.items())
        if self.is_old:
            return f'id:"{name}",Count:{count}b' + (f",tag:{{{content}}}" if data else "")
        return f'id:"{name}",count:{count}' + (f",components:{{{content}}}" if data else "")

    def inventory(self, *items):
        return "Items:[" + ",".join(f"{{Slot:{slot}b,{item}}}" for slot, item in enumerate(items)) + "]"

    def read_item(self, stack):
        """Returns the name, the count and the data of an item, or None for an empty slot."""
        if not stack or stack["id"] == "minecraft:air":
            return None
        data = stack.get("tag", stack.get("components", {}))
        data = {key.split(":")[-1].lower(): value for key, value in data.items()}
        return stack["id"], stack.get("Count", stack.get("count", 1)), data

    # Installing

    def install(self):
        """Makes the folder of the server, with everything but this mod. Only the server itself can stay from last time."""
        for folder in ("world", "mods", "config", "logs", "crash-reports"):
            shutil.rmtree(self.home / folder, ignore_errors=True)
        (self.home / "mods").mkdir(parents=True)
        (self.home / "eula.txt").write_text("eula=true\n")
        (self.home / "server.properties").write_text("\n".join([
            "online-mode=false", "server-ip=127.0.0.1", f"server-port={self.port}", "level-type=minecraft\\:flat",
            "generate-structures=false", "spawn-monsters=false", "spawn-animals=false", "spawn-npcs=false",
            "difficulty=peaceful", "view-distance=3", "simulation-distance=3", "max-tick-time=-1",
            "pause-when-empty-seconds=-1", "sync-chunk-writes=false"]) + "\n")
        needs = {"create": ["create"], "create-fabric": ["create-fabric"], "create-fly": ["create-fly"],
                 "fabric-api": ["fabric-api"]}
        for need in self.settings["release_needs"].split(","):
            for project in needs[need]:
                is_create = project.startswith("create")
                mod = newest_mod(project, self.minecraft, self.loader, self.settings["create_range"] if is_create else None)
                print(f"[{self.name}] {mod.name}", flush=True)
                shutil.copy(mod, self.home / "mods")
        self.command = self.install_fabric() if self.loader == "fabric" else self.install_forge()

    def java(self):
        version = self.settings["java_version"]
        for folder in sorted(Path("/usr/lib/jvm").glob(f"*{version}*")):
            if (folder / "bin/java").exists():
                return str(folder / "bin/java")
        java = os.environ.get(f"JAVA_{version}_HOME")
        check(java, f"There is no Java {version}. Set JAVA_{version}_HOME")
        return str(Path(java) / "bin/java")

    def install_fabric(self):
        meta = "https://meta.fabricmc.net/v2/versions"
        loader = next(entry["loader"]["version"] for entry in fetch_json(f"{meta}/loader/{self.minecraft}")
                      if entry["loader"]["stable"])
        installer = next(entry["version"] for entry in fetch_json(f"{meta}/installer") if entry["stable"])
        print(f"[{self.name}] Fabric Loader {loader}", flush=True)
        server = download(f"{meta}/loader/{self.minecraft}/{loader}/{installer}/server/jar",
                          f"fabric-server-{self.minecraft}-{loader}-{installer}.jar")
        shutil.copy(server, self.home / "server.jar")
        return [self.java(), "-Xmx2G", "-jar", "server.jar", "nogui"]

    def install_forge(self):
        if self.loader == "forge":
            maven, prefix = "https://maven.minecraftforge.net/net/minecraftforge/forge", f"{self.minecraft}-"
        elif self.is_old:
            maven, prefix = "https://maven.neoforged.net/releases/net/neoforged/forge", f"{self.minecraft}-47.1.106"
        else:
            maven = "https://maven.neoforged.net/releases/net/neoforged/neoforge"
            prefix = self.minecraft.split(".", 1)[1] + "."
        version = newest_maven_version(maven, prefix)
        name = maven.rsplit("/", 1)[1]
        print(f"[{self.name}] {self.loader} {version}", flush=True)
        installer = download(f"{maven}/{version}/{name}-{version}-installer.jar", f"{self.loader}-{version}-installer.jar")
        arguments = f"libraries/net/*/*/{version}/unix_args.txt"
        done = self.home / "installed.txt"
        is_done = done.exists() and done.read_text() == version
        for attempt in range(1, 1 if is_done else DOWNLOAD_TRIES + 1):
            with open(self.home / "install.log", "w") as log:
                if subprocess.run([self.java(), "-jar", str(installer), "--installServer"], cwd=self.home, stdout=log,
                                  stderr=subprocess.STDOUT).returncode == 0:
                    break
            check(attempt < DOWNLOAD_TRIES, f"The installer failed. See {self.home / 'install.log'}")
            time.sleep(60 * attempt)
        done.write_text(version)
        arguments = next(self.home.glob(arguments))
        return [self.java(), "-Xmx2G", f"@{arguments.relative_to(self.home)}", "nogui"]

    def use_jar(self, jar):
        for file in (self.home / "mods").glob("create-warp-and-weft-*.jar"):
            file.unlink()
        shutil.copy(jar, self.home / "mods")


def read_properties(file):
    lines = [line.split("=", 1) for line in file.read_text().splitlines() if "=" in line and not line.startswith("#")]
    return {key.strip(): value.strip() for key, value in lines}


def find_jar(root, combination):
    version = read_properties(root / "gradle.properties")["mod_version"]
    folder = root / "versions" / combination.folder / "build/libs"
    jars = list(folder.glob(f"create-warp-and-weft-{version}+*.jar"))
    check(len(jars) == 1, f"Expected one jar of version {version} in {folder}, but there are {len(jars)}")
    return jars[0]


# ---------------------------------------------------------------------------------------------------------------- Server

class Server:

    def __init__(self, combination, step, update=None):
        """The update is the old and the new version of the mod, if this is the first start with the new one."""
        self.combination = combination
        self.update = update
        self.log = combination.home / f"{step}.log"
        self.lines = []
        self.process = subprocess.Popen(combination.command, cwd=combination.home, stdin=subprocess.PIPE,
                                        stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors="replace")
        threading.Thread(target=self.read, daemon=True).start()

    def read(self):
        with open(self.log, "w") as log:
            for line in self.process.stdout:
                line = re.sub(r"\x1b\[[0-9;]*m", "", line)
                log.write(line)
                log.flush()
                self.lines.append(line.rstrip("\n"))

    def __enter__(self):
        try:
            self.wait_for_line(r"Done \([\d.,]+ ?s\)!", 0, START_LIMIT)
        except BaseException:
            self.process.kill()
            raise
        return self

    def __exit__(self, kind, error, trace):
        if self.process.poll() is None:
            self.type("stop")
            try:
                self.process.wait(WAIT_LIMIT)
            except subprocess.TimeoutExpired:
                self.process.kill()
                if kind is None:
                    raise Failure("The server didn't stop")
        if kind is None:
            self.check_log()

    def type(self, command):
        self.process.stdin.write(command + "\n")
        self.process.stdin.flush()

    def wait_for_line(self, pattern, start, limit=WAIT_LIMIT):
        end = time.time() + limit
        position = start
        while time.time() < end:
            while position < len(self.lines):
                found = re.search(pattern, self.lines[position])
                if found:
                    return found
                position += 1
            check(self.process.poll() is None, f"The server stopped by itself. See {self.log}")
            time.sleep(0.05)
        raise Failure(f"The console never said {pattern}. See {self.log}")

    def run(self, command, answer):
        start = len(self.lines)
        self.type(command)
        return self.wait_for_line(answer, start)

    def set_block(self, pos, block):
        # Something else that is in the way would make this fail, so a second try can't hide a mistake.
        found = self.run(f"setblock {pos} {block}", r"(Changed the block at|Could not set the block|<--\[HERE\]|Unknown)")
        check(found[1] == "Changed the block at", f"Could not place {block}: {found.string}")

    def get_block(self, pos):
        found = self.run(f"data get block {pos}", rf"{pos.replace(' ', ', ')} has the following block data: (.*)$")
        return parse_snbt(found[1])

    def wait_until(self, condition, what):
        """Waits until this returns something, and returns that."""
        end = time.time() + WAIT_LIMIT
        while time.time() < end:
            result = condition()
            if result:
                return result
            time.sleep(0.25)
        raise Failure(f"Waited too long until {what}")

    def is_update_notice(self, entry):
        """Forge and NeoForge say this about every mod that was updated since the world was last open."""
        old, new = self.update
        return re.fullmatch(r"\[[^\n]*The following mods have version differences that were not resolved:\n"
                            rf"warpweft \(version {re.escape(old)} -> {re.escape(new)}\)\n"
                            r"Things may not work well\.\s*", entry) is not None

    def check_log(self):
        """Fails if there is an error or a warning about this mod, also in the lines that belong to it."""
        entries = []
        for line in self.lines:
            if line.startswith("[") or not entries:
                entries.append(line)
            else:
                entries[-1] += "\n" + line
        for entry in entries:
            if self.update and self.is_update_notice(entry):
                continue
            if re.match(r"\[[^\n]*(WARN|ERROR|FATAL)\]", entry) and re.search(r"warp ?weft|warp & weft|warp-and-weft",
                                                                             entry, re.IGNORECASE):
                raise Failure(f"The log of the server has a problem:\n{entry[:3000]}")


# ------------------------------------------------------------------------------------------------------------ The checks

def solid(color):
    return threads([color] * 16)


def threads(colors):
    """16 colors in one number, the way the mod saves them."""
    number = sum(COLORS.index(color) << 4 * index for index, color in enumerate(colors))
    return number - (1 << 64) if number >> 63 else number


def weave(rows, warp, weft):
    return f"{{rows:[{','.join(map(str, rows))}],warp:{warp}L,weft:{weft}L}}"


class Mill:
    """A loom that faces south, with a motor on its left, a hopper behind it, and a head on top if there are cards."""

    def __init__(self, server, x, z=4):
        self.server = server
        self.combination = server.combination
        self.loom = f"{x} -58 {z}"
        self.motor = f"{x - 1} -58 {z}"
        self.hopper = f"{x} -58 {z - 1}"
        self.head = f"{x} -57 {z}"

    def build(self, speed, spools, cards=None, warp="white", shuttle="black"):
        """Everything but the motor is there before it turns, so it can't miss anything."""
        item = self.combination.item
        setup = f"Setup:{{warp:{solid(warp)}L,shuttle:\"{shuttle}\"}}"
        self.server.set_block(self.loom, f"warpweft:power_loom[facing=south]{{{setup}}}")
        if cards:
            chain = item("warpweft:card_chain", 1, cards=str(cards))
            self.server.set_block(self.head, f"warpweft:jacquard_head[facing=south]{{Cards:{{{chain}}}}}")
        content = self.combination.inventory(*[item(f"warpweft:{color}_thread_spool", count)
                                               for color, count in spools.items()])
        self.server.set_block(self.hopper, f"minecraft:hopper[facing=south]{{{content}}}")
        self.start(speed)

    def start(self, speed):
        self.server.set_block(self.motor, f"create:creative_motor[facing=east]{{ScrollValue:{speed}}}")

    def stop(self):
        self.server.set_block(self.motor, "minecraft:stone")

    def state(self):
        """Everything in the loom, whatever slots it is in."""
        data = self.server.get_block(self.loom)
        items = [item for item in map(self.combination.read_item, data["Items"]) if item]
        spools = {}
        for name, count, _ in items:
            if name.endswith("_thread_spool"):
                color = name.split(":")[1][:-len("_thread_spool")]
                spools[color] = spools.get(color, 0) + count
        return {"spools": spools, "cloths": [item for item in items if item[0] == "warpweft:woven_cloth"],
                "started": data["StartedSpools"], "setup": data["Setup"], "cloth": data["Cloth"], "work": data["Work"]}

    def cloths(self, count):
        def find():
            cloths = self.state()["cloths"]
            return cloths if cloths and cloths[0][1] >= count else None

        cloths = self.server.wait_until(find, f"there are {count} cloths in the loom at {self.loom}")
        check_equals(len(cloths), 1, "stacks of cloth")
        return cloths[0]

    def check_cloth(self, count, rows, warp, shuttle):
        """These cloths, and no thread that is left or missing."""
        _, amount, data = self.cloths(count)
        check_equals(amount, count, "cloths")
        check_equals(data["weave"], {"rows": rows, "warp": solid(warp), "weft": solid(shuttle)}, "pattern of the cloth")
        state = self.state()
        check_equals(state["spools"], {}, "spools that are left")
        check_equals(sum(state["started"]), 0, "thread that is left")
        check_equals([item for item in self.server.get_block(self.hopper).get("Items", [])], [], "items in the hopper")


def old_world(server):
    """What the last release makes. Returns what has to be the same later."""
    combination = server.combination
    server.run("forceload add 0 0 47 31", r"(forced loaded|force loaded)")
    item = combination.item

    # A full loom that stands still, halfway through a cloth, with as many colors as possible
    warp = threads(COLORS)
    empty = "{id:\"minecraft:air\",Count:0b}" if combination.is_old else "{}"
    spools = [f"{{{item(f'warpweft:{color}_thread_spool', 10 + index)}}}" for index, color in enumerate(COLORS[:8])]
    cloth = item("warpweft:woven_cloth", 3, weave=weave(LETTER_F, solid("red"), solid("cyan")))
    server.set_block("2 -58 4", "warpweft:power_loom[facing=south]{"
                     f"Items:[{','.join(spools)},{empty},{{{cloth}}}],"
                     f"StartedSpools:[{','.join(str(index) for index in range(16))}],"
                     f'Setup:{{warp:{solid("lime")}L,shuttle:"pink"}},'
                     f"Cloth:{weave(LETTER_F[:7], warp, solid('pink') & 0xFFFFFFFF)},"
                     'Work:{raised:5,progress:0.5f,status:"weaving",missing:"white"}}')
    server.set_block("2 -57 4", "warpweft:jacquard_head[facing=south]{Cards:{"
                     f"{item('warpweft:card_chain', 1, cards=str(LETTER_F))}}}}}")

    # One that really weaves, and then loses its motor
    mill = Mill(server, 6)
    mill.build(64, {"orange": 2, "blue": 2}, LETTER_F, "orange", "blue")
    server.wait_until(lambda: len(mill.state()["cloth"]["rows"]) >= 4 and mill.state()["cloths"],
                      "the loom is busy with its second cloth")
    mill.stop()

    # Cloth in every color on a wall, and items in a chest
    for x, color in enumerate(COLORS):
        server.set_block(f"{x} -58 10", "minecraft:stone")
        other = COLORS[(x + 5) % 16]
        rows = LETTER_F[x:] + LETTER_F[:x]
        server.set_block(f"{x} -58 11", "warpweft:woven_cloth[face=wall,facing=south]"
                         f"{{Weave:{weave(rows, solid(color), solid(other))}}}")
    server.set_block("20 -58 4", "minecraft:chest{" + combination.inventory(
        item("warpweft:card_chain", 1, cards=str(LETTER_F[:5])), item("warpweft:card_chain", 1),
        item("warpweft:woven_cloth", 2, weave=weave(LETTER_F, warp, warp)),
        *[item(f"warpweft:{color}_thread_spool", 64) for color in COLORS]) + "}")
    return world_state(server)


def world_state(server):
    read_item = server.combination.read_item
    looms = [Mill(server, x).state() for x in (2, 6)]
    for loom in looms:
        # The loom does not turn, but its row has a bit of progress that not every version writes in the same way.
        loom["work"]["progress"] = round(loom["work"]["progress"], 4)
    return {
        "looms": looms,
        "heads": [read_item(server.get_block(f"{x} -57 4")["Cards"]) for x in (2, 6)],
        "wall": [server.get_block(f"{x} -58 11")["Weave"] for x in range(16)],
        "chest": [read_item(stack) for stack in server.get_block("20 -58 4")["Items"]],
    }


def check_old_world(server, before):
    after = world_state(server)
    for part, content in before.items():
        for index, (old, new) in enumerate(zip(content, after[part])):
            check_equals(new, old, f"{part} {index + 1} in the world of the last release")
        check_equals(len(after[part]), len(content), f"number of {part}")


def weaving(server):
    with_cards, without_cards = Mill(server, 24), Mill(server, 28)
    with_cards.build(256, {"red": 2, "white": 2}, LETTER_F, "red", "white")
    without_cards.build(256, {"white": 1, "black": 1})
    with_cards.check_cloth(2, LETTER_F, "red", "white")
    without_cards.check_cloth(1, [FULL_ROW] * 16, "white", "black")


def weaving_all_colors(server):
    """Every warp thread has its own color, and a hopper brings all of them out of a chest."""
    mill = Mill(server, 38)
    item = server.combination.item
    spools = [item(f"warpweft:{color}_thread_spool", 2 if color == "black" else 1) for color in COLORS]
    server.set_block("38 -57 3", f"minecraft:chest{{{server.combination.inventory(*spools)}}}")
    server.set_block(mill.loom, f'warpweft:power_loom[facing=south]{{Setup:{{warp:{threads(COLORS)}L,shuttle:"black"}}}}')
    server.set_block(mill.hopper, "minecraft:hopper[facing=south]")
    mill.start(256)
    _, _, data = mill.cloths(1)
    check_equals(data["weave"], {"rows": [FULL_ROW] * 16, "warp": threads(COLORS), "weft": solid("black")},
                 "cloth in all colors")


def card_reader(server, x, chain, speed):
    """A Card Reader with a hopper full of cards above it, one for the cards that it read below it, and redstone in front."""
    combination = server.combination
    cards = combination.inventory(*[combination.item("warpweft:card_chain", 1, cards=str(cards)) for cards in chain])
    # Redstone also powers a normal block below it, and that would switch off the hopper next to it.
    server.set_block(f"{x} -58 15", "minecraft:glass")
    server.set_block(f"{x} -57 15", "minecraft:redstone_wire")
    server.set_block(f"{x} -58 14", "minecraft:hopper[facing=down]")
    server.set_block(f"{x} -57 14", "warpweft:card_reader[facing=south]")
    server.set_block(f"{x} -56 14", f"minecraft:hopper[facing=down]{{{cards}}}")
    server.set_block(f"{x - 1} -57 14", f"create:creative_motor[facing=east]{{ScrollValue:{speed}}}")


def has_signal(server, x, strength):
    """Whether the redstone in front of the reader is this strong."""
    return server.run(f"execute if block {x} -57 15 minecraft:redstone_wire[power={strength}]",
                      r"Test (passed|failed)")[1] == "passed"


def reading(server):
    """Two chains, one after the other. The second one stays in the reader."""
    first, second = [0x0001, 0x00FF], [0x0F00, 0xFFFF, 0]
    x = 24
    card_reader(server, x, [first, second], 8)
    for strength in (1, 8, 4, 15, 0):
        server.wait_until(lambda: has_signal(server, x, strength), f"the Card Reader gives a signal of {strength}")
    below = server.wait_until(lambda: server.get_block(f"{x} -58 14").get("Items"), "the cards are in the hopper below")
    check_equals(server.combination.read_item(below[0]), ("warpweft:card_chain", 1, {"cards": first}), "cards that were read")


READER = 28


def start_reading(server):
    """Stops a reader at its second card. Returns what has to be the same after the restart."""
    card_reader(server, READER, [[0x0007, 0x07FF, 0x0001]], 8)
    server.wait_until(lambda: has_signal(server, READER, 11), "the Card Reader is at its second card")
    server.set_block(f"{READER - 1} -57 14", "minecraft:stone")
    return reader_state(server)


def reader_state(server):
    data = server.get_block(f"{READER} -57 14")
    place = data["Place"]
    check(has_signal(server, READER, 11), "The redstone doesn't have the signal of the second card")
    return server.combination.read_item(data["Cards"]), place["card"], round(place["progress"], 4), data["Signal"]


def finish_reading(server, before):
    check_equals(reader_state(server), before, "Card Reader after the restart")
    server.set_block(f"{READER - 1} -57 14", "create:creative_motor[facing=east]{ScrollValue:8}")
    server.wait_until(lambda: has_signal(server, READER, 1), "the Card Reader goes on with its third card")


def schematicannon(server):
    """A cannon builds a cloth and a loom. It has to use the cloth with the right picture, and not the first one."""
    combination = server.combination
    item = combination.item
    cannon, chest, anchor = "43 -60 20", "42 -60 20", (42, -60, 25)
    warp, weft = threads(COLORS), solid("cyan")
    picture = {"rows": LETTER_F, "warp": warp, "weft": weft}
    is_fly = combination.loader == "fabric" and not combination.is_old
    running = 'State:"running"' if is_fly else 'State:"RUNNING"'
    colors = {"warp": solid("lime"), "shuttle": "pink"}

    def block(pos, state, **data):
        return {"pos": pos, "state": state, **({"nbt": data} if data else {})}

    folder = combination.home / "schematics/uploaded/tester"
    folder.mkdir(parents=True, exist_ok=True)
    (folder / "mill.nbt").write_bytes(nbt_file({
        # From 1.20.1. The game or Create updates it if blocks are written differently now.
        "DataVersion": 3465,
        "size": [3, 1, 2],
        "palette": [{"Name": "minecraft:stone"},
                    {"Name": "warpweft:woven_cloth", "Properties": {"face": "wall", "facing": "south"}},
                    {"Name": "warpweft:power_loom", "Properties": {"facing": "south"}}],
        "blocks": [block([0, 0, 0], 0),
                   block([0, 0, 1], 1, id="warpweft:woven_cloth",
                         Weave={"rows": LETTER_F, "warp": Long(warp), "weft": Long(weft)}),
                   # The thread that was in it doesn't come with the schematic.
                   block([2, 0, 0], 2, id="warpweft:power_loom", StartedSpools=[9] * 16,
                         Setup={"warp": Long(colors["warp"]), "shuttle": colors["shuttle"]})],
        "entities": []}))

    x, y, z = anchor
    if combination.is_old:
        schematic = ('id:"create:schematic",Count:1b,tag:{File:"mill.nbt",Owner:"tester",Deployed:1b,'
                     f'Anchor:{{X:{x},Y:{y},Z:{z}}},Rotation:"NONE",Mirror:"NONE"}}')
    else:
        schematic = ('id:"create:schematic",count:1,components:{"create:schematic_file":"mill.nbt",'
                     '"create:schematic_owner":"tester","create:schematic_deployed":true,'
                     f'"create:schematic_anchor":[I;{x},{y},{z}]}}')
    powder = item("minecraft:gunpowder", 16)
    inventory = (f"[{{{schematic}}},{{}},{{}},{{}},{{{powder}}}]" if is_fly
                 else f"{{Size:5,Items:[{{Slot:0,{schematic}}},{{Slot:4,{powder}}}]}}")

    def cloth(warp, weft):
        """With the same type of list as the mod uses, because 1.20.1 sees the difference."""
        return item("warpweft:woven_cloth", 1, weave=weave(LETTER_F, warp, weft).replace("rows:[", "rows:[I;"))

    server.set_block(chest, "minecraft:chest{" + combination.inventory(
        cloth(solid("red"), solid("cyan")), cloth(warp, weft), item("warpweft:power_loom", 1), item("minecraft:stone", 1))
        + "}")
    server.set_block(cannon, f'create:schematicannon{{Inventory:{inventory},{running}}}')
    server.wait_until(lambda: server.get_block(cannon)["Status"] == "ready", "the Schematicannon is ready")
    server.run(f'data merge block {cannon} {{{running}}}', "Modified block data")
    server.wait_until(lambda: server.get_block(cannon)["Status"] == "finished", "the Schematicannon is done")

    def built(place):
        """The last block can still be in the air."""
        server.wait_until(lambda: "block data: {" in server.run(
            f"data get block {place}", r"(has the following block data|is not a block entity)").string, f"{place} is built")
        return server.get_block(place)

    check_equals(built(f"{x} {y} {z + 1}")["Weave"], picture, "picture of the cloth from the schematic")
    loom = Mill(server, 0)
    loom.loom = f"{x + 2} {y} {z}"
    built(loom.loom)
    state = loom.state()
    check_equals(state["setup"], colors, "colors of the loom from the schematic")
    check_equals((state["spools"], sum(state["started"])), ({}, 0), "thread in the loom from the schematic")
    left = [combination.read_item(stack) for stack in server.get_block(chest)["Items"]]
    check_equals([(name, data["weave"]) for name, _, data in left],
                 [("warpweft:woven_cloth", {"rows": LETTER_F, "warp": solid("red"), "weft": solid("cyan")})],
                 "what the Schematicannon left in the chest")


HALFWAY = 34


def start_half_a_cloth(server):
    mill = Mill(server, HALFWAY)
    mill.build(32, {"yellow": 1, "green": 1}, LETTER_F, "yellow", "green")
    server.wait_until(lambda: len(mill.state()["cloth"]["rows"]) >= 4, "the loom is halfway")
    # The motor goes away, so nothing changes until the restart.
    mill.stop()
    state = mill.state()
    check(4 <= len(state["cloth"]["rows"]) < 16, "The loom isn't halfway")
    return state


def finish_half_a_cloth(server, before):
    mill = Mill(server, HALFWAY)
    check_equals(mill.state(), before, "loom after the restart")
    mill.start(256)
    mill.check_cloth(1, LETTER_F, "yellow", "green")


# ----------------------------------------------------------------------------------------------------------- Running them

def test(combination, last_release):
    start = time.time()
    jar = find_jar(ROOT, combination)
    combination.install()
    combination.use_jar(find_jar(last_release, combination))
    with Server(combination, "1-last-release") as server:
        world = old_world(server)
    combination.use_jar(jar)
    update = [read_properties(root / "gradle.properties")["mod_version"] for root in (last_release, ROOT)]
    with Server(combination, "2-new-jar", update) as server:
        check_old_world(server, world)
        weaving(server)
        weaving_all_colors(server)
        schematicannon(server)
        half = start_half_a_cloth(server)
        reading(server)
        card = start_reading(server)
    with Server(combination, "3-restarted") as server:
        finish_half_a_cloth(server, half)
        finish_reading(server, card)
        check_old_world(server, world)
    print(f"[{combination.name}] ok, with {jar.name}, in {time.time() - start:.0f} s", flush=True)


def build_last_release(folders):
    """Builds the jars of the last version that was published. Returns the folder with its source."""
    releases = json.loads((ROOT / "releases.json").read_text())
    version, release = [entry for entry in releases.items() if entry[1]["status"] == "published"][-1]
    source = WORK / "last-release" / release["commit"]
    if not source.exists():
        source.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run(["git", "worktree", "prune"], cwd=ROOT, check=True)
        subprocess.run(["git", "worktree", "add", "--detach", str(source), release["commit"]], cwd=ROOT, check=True)
    for folder in folders:
        if not list((source / "versions" / folder / "build/libs").glob(f"create-warp-and-weft-{version}+*.jar")):
            print(f"Building {folder} of version {version}", flush=True)
            subprocess.run(["./gradlew", f":{folder}:assemble", "--max-workers=2", "--console=plain", "-q"], cwd=source,
                           check=True)
    return source


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--accept-eula", action="store_true", help="you agree to https://aka.ms/MinecraftEULA")
    parser.add_argument("--only", action="append", metavar="FOLDER", help="only test this folder of versions/")
    parser.add_argument("--jobs", type=int, default=3, help="how many servers to run at the same time, with 2 GB each")
    options = parser.parse_args()
    if not options.accept_eula:
        parser.error("the servers need --accept-eula")

    combinations = []
    for folder in sorted(path.name for path in (ROOT / "versions").iterdir() if (path / "gradle.properties").exists()):
        if options.only and folder not in options.only:
            continue
        for loader in read_properties(ROOT / "versions" / folder / "gradle.properties")["release_loaders"].split(","):
            combinations.append(Combination(folder, loader, 25600 + len(combinations)))
    if not combinations:
        parser.error("there is no such folder in versions/")
    last_release = build_last_release(sorted({combination.folder for combination in combinations}))

    def run(combination):
        try:
            test(combination, last_release)
        except Exception as error:
            print(f"[{combination.name}] FAILED: {type(error).__name__}: {error}", flush=True)
            return combination.name
        return None

    with ThreadPoolExecutor(options.jobs) as pool:
        failed = [name for name in pool.map(run, combinations) if name]
    if failed:
        sys.exit(f"{len(failed)} of {len(combinations)} failed: {', '.join(failed)}")
    print(f"All {len(combinations)} combinations passed")


main()
