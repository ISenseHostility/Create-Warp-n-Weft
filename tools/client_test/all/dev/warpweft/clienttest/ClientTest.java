package dev.warpweft.clienttest;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import javax.imageio.ImageIO;

import dev.warpweft.ModContent;
import dev.warpweft.client.gui.LoomPanel;
import dev.warpweft.client.ponder.Scenes;
import dev.warpweft.cloth.ClothPlacement;
import dev.warpweft.cloth.WovenClothBlockEntity;
import dev.warpweft.loom.JacquardHeadBlock;
import dev.warpweft.loom.JacquardHeadBlockEntity;
import dev.warpweft.loom.Loom;
import dev.warpweft.loom.LoomMenu;
import dev.warpweft.loom.LoomStorage;
import dev.warpweft.loom.PowerLoomBlock;
import dev.warpweft.loom.PowerLoomBlockEntity;
import dev.warpweft.reader.CardReaderBlockEntity;
import dev.warpweft.reader.CardReading;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Plays the game by itself: it makes a world, builds a mill, uses every screen and takes screenshots. It runs in a thread
 * of its own, so it can simply wait. See run.sh.
 */
public final class ClientTest {

	/** On top of the grass of a flat world. */
	private static final int GROUND = -60;
	private static final BlockPos LOOM = new BlockPos(0, GROUND, 0);
	private static final BlockPos IDLE_LOOM = new BlockPos(20, GROUND, 0);
	private static final BlockPos WALL = new BlockPos(40, GROUND, 0);
	private static final BlockPos READER = new BlockPos(60, GROUND, 0);
	private static final long LIMIT_SECONDS = 180;

	/** Different in both directions, so a mirrored or upside down picture doesn't look right. Row 0 is the bottom. */
	private static final List<Integer> LETTER_F =
		List.of(0, 0, 0xC, 0xC, 0xC, 0xC, 0xC, 0xC, 0x1FC, 0x1FC, 0xC, 0xC, 0xFFC, 0xFFC, 0, 0);

	private static int checks;
	private static int failures;

	private ClientTest() {}

	public static void start() {
		Thread thread = new Thread(ClientTest::run, "Client test");
		thread.setDaemon(true);
		thread.start();
	}

	private static void run() {
		try {
			waitUntil("the title screen",
				() -> Minecraft.getInstance() != null && Game.screen() instanceof TitleScreen);
			pause(3000);
			enterWorld();
			testLoom();
			testCloth();
			testReader();
			testCardScreen();
			testLoomScreen();
			testClipboard();
			testItems();
			testPonder();
		} catch (Throwable e) {
			e.printStackTrace();
			report(false, "finish without a problem: " + e);
		}
		say(failures == 0 ? "all checks passed (" + checks + ")" : failures + " of " + checks + " checks failed");
		Minecraft.getInstance()
			.execute(Minecraft.getInstance()::stop);
	}

	// The parts of the test

