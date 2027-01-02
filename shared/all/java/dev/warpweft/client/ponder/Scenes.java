package dev.warpweft.client.ponder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import dev.warpweft.ModContent;
import dev.warpweft.cloth.WovenClothBlockEntity;
import dev.warpweft.loom.JacquardHeadBlockEntity;
import dev.warpweft.loom.LoomStorage;
import dev.warpweft.loom.PowerLoomBlockEntity;
import dev.warpweft.reader.CardReaderBlockEntity;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * What you see when you ponder about something from this mod. The blocks are in "assets/warpweft/ponder", which
 * make_resources.py writes, and the texts are in the language file. The looms in here really weave.
 */
public final class Scenes {

	/**
	 * @param name also of the file with its blocks, and in the language file
	 * @param items what you can ponder about to see this
	 */
	public record Scene(String name, Consumer<Stage> play, List<String> items) {}

	/** In the order in which you see them, if an item has more than one. */
	public static final List<Scene> ALL = List.of(new Scene("power_loom", Scenes::powerLoom, withSpools("power_loom")),
		new Scene("jacquard_head", Scenes::jacquardHead, List.of("jacquard_head", "card_chain", "power_loom")),
		new Scene("card_reader", Scenes::cardReader, List.of("card_reader", "card_chain")),
		new Scene("woven_cloth", Scenes::wovenCloth, List.of("woven_cloth")));

	/** A heart, with the bottom row first. */
	private static final List<Integer> HEART = List.of(0x0000, 0x0180, 0x03C0, 0x07E0, 0x0FF0, 0x1FF8, 0x3FFC, 0x7FFE,
		0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE, 0x3E7C, 0x1C38, 0x0000, 0x0000);

	/** The front of everything is the north side. */
	private static final BlockPos LOOM = new BlockPos(2, 1, 2);
	private static final BlockPos HEAD = LOOM.above();
	/** The end of the shaft next to the loom. */
	private static final BlockPos SHAFT_END = LOOM.east(2);
	private static final Vec3 LOOM_TOP = new Vec3(2.5, 1.95, 2.5);
	private static final Vec3 LOOM_FRONT = new Vec3(2.5, 1.5, 2);
	private static final Vec3 HEAD_TOP = new Vec3(2.5, 2.95, 2.5);

	private static final float SPEED = 64;
	/** One rotation for each row. */
	private static final int CLOTH_TICKS = Weave.SIZE * 60 * 20 / (int) SPEED;

	private static final float READER_SPEED = 20;
	private static final int CARD_TICKS = 60 * 20 / (int) READER_SPEED;

	private Scenes() {}

	private static List<String> withSpools(String item) {
		List<String> items = new ArrayList<>(List.of(item));
		for (DyeColor color : DyeColor.values())
			items.add(color.getName() + "_thread_spool");
		return items;
	}

	private static void powerLoom(Stage stage) {
		stage.start();
		stage.show(LOOM, LOOM, Direction.DOWN);
		stage.idle(10);
		stage.show(LOOM.east(), SHAFT_END, Direction.WEST);
		stage.idle(15);
		stage.turn(LOOM, SHAFT_END, SPEED);
		stage.say(LOOM_TOP, 80);

		// The warp gets wide stripes
		long stripes = Weave.solid(DyeColor.RED);
		for (int column = 0; column < Weave.SIZE; column++)
			if (column / 4 % 2 == 1)
				stripes = Weave.withColor(stripes, column, DyeColor.YELLOW);
		long warp = stripes;
		stage.showRightClick(LOOM_TOP, ItemStack.EMPTY, 40);
		stage.idle(10);
		stage.change(LOOM, PowerLoomBlockEntity.class, block -> {
			for (int column = 0; column < Weave.SIZE; column++)
				block.loom.setWarp(column, Weave.color(warp, column));
		});
		stage.say(LOOM_TOP, 90);

		stage.showRightClick(LOOM_TOP, spool(DyeColor.RED), 40);
		stage.idle(10);
		stage.change(LOOM, PowerLoomBlockEntity.class, block -> load(block, DyeColor.RED, DyeColor.YELLOW, DyeColor.BLACK));
		stage.say(LOOM_TOP, 90);
		stage.say(LOOM_FRONT, 90);
		stage.show(HEAD, HEAD, Direction.DOWN);
		stage.show(LOOM.north(), LOOM.north(), Direction.SOUTH);
		stage.say(HEAD_TOP, 90);
		// The cloth started before the last three texts.
		stage.idle(CLOTH_TICKS - 270 + 20);
		stage.change(LOOM, PowerLoomBlockEntity.class, block -> block.loom.storage.removeItem(LoomStorage.OUTPUT, 1));
		stage.dropFromFunnel(LOOM.north(), ItemData.cloth(new Weave(Collections.nCopies(Weave.SIZE, CardChain.FULL_ROW), warp,
			Weave.solid(DyeColor.BLACK))));
		stage.idle(30);
		stage.finish();
	}