	private static void enterWorld() {
		onClient(() -> {
			try {
				Game.createFlatWorld("client-test");
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
			return null;
		});
		waitUntil("the world", () -> Minecraft.getInstance().player != null && Game.screen() == null);
		// The rule has another name in newer versions.
		for (String command : List.of("gamerule doDaylightCycle false", "gamerule advance_time false", "time set noon",
			"item replace entity @a armor.head with create:goggles"))
			command(command);
		view(LOOM, 0.5, 1.2, 3.2, 180, 22);
	}

	private static void testLoom() {
		Weave cloth = new Weave(LETTER_F, Weave.solid(DyeColor.RED), Weave.solid(DyeColor.WHITE));
		onServer(level -> {
			buildLoom(level, LOOM);
			Loom loom = loom(level, LOOM);
			loom.setWholeWarp(DyeColor.RED);
			loom.setShuttle(DyeColor.WHITE);
			loom.storage.insertThread(spools(DyeColor.RED, 64));
			loom.storage.insertThread(spools(DyeColor.WHITE, 64));
			return null;
		});
		turn(16);
		waitUntil("rows on the loom", () -> seesLoom(LOOM) && clientLoom(LOOM).getRowsWoven() >= 6);
		check(onClient(() -> clientLoom(LOOM).getPlannedCloth()
			.equals(cloth)), "the player's game knows what the loom is weaving");
		view(LOOM, 0.5, 1.2, 3.2, 180, 22);
		picture("loom-front");
		view(LOOM, 3.4, 1, 0.5, 90, 15);
		picture("loom-side");
		view(LOOM, 0.5, 1.2, -2.2, 0, 22);
		picture("loom-back");
		view(LOOM, 0.5, 0, 2.6, 180, 25);
		check(onClient(() -> Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
			&& hit.getBlockPos()
				.equals(LOOM)), "the player looks at the loom with goggles on");
		check(onClient(() -> {
			List<Component> lines = new ArrayList<>();
			clientLoom(LOOM).addToGoggles(lines);
			return lines.size() == 2 && !lines.get(1)
				.getString()
				.contains("warpweft.");
		}), "the goggles have a text about the loom");
		picture("goggles");
		view(LOOM, 0.5, 0.2, 2.6, 180, 5);
		check(onClient(() -> Minecraft.getInstance().hitResult instanceof BlockHitResult hit && hit.getBlockPos()
			.equals(LOOM.above())), "the player looks at the head with goggles on");
		check(onClient(() -> {
			List<Component> lines = Game.goggleLines(LOOM.above());
			return lines.size() == 3 && lines.stream()
				.noneMatch(line -> line.getString()
					.contains("warpweft."));
		}), "the goggles have a text about the cards");
		picture("goggles-head");
		turn(256);
		waitUntil("a finished cloth", () -> onServer(level -> ItemData.getWeave(loom(level, LOOM).storage.getItem(LoomStorage.OUTPUT))
			.equals(cloth)));
		report(true, "the loom weaves the picture on the cards");
		// It has to last until its screen opens later.
		turn(16);
	}

	/** Puts a new motor next to the loom. */
	private static void turn(int speed) {
		command("setblock " + place(LOOM.west()) + " air");
		command("setblock " + place(LOOM.west()) + " create:creative_motor[facing=east]{ScrollValue:" + speed + "}");
	}

	private static void testCloth() {
		// Plain red cloth with nothing red around it, so a cloth that disappears shows in the color of the picture.
		Weave red = new Weave(Collections.nCopies(Weave.SIZE, CardChain.FULL_ROW), Weave.solid(DyeColor.RED),
			Weave.solid(DyeColor.RED));
		Weave letter = new Weave(LETTER_F, Weave.solid(DyeColor.YELLOW), Weave.solid(DyeColor.BLUE));
		onServer(level -> {
			for (int x = -4; x <= 4; x++)
				for (int y = 0; y <= 4; y++)
					level.setBlockAndUpdate(WALL.offset(x, y, -1), Blocks.STONE.defaultBlockState());
			for (int x = -1; x <= 1; x++)
				for (int y = 0; y <= 2; y++)
					hang(level, WALL.offset(x, y, 0), AttachFace.WALL, red);
			for (int x = 2; x <= 3; x++)
				for (int y = 1; y <= 2; y++)
					hang(level, WALL.offset(x, y, 0), AttachFace.WALL, letter);
			// A room with cloth on the floor and the ceiling
			BlockPos room = WALL.offset(0, 0, 12);
			for (int x = -2; x <= 2; x++)
				for (int z = -2; z <= 2; z++) {
					level.setBlockAndUpdate(room.offset(x, 4, z), Blocks.STONE.defaultBlockState());
					hang(level, room.offset(x, 0, z), AttachFace.FLOOR, x == 0 && z == 0 ? letter : red);
					hang(level, room.offset(x, 3, z), AttachFace.CEILING, x == 0 && z == 0 ? letter : red);
				}
			return null;
		});
		view(WALL, 0.5, 0, 3.5, 180, 0);
		checkRed(picture("cloth-wall-straight"), 0.45, 0.45, "cloth on a wall is there when you look at it straight on");
		view(WALL, 0.5, 0, 1.6, 180, 0);
		checkRed(picture("cloth-wall-close"), 0.4, 0.4, "cloth on a wall is there from close by");
		view(WALL, 4.5, 0.5, 5, 155, 5);
		picture("cloth-wall-corner");
		BlockPos room = WALL.offset(0, 0, 12);
		view(room, 0.5, 0.1, 2.4, 180, 89);
		checkRed(picture("cloth-floor"), 0.4, 0.5, "cloth on the floor is there");
		view(room, 0.5, 0.1, 2.4, 180, -89);
		checkRed(picture("cloth-ceiling"), 0.4, 0.5, "cloth on the ceiling is there");
		view(room, 0.5, 0.1, 5.5, 180, 10);
		picture("cloth-room");
		check(onClient(() -> Minecraft.getInstance().level.getBlockEntity(WALL.offset(2, 1, 0)) instanceof WovenClothBlockEntity cloth
			&& cloth.getWeave()
				.equals(letter)), "the player's game knows the pattern of a cloth");
	}

	private static void testReader() {
		CardChain cards = new CardChain(List.of(0x0000, 0x0F0F, 0xFFFF));
		onServer(level -> {
			level.setBlockAndUpdate(READER, ModContent.CARD_READER.get()
				.defaultBlockState()
				.setValue(PowerLoomBlock.HORIZONTAL_FACING, Direction.SOUTH));
			level.setBlockAndUpdate(READER.north(), Blocks.REDSTONE_LAMP.defaultBlockState());
			return null;
		});
		view(READER, 0.5, 0.2, 2.6, 180, 25);
		picture("reader-empty");
		hold(cards(cards));
		onClient(() -> use(READER));
		waitUntil("cards in the reader", () -> onServer(level -> reading(level).slot.getChain() != null));
		command("setblock " + place(READER.west()) + " create:creative_motor[facing=east]{ScrollValue:8}");
		for (int strength : List.of(8, 15)) {
			waitUntil("a signal of " + strength, () -> onClient(() -> clientReading().getSignal() == strength));
			report(true, "the player sees a signal of " + strength);
			waitUntil("light from the lamp", () -> onServer(level -> level.getBlockState(READER.north())
				.getValue(RedstoneLampBlock.LIT)));
			picture("reader-goggles-" + strength);
			check(onClient(() -> {
				List<Component> lines = Game.goggleLines(READER);
				return lines.size() >= 4 && lines.stream()
					.noneMatch(line -> line.getString()
						.contains("warpweft."));
			}), "the goggles have a text about the signal");
		}
		command("setblock " + place(READER.north()) + " air");
		// It stops halfway a card with both needles that went through and needles that didn't.
		waitUntil("the card with 8 holes", () -> onClient(() -> clientReading().getSignal() == 8
			&& clientReading().getProgress(0) > 0.1f));
		command("setblock " + place(READER.west()) + " create:shaft[axis=x]");
		view(READER, 0.5, 0.4, 2.4, 180, 25);
		picture("reader-front");
		view(READER, 2.8, 1.2, 2.2, 130, 38);
		picture("reader-corner");
		view(READER, 2.6, 0, 0.5, 90, 15);
		picture("reader-side");
		view(READER, 0.5, 0.6, -1.6, 0, 30);
		picture("reader-back");
		hold(ItemStack.EMPTY);
		onClient(() -> use(READER));
		waitUntil("the cards in the hand", () -> onServer(level -> ItemData.getCards(player(level).getMainHandItem())
			.equals(cards) && reading(level).slot.getChain() == null));
		report(true, "an empty hand takes the cards out of the reader");
	}

	private static CardReading reading(ServerLevel level) {
		return ((CardReaderBlockEntity) level.getBlockEntity(READER)).reading;
	}

	private static CardReading clientReading() {
		return ((CardReaderBlockEntity) Minecraft.getInstance().level.getBlockEntity(READER)).reading;
	}

	private static void testCardScreen() {
		view(LOOM, 0.5, 0, 6, 0, 0);
		hold(new ItemStack(ModContent.CARD_CHAIN.get()));
		Screen screen = openCards();
		int left = (screen.width - 284) / 2 + 26;
		int top = (screen.height - 206) / 2 + 22;
		// Drag over the first six columns of card 1, which is at the bottom, and then punch one hole in card 3.
		drag(left + 5, top + 155, left + 55, top + 155);
		click(left + 95, top + 135);
		picture("card-screen");
		close();
		waitForCards(new CardChain(List.of(0x3F, 0, 0x200, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
			"holes that are punched with the mouse end up in the cards");

		openCards();
		pressButton("warpweft.cards.mirror");
		pressButton("warpweft.cards.invert");
		for (int i = 0; i < 12; i++)
			pressButton("warpweft.cards.fewer");
		pressButton("warpweft.cards.more");
		picture("card-screen-short");
		pressButton("gui.done");
		waitForCards(new CardChain(List.of(0x03FF, 0xFFFF, 0xFFBF, 0xFFFF, 0)),
			"mirror, invert, remove and add change the cards");
		openCards();
		pressButton("warpweft.cards.clear");
		pressButton("gui.done");
		waitForCards(new CardChain(Collections.nCopies(5, 0)), "clear fills all holes");

		openCards();
		check(!hasButton("warpweft.cards.copy"), "there is nothing to copy with an empty offhand");
		close();
		onServer(level -> {
			player(level).setItemInHand(InteractionHand.OFF_HAND, cards(new CardChain(LETTER_F)));
			return null;
		});
		waitUntil("cards in the offhand", () -> !Minecraft.getInstance().player.getOffhandItem()
			.isEmpty());
		openCards();
		pressButton("warpweft.cards.copy");
		picture("card-screen-copy");
		pressButton("gui.done");
		waitForCards(new CardChain(LETTER_F), "the cards in the offhand can be copied");
		check(onServer(level -> ItemData.getCards(player(level).getOffhandItem())
			.equals(new CardChain(LETTER_F))), "the cards in the offhand stay the same");
		onServer(level -> {
			player(level).setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
			return null;
		});
	}

	private static void testLoomScreen() {
		onServer(level -> {
			buildLoom(level, IDLE_LOOM);
			return null;
		});
		view(IDLE_LOOM, 0.5, 0, 2.6, 180, 25);
		hold(spools(DyeColor.CYAN, 3));
		useLoom();
		waitUntil("thread in the loom",
			() -> onServer(level -> loom(level, IDLE_LOOM).countThread(DyeColor.CYAN) == 3 * Loom.LENGTHS_PER_SPOOL));
		report(true, "right-clicking with thread puts it in the loom");
		onServer(level -> {
			player(level).getInventory()
				.setItem(0, spools(DyeColor.RED, 2));
			player(level).getInventory()
				.setItem(1, spools(DyeColor.LIME, 2));
			return null;
		});
		hold(ItemStack.EMPTY, 8);
		useLoom();
		waitUntil("the loom's screen", () -> Minecraft.getInstance().player.containerMenu instanceof LoomMenu
			&& Game.screen() != null);
		pause(500);
		Screen screen = onClient(Game::screen);
		int left = (screen.width - LoomPanel.WIDTH) / 2;
		int top = (screen.height - LoomPanel.HEIGHT) / 2;
		int hotbar = onClient(() -> Minecraft.getInstance().player.containerMenu.slots.size() - 9);
		onClient(() -> {
			Game.clickSlot(hotbar);
			return null;
		});
		drag(left + 28 + 2 * 6 + 3, top + 22, left + 28 + 5 * 6 + 3, top + 22);
		waitForWarp("dragging a spool over warp threads changes them", 2, 5, DyeColor.RED, DyeColor.WHITE);
		// The shuttle is next to the first row, at the bottom
		click(left + 15, top + 30 + 96 - 6);
		waitUntil("a red shuttle", () -> onServer(level -> loom(level, IDLE_LOOM).getShuttle() == DyeColor.RED));
		report(true, "clicking the shuttle with a spool changes it");
		onClient(() -> {
			Game.clickSlot(hotbar);
			Game.clickSlot(hotbar + 1);
			Minecraft.getInstance().gameMode.handleInventoryButtonClick(Minecraft.getInstance().player.containerMenu.containerId,
				LoomMenu.BUTTON_WHOLE_WARP);
			return null;
		});
		waitForWarp("the whole warp changes at once", 0, 15, DyeColor.LIME, null);
		onClient(() -> {
			Game.clickSlot(hotbar + 1);
			return null;
		});
		picture("loom-screen");
		// Every color gets a slot, and the last one is where it looks to be.
		onServer(level -> {
			for (DyeColor color : DyeColor.values())
				if (loom(level, IDLE_LOOM).countThread(color) == 0)
					loom(level, IDLE_LOOM).storage.insertThread(spools(color, 1));
			return null;
		});
		waitUntil("all colors in the screen", () -> IntStream.range(0, LoomStorage.THREAD_SLOTS)
			.allMatch(slot -> Minecraft.getInstance().player.containerMenu.getSlot(slot)
				.hasItem()));
		report(true, "a loom has room for thread in all 16 colors");
		picture("loom-screen-colors");
		click(left + 134 + 3 * 18 + 8, top + 30 + 3 * 18 + 8);
		check(onClient(() -> !Minecraft.getInstance().player.containerMenu.getCarried()
			.isEmpty()), "the last slot can be clicked");
		click(left + 134 + 3 * 18 + 8, top + 30 + 3 * 18 + 8);
		close();

		// The one that is busy
		view(LOOM, 0.5, 0, 2.6, 180, 25);
		onClient(() -> use(LOOM));
		waitUntil("the other loom's screen", () -> Game.screen() != null);
		picture("loom-screen-weaving");
		close();
	}

	/** Copies the colors of the busy loom, which is red and white, to the other one. */
	private static void testClipboard() {
		command("item replace entity @a hotbar.0 with create:clipboard");
		onClient(() -> {
			Game.selectSlot(0);
			return null;
		});
		waitUntil("the clipboard in the hand", () -> Minecraft.getInstance().player.getMainHandItem()
			.toString()
			.contains("clipboard"));
		view(LOOM, 0.5, 0, 2.6, 180, 25);
		ItemStack empty = onServer(level -> player(level).getMainHandItem()
			.copy());
		onClient(() -> use(LOOM));
		waitUntil("colors on the clipboard",
			() -> onServer(level -> !ItemStack.matches(player(level).getMainHandItem(), empty)));
		pause(500);
		check(onClient(() -> Game.screen() == null), "copying the colors doesn't open the loom's screen");
		view(IDLE_LOOM, 0.5, 0, 2.6, 180, 25);
		picture("clipboard");
		onClient(() -> {
			Minecraft.getInstance().gameMode.startDestroyBlock(IDLE_LOOM, Direction.SOUTH);
			Minecraft.getInstance().gameMode.stopDestroyBlock();
			return null;
		});
		waitForWarp("a clipboard copies the warp of a loom to another one", 0, 15, DyeColor.RED, null);
		check(onServer(level -> loom(level, IDLE_LOOM).getShuttle() == DyeColor.WHITE), "a clipboard copies the shuttle");
		// The player's game hears about it a bit later than the server.
		waitUntil("the new colors in the player's game", () -> onClient(() -> seesLoom(IDLE_LOOM)
			&& clientLoom(IDLE_LOOM).getWarpSetup() == Weave.solid(DyeColor.RED)
			&& clientLoom(IDLE_LOOM).getShuttle() == DyeColor.WHITE));
		report(true, "the player sees the new colors");
	}

	private static void testItems() {
		command("gamemode survival @a");
		onServer(level -> {
			List<ItemStack> items = new ArrayList<>(List.of(new ItemStack(ModContent.POWER_LOOM.get()),
				new ItemStack(ModContent.JACQUARD_HEAD.get()), new ItemStack(ModContent.CARD_READER.get()),
				new ItemStack(ModContent.CARD_CHAIN.get()),
				ItemData.cloth(Weave.PLAIN),
				ItemData.cloth(new Weave(LETTER_F, Weave.solid(DyeColor.RED), Weave.solid(DyeColor.WHITE)))));
			for (DyeColor color : DyeColor.values())
				items.add(spools(color, 1));
			for (int slot = 0; slot < 36; slot++)
				player(level).getInventory()
					.setItem(slot, slot < items.size() ? items.get(slot) : ItemStack.EMPTY);
			return null;
		});
		view(LOOM, 0.5, 0, 6, 0, 0);
		onClient(() -> {
			Game.open(new InventoryScreen(Minecraft.getInstance().player));
			return null;
		});
		picture("items");
		close();
		picture("item-in-hand");
	}

	/** Plays every scene to the end, with pictures on the way. The looms in there weave by themselves. */
	private static void testPonder() {
		for (Scenes.Scene scene : Scenes.ALL) {
			for (String item : scene.items())
				check(onClient(() -> Game.hasPonderScenes(item)), "you can ponder about " + item);
			onClient(() -> {
				Game.openPonder(scene.items()
					.get(0));
				return null;
			});
			waitUntil("Ponder is open", () -> Game.screen() != null);
			check(onClient(() -> Game.ponderName()
				.equals(scene.name())), "the first scene of " + scene.items()
					.get(0) + " is " + scene.name());
			List<String> missing = onClient(() -> Game.ponderTexts()
				.stream()
				.map(text -> "warpweft.ponder." + scene.name() + "." + text)
				.filter(key -> Component.translatable(key)
					.getString()
					.equals(key))
				.toList());
			check(missing.isEmpty(), "the scene " + scene.name() + " has all its texts " + missing);
			int length = onClient(Game::ponderLength);
			int pictures = 6;
			for (int i = 1; i <= pictures; i++) {
				int time = length * i / pictures - 30;
				onClient(() -> {
					Game.seekPonder(time);
					return null;
				});
				picture("ponder-" + scene.name() + "-" + i);
			}
			BlockPos block = scene.name()
				.equals("woven_cloth") ? new BlockPos(3, 2, 2) : new BlockPos(2, 1, 2);
			check(onClient(() -> switch (scene.name()) {
				case "woven_cloth" -> Game.ponderBlock(block) instanceof WovenClothBlockEntity cloth && !cloth.getWeave()
					.equals(Weave.PLAIN);
				case "jacquard_head" -> Game.ponderBlock(block) instanceof PowerLoomBlockEntity loom
					&& loom.loom.getRowsWoven() == Weave.SIZE && loom.loom.getPlannedCloth()
						.rows()
						.contains(0x7FFE);
				case "card_reader" -> Game.ponderBlock(block) instanceof CardReaderBlockEntity reader
					&& reader.reading.getSignal() == 15 && reader.reading.getCard() == 3;
				// The funnel took the cloth out.
				default -> Game.ponderBlock(block) instanceof PowerLoomBlockEntity loom && loom.loom.countThread(DyeColor.BLACK) == 0
					&& loom.loom.getStatus() == Loom.Status.NEEDS_THREAD && loom.loom.storage.getItem(LoomStorage.OUTPUT)
						.isEmpty();
			}), "the scene " + scene.name() + " ends the way it should");
			close();
		}
	}

	// Helpers for the world

	/** A loom with a head and cards. It faces south, like in the other tests. */
	private static void buildLoom(ServerLevel level, BlockPos pos) {
		level.setBlockAndUpdate(pos, ModContent.POWER_LOOM.get()
			.defaultBlockState()
			.setValue(PowerLoomBlock.HORIZONTAL_FACING, Direction.SOUTH));
		level.setBlockAndUpdate(pos.above(), ModContent.JACQUARD_HEAD.get()
			.defaultBlockState()
			.setValue(JacquardHeadBlock.FACING, Direction.SOUTH));
		((JacquardHeadBlockEntity) level.getBlockEntity(pos.above())).setCards(cards(new CardChain(LETTER_F)));
	}

	private static void hang(ServerLevel level, BlockPos pos, AttachFace face, Weave weave) {
		level.setBlockAndUpdate(pos, ModContent.WOVEN_CLOTH.get()
			.defaultBlockState()
			.setValue(ClothPlacement.FACE, face)
			.setValue(ClothPlacement.FACING, Direction.SOUTH));
		((WovenClothBlockEntity) level.getBlockEntity(pos)).setWeave(weave);
	}

	private static ItemStack cards(CardChain cards) {
		ItemStack stack = new ItemStack(ModContent.CARD_CHAIN.get());
		ItemData.setCards(stack, cards);
		return stack;
	}

	private static ItemStack spools(DyeColor color, int count) {
		return new ItemStack(ModContent.THREAD_SPOOLS.get(color)
			.get(), count);
	}

	private static Loom loom(ServerLevel level, BlockPos pos) {
		return ((PowerLoomBlockEntity) level.getBlockEntity(pos)).loom;
	}

	/** The loom in the player's game, which gets it a bit later than the server. */
	private static boolean seesLoom(BlockPos pos) {
		return Minecraft.getInstance().level.getBlockEntity(pos) instanceof PowerLoomBlockEntity;
	}

	private static Loom clientLoom(BlockPos pos) {
		return ((PowerLoomBlockEntity) Minecraft.getInstance().level.getBlockEntity(pos)).loom;
	}

	private static String place(BlockPos pos) {
		return pos.getX() + " " + pos.getY() + " " + pos.getZ();
	}

	private static ServerPlayer player(ServerLevel level) {
		return level.players()
			.get(0);
	}

	private static void hold(ItemStack stack) {
		hold(stack, 0);
	}

	/** Puts this in the hotbar and in the player's hand. */
	private static void hold(ItemStack stack, int slot) {
		onServer(level -> {
			player(level).getInventory()
				.setItem(slot, stack);
			return null;
		});
		onClient(() -> {
			Game.selectSlot(slot);
			return null;
		});
		waitUntil("the item in the hand", () -> ItemStack.matches(Minecraft.getInstance().player.getMainHandItem(), stack));
		pause(300);
	}

	private static Object use(BlockPos pos) {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false));
	}

	private static void useLoom() {
		onClient(() -> use(IDLE_LOOM));
	}

	private static void command(String command) {
		onServer(level -> {
			level.getServer()
				.getCommands()
				.performPrefixedCommand(level.getServer()
					.createCommandSourceStack(), command);
			return null;
		});
	}

	/** Puts the player's feet there, compared to a block. A yaw of 180 looks north. */
	private static void view(BlockPos near, double x, double y, double z, int yaw, int pitch) {
		onClient(() -> {
			Minecraft.getInstance().player.getAbilities().flying = true;
			Minecraft.getInstance().player.onUpdateAbilities();
			return null;
		});
		// An animal in front of the camera would hide what the picture is about.
		command("kill @e[type=!minecraft:player]");
		command("tp @a " + (near.getX() + x) + " " + (near.getY() + y) + " " + (near.getZ() + z) + " " + yaw + " " + pitch);
		pause(2500);
	}

	// Helpers for the screens

	private static Screen openCards() {
		onClient(() -> Minecraft.getInstance().gameMode.useItem(Minecraft.getInstance().player, InteractionHand.MAIN_HAND));
		waitUntil("the card punch", () -> Game.screen() != null);
		pause(300);
		return onClient(Game::screen);
	}

	private static void waitForCards(CardChain expected, String what) {
		waitUntil(what, () -> onServer(level -> ItemData.getCards(player(level).getMainHandItem())
			.equals(expected)));
		report(true, what);
	}

	private static void waitForWarp(String what, int first, int last, DyeColor color, DyeColor others) {
		waitUntil(what, () -> onServer(level -> {
			for (int column = 0; column < Weave.SIZE; column++) {
				DyeColor expected = column >= first && column <= last ? color : others;
				if (Weave.color(loom(level, IDLE_LOOM).getWarpSetup(), column) != expected)
					return false;
			}
			return true;
		}));
		report(true, what);
	}

	private static void click(double x, double y) {
		onClient(() -> {
			Screen screen = Game.screen();
			Game.press(screen, x, y);
			if (Game.screen() == screen)
				Game.release(screen, x, y);
			return null;
		});
		pause(100);
	}

	private static void drag(double fromX, double fromY, double x, double y) {
		onClient(() -> {
			Game.press(Game.screen(), fromX, fromY);
			Game.drag(Game.screen(), fromX, fromY, x, y);
			Game.release(Game.screen(), x, y);
			return null;
		});
	}

	private static Optional<Button> findButton(String key) {
		String text = Component.translatable(key)
			.getString();
		return onClient(() -> Game.screen()
			.children()
			.stream()
			.filter(child -> child instanceof Button found && found.getMessage()
				.getString()
				.equals(text))
			.map(Button.class::cast)
			.findFirst());
	}

	private static boolean hasButton(String key) {
		return findButton(key).isPresent();
	}

	private static void pressButton(String key) {
		Button button = findButton(key).orElseThrow(() -> new IllegalStateException("There is no button " + key));
		click(button.getX() + button.getWidth() / 2.0, button.getY() + button.getHeight() / 2.0);
	}

	private static void close() {
		onClient(() -> {
			Game.screen()
				.onClose();
			return null;
		});
		waitUntil("the screen is closed", () -> Game.screen() == null);
		pause(300);
	}

	// Pictures

	/** Takes a picture of the whole window, the way a player sees it. */
	private static BufferedImage picture(String name) {
		pause(1000);
		File file = new File("../screenshots/" + name + ".png");
		try {
			Process process = new ProcessBuilder("ffmpeg", "-loglevel", "error", "-y", "-f", "x11grab", "-video_size", "1280x720",
				"-i", System.getenv("DISPLAY"), "-frames:v", "1", file.getPath()).inheritIO()
					.start();
			if (!process.waitFor(60, TimeUnit.SECONDS) || process.exitValue() != 0)
				throw new IllegalStateException("ffmpeg could not take the picture " + name);
			BufferedImage image = ImageIO.read(file);
			check(hasContent(image), "picture " + name + " is not empty");
			return image;
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static boolean hasContent(BufferedImage image) {
		int first = image.getRGB(0, 0);
		for (int x = 0; x < image.getWidth(); x += 16)
			for (int y = 0; y < image.getHeight(); y += 16)
				if (image.getRGB(x, y) != first)
					return true;
		return false;
	}

	/** Checks the color of a small square. The middle has the crosshair, so stay away from that. */
	private static void checkRed(BufferedImage image, double x, double y, String what) {
		long red = 0;
		long others = 0;
		for (int i = -8; i < 8; i++)
			for (int j = -8; j < 8; j++) {
				int rgb = image.getRGB((int) (image.getWidth() * x) + i, (int) (image.getHeight() * y) + j);
				red += rgb >> 16 & 0xFF;
				others += Math.max(rgb >> 8 & 0xFF, rgb & 0xFF);
			}
		check(red > 256 * 40 && red > others * 2, what);
	}

	// Waiting and reporting

	private interface ServerAction<T> {
		T run(ServerLevel level);
	}

	private static <T> T onClient(Supplier<T> action) {
		return Minecraft.getInstance()
			.submit(action)
			.join();
	}

	private static <T> T onServer(ServerAction<T> action) {
		IntegratedServer server = Objects.requireNonNull(Minecraft.getInstance()
			.getSingleplayerServer(), "There is no world");
		return server.submit(() -> action.run(server.overworld()))
			.join();
	}

	/** Runs the condition in the thread of the player's game, unless it goes to the server by itself. */
	private static void waitUntil(String what, Supplier<Boolean> condition) {
		long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(LIMIT_SECONDS);
		while (!condition.get()) {
			if (System.nanoTime() > end)
				throw new IllegalStateException("Waited too long for: " + what);
			pause(100);
		}
	}

	private static void pause(long milliseconds) {
		try {
			Thread.sleep(milliseconds);
		} catch (InterruptedException e) {
			throw new IllegalStateException(e);
		}
	}

	private static void check(boolean isRight, String what) {
		report(isRight, what);
	}

	private static void report(boolean isRight, String what) {
		checks++;
		if (!isRight)
			failures++;
		say((isRight ? "ok      " : "FAILED  ") + what);
	}

	private static void say(String text) {
		System.out.println("CLIENT TEST: " + text);
	}
}