	private static void jacquardHead(Stage stage) {
		ItemStack cards = new ItemStack(ModContent.CARD_CHAIN.get());
		ItemData.setCards(cards, new CardChain(HEART));
		stage.change(LOOM, PowerLoomBlockEntity.class, block -> {
			block.loom.setWholeWarp(DyeColor.RED);
			block.loom.setShuttle(DyeColor.WHITE);
			load(block, DyeColor.RED, DyeColor.WHITE);
			// Another cloth in the output keeps the finished one on the loom, where you can see it.
			block.loom.storage.setItem(LoomStorage.OUTPUT, ItemData.cloth(Weave.PLAIN));
		});
		stage.start();
		stage.show(LOOM, SHAFT_END, Direction.DOWN);
		stage.idle(15);
		stage.show(HEAD, HEAD, Direction.DOWN);
		stage.idle(15);
		stage.say(HEAD_TOP, 80);
		stage.say(HEAD_TOP, 90);

		stage.showRightClick(HEAD_TOP, cards, 40);
		stage.idle(10);
		stage.change(HEAD, JacquardHeadBlockEntity.class, block -> block.setCards(cards.copy()));
		stage.say(HEAD_TOP, 70);
		stage.turn(LOOM, SHAFT_END, SPEED);
		stage.say(LOOM_FRONT, 110);
		stage.say(HEAD_TOP, 90);
		stage.idle(CLOTH_TICKS - 200 + 50);
		stage.finish();
	}

	private static void cardReader(Stage stage) {
		// In the same place as the loom in the other scenes, with redstone and a Nixie Tube in front of it.
		BlockPos reader = LOOM;
		BlockPos wire = reader.north();
		BlockPos tube = wire.west();
		BlockPos hopper = reader.above();
		ItemStack cards = new ItemStack(ModContent.CARD_CHAIN.get());
		ItemData.setCards(cards, new CardChain(List.of(0, 0x001F, 0x03FF, 0x7FFF)));
		stage.start();
		stage.show(reader, reader, Direction.DOWN);
		stage.idle(10);
		stage.show(reader.east(), SHAFT_END, Direction.WEST);
		stage.idle(15);
		stage.say(LOOM_TOP, 90);

		stage.showRightClick(LOOM_TOP, cards, 40);
		stage.idle(10);
		stage.change(reader, CardReaderBlockEntity.class, block -> block.reading.slot.setItem(0, cards.copy()));
		stage.say(LOOM_TOP, 70);
		stage.show(wire, tube, Direction.DOWN);
		stage.idle(15);

		stage.turn(reader, SHAFT_END, READER_SPEED);
		stage.startSaying(LOOM_FRONT, 3 * CARD_TICKS + 30);
		for (int signal : List.of(5, 10, 15)) {
			stage.idle(CARD_TICKS);
			stage.showSignal(wire, tube, signal);
		}
		stage.idle(30);
		stage.startSaying(LOOM_FRONT, 2 * CARD_TICKS);
		stage.idle(CARD_TICKS - 30);
		stage.showSignal(wire, tube, 0);
		stage.idle(CARD_TICKS);
		stage.showSignal(wire, tube, 5);
		stage.idle(30);

		stage.show(hopper, hopper, Direction.DOWN);
		stage.startSaying(HEAD_TOP, 2 * CARD_TICKS);
		stage.idle(CARD_TICKS - 30);
		stage.showSignal(wire, tube, 10);
		stage.idle(CARD_TICKS);
		stage.showSignal(wire, tube, 15);
		stage.idle(40);
		stage.finish();
	}

	private static void wovenCloth(Stage stage) {
		// As seen by someone in front of the wall, the left side is in the east.
		BlockPos bottomLeft = new BlockPos(3, 1, 2);
		for (int x = 0; x < 2; x++)
			for (int y = 0; y < 2; y++) {
				Weave piece = quarterOfHeart(x, y);
				stage.change(bottomLeft.west(x)
					.above(y), WovenClothBlockEntity.class, block -> block.setWeave(piece));
			}
		BlockPos carpet = new BlockPos(1, 1, 0);
		Weave stripes = new Weave(Collections.nCopies(Weave.SIZE, 0x3C3C), Weave.solid(DyeColor.CYAN),
			Weave.solid(DyeColor.WHITE));
		for (int x = 0; x < 3; x++)
			stage.change(carpet.east(x), WovenClothBlockEntity.class, block -> block.setWeave(stripes));

		stage.start();
		stage.show(new BlockPos(1, 1, 3), new BlockPos(4, 3, 3), Direction.DOWN);
		stage.idle(15);
		stage.show(bottomLeft, bottomLeft, Direction.SOUTH);
		stage.idle(10);
		stage.show(carpet, carpet.east(2), Direction.DOWN);
		stage.idle(15);
		stage.say(new Vec3(3.5, 1.5, 2.9), 80);
		for (BlockPos pos : List.of(bottomLeft.west(), bottomLeft.above(), bottomLeft.west()
			.above())) {
			stage.show(pos, pos, Direction.SOUTH);
			stage.idle(8);
		}
		stage.idle(10);
		stage.say(new Vec3(3, 2, 2.9), 90);
		stage.say(new Vec3(3, 2, 2.9), 80);
		stage.finish();
	}

	/** Every stitch of the heart becomes four, so the picture needs four cloths. */
	private static Weave quarterOfHeart(int x, int y) {
		List<Integer> rows = new ArrayList<>();
		for (int row = 0; row < Weave.SIZE; row++) {
			int large = HEART.get((y * Weave.SIZE + row) / 2);
			int holes = 0;
			for (int column = 0; column < Weave.SIZE; column++)
				holes |= (large >> (x * Weave.SIZE + column) / 2 & 1) << column;
			rows.add(holes);
		}
		return new Weave(rows, Weave.solid(DyeColor.RED), Weave.solid(DyeColor.WHITE));
	}

	private static ItemStack spool(DyeColor color) {
		return new ItemStack(ModContent.THREAD_SPOOLS.get(color)
			.get());
	}

	private static void load(PowerLoomBlockEntity block, DyeColor... colors) {
		for (DyeColor color : colors)
			block.loom.storage.insertThread(spool(color));
	}
}
