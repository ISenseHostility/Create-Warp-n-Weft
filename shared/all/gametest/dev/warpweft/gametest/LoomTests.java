package dev.warpweft.gametest;

import static dev.warpweft.gametest.TestRoom.check;
import static dev.warpweft.gametest.TestRoom.checkEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import dev.warpweft.ModContent;
import dev.warpweft.card.CardEditor;
import dev.warpweft.card.PunchedCards;
import dev.warpweft.cloth.ClothPlacement;
import dev.warpweft.cloth.WovenClothBlockEntity;
import dev.warpweft.loom.HeadTooltip;
import dev.warpweft.loom.JacquardHeadBlock;
import dev.warpweft.loom.JacquardHeadBlockEntity;
import dev.warpweft.loom.Loom;
import dev.warpweft.loom.Loom.Status;
import dev.warpweft.loom.LoomStorage;
import dev.warpweft.loom.PowerLoomBlock;
import dev.warpweft.loom.PowerLoomBlockEntity;
import dev.warpweft.loom.ThreadSpoolItem;
import dev.warpweft.reader.CardReaderBlockEntity;
import dev.warpweft.reader.CardReading;
import dev.warpweft.reader.ReaderTooltip;
import dev.warpweft.save.SaveReader;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Run these with {@code gradlew runGameTests}. Every version runs the same tests. {@link VersionedTests} and
 * {@link Machines} have what is written differently.
 */
public final class LoomTests {

	private static final BlockPos LOOM = new BlockPos(3, 2, 3);
	/** On the left of the loom, as seen from the front. */
	private static final BlockPos MOTOR = LOOM.west();
	/** 16 rows with one rotation each, at 256 RPM. */
	private static final int CLOTH_TICKS = 16 * 60 * 20 / 256;

	private LoomTests() {}

	// Weaving

	@RoomTest(maxTicks = 140)
	public static void weavesThePunchedPicture(TestRoom room) {
		Loom loom = build(room, 256, Patterns.LETTER_F);
		loom.setWarp(3, DyeColor.LIME);
		loom.setShuttle(DyeColor.RED);
		load(loom, DyeColor.WHITE, 1);
		load(loom, DyeColor.LIME, 1);
		load(loom, DyeColor.RED, 1);
		int before = countThread(loom);
		room.succeedWhen(() -> {
			Weave cloth = finishedCloth(loom);
			checkEquals(cloth.rows(), Patterns.LETTER_F.cards(), "rows");
			// Around the top left corner of the letter. Rows count from the bottom, and columns from the left.
			checkEquals(cloth.colorAt(2, 13), DyeColor.WHITE, "warp in the letter");
			checkEquals(cloth.colorAt(3, 13), DyeColor.LIME, "lime warp in the letter");
			checkEquals(cloth.colorAt(1, 13), DyeColor.RED, "color left of the letter");
			checkEquals(cloth.colorAt(13, 13), DyeColor.RED, "color right of the letter");
			checkEquals(cloth.colorAt(2, 0), DyeColor.RED, "color below the letter");
			checkEquals(before - countThread(loom), 2 * Weave.SIZE, "lengths of thread used");
		});
	}

	@RoomTest(maxTicks = 200)
	public static void oneRowPerRotation(TestRoom room) {
		Loom loom = build(room, 128, Patterns.LETTER_F);
		load(loom, DyeColor.WHITE, 1);
		load(loom, DyeColor.BLACK, 1);
		int[] ticks = new int[1];
		room.helper()
			.onEachTick(() -> {
				if (loom.getRowsWoven() > 0 || loom.getProgress(0) > 0)
					ticks[0]++;
			});
		room.succeedWhen(() -> {
			finishedCloth(loom);
			check(Math.abs(ticks[0] - 2 * CLOTH_TICKS) <= 2, "16 rotations at 128 RPM took " + ticks[0] + " ticks");
		});
	}

	@RoomTest(maxTicks = 140)
	public static void weavesStripesWithoutAHead(TestRoom room) {
		Loom loom = build(room, 256, null);
		load(loom, DyeColor.WHITE, 1);
		load(loom, DyeColor.BLACK, 1);
		room.succeedWhen(() -> checkEquals(finishedCloth(loom).rows(),
			Collections.nCopies(Weave.SIZE, CardChain.FULL_ROW), "rows"));
	}

	@RoomTest(maxTicks = 260)
	public static void shortChainsRepeatAndEqualClothsStack(TestRoom room) {
		Loom loom = build(room, 256, new CardChain(List.of(1, 2, 4)));
		load(loom, DyeColor.WHITE, 2);
		load(loom, DyeColor.BLACK, 2);
		List<Integer> expected = new ArrayList<>();
		for (int row = 0; row < Weave.SIZE; row++)
			expected.add(1 << row % 3);
		room.succeedWhen(() -> {
			checkEquals(finishedCloth(loom).rows(), expected, "rows");
			checkEquals(loom.storage.getItem(LoomStorage.OUTPUT)
				.getCount(), 2, "cloths in one stack");
			checkEquals(countThread(loom), 0, "thread that is left");
		});
	}

	@RoomTest(maxTicks = 200)
	public static void everyWarpThreadCanHaveItsOwnColor(TestRoom room) {
		Loom loom = build(room, 256, Patterns.LETTER_F);
		for (DyeColor color : DyeColor.values()) {
			loom.setWarp(color.getId(), color);
			load(loom, color, 1);
		}
		// One spool is a length short, because the black thread is also in the warp.
		load(loom, DyeColor.BLACK, 1);
		room.succeedWhen(() -> {
			Weave cloth = finishedCloth(loom);
			for (DyeColor color : DyeColor.values())
				checkEquals(Weave.color(cloth.warp(), color.getId()), color, "warp thread " + color.getId());
			checkEquals(cloth.rows(), Patterns.LETTER_F.cards(), "rows");
		});
	}

	@RoomTest(maxTicks = 260)
	public static void waitsForThreadAndGoesOn(TestRoom room) {
		Loom loom = build(room, 256, Patterns.HEART);
		load(loom, DyeColor.WHITE, 1);
		room.after(20, () -> {
			checkEquals(loom.getStatus(), Status.NEEDS_THREAD, "status without black thread");
			checkEquals(loom.getMissingThread(), DyeColor.BLACK, "missing thread");
			checkEquals(countThread(loom), 16, "thread before the cloth can start");
			load(loom, DyeColor.BLACK, 1);
		});
		// Halfway, someone wants a color that the loom doesn't have.
		room.after(60, () -> {
			check(loom.getRowsWoven() > 2 && loom.getRowsWoven() < 14, "Not halfway, but at row " + loom.getRowsWoven());
			loom.setShuttle(DyeColor.RED);
		});
		int[] stoppedAt = new int[1];
		room.after(80, () -> {
			checkEquals(loom.getMissingThread(), DyeColor.RED, "missing thread");
			stoppedAt[0] = loom.getRowsWoven();
			load(loom, DyeColor.RED, 1);
		});
		room.after(160, () -> {
			Weave cloth = finishedCloth(loom);
			checkEquals(cloth.rows(), Patterns.HEART.cards(), "rows");
			for (int row = 0; row < Weave.SIZE; row++)
				checkEquals(Weave.color(cloth.weft(), row), row < stoppedAt[0] ? DyeColor.BLACK : DyeColor.RED,
					"shuttle in row " + row);
			room.succeed();
		});
	}

	@RoomTest(maxTicks = 320)
	public static void keepsTheClothWhileTheOutputIsFull(TestRoom room) {
		Loom loom = build(room, 256, Patterns.HEART);
		load(loom, DyeColor.WHITE, 3);
		load(loom, DyeColor.BLACK, 2);
		load(loom, DyeColor.RED, 1);
		room.after(CLOTH_TICKS + 15, () -> loom.setShuttle(DyeColor.RED));
		room.after(200, () -> {
			checkEquals(loom.getStatus(), Status.OUTPUT_FULL, "status with another cloth in the output");
			checkEquals(loom.getRowsWoven(), Weave.SIZE, "rows on the loom");
			checkEquals(loom.storage.removeItem(LoomStorage.OUTPUT, 64)
				.getCount(), 1, "cloths in the output");
		});
		room.after(210, () -> {
			finishedCloth(loom);
			room.succeed();
		});
	}

	@RoomTest(maxTicks = 140)
	public static void remembersAHalfFinishedCloth(TestRoom room) {
		Loom loom = build(room, 256, Patterns.HEART);
		load(loom, DyeColor.WHITE, 2);
		load(loom, DyeColor.BLACK, 2);
		room.after(40, () -> {
			check(loom.getRowsWoven() > 2, "The loom didn't start");
			Loom loaded = ((PowerLoomBlockEntity) VersionedTests
				.saveAndLoad(room.blockEntity(LOOM, PowerLoomBlockEntity.class))).loom;
			checkEquals(loaded.getRowsWoven(), loom.getRowsWoven(), "rows after loading");
			checkEquals(loaded.getPlannedCloth(), loom.getPlannedCloth(), "cloth after loading");
			checkEquals(countThread(loaded), countThread(loom), "thread after loading");
			checkEquals(loaded.getProgress(0), loom.getProgress(0), "progress after loading");
			room.succeed();
		});
	}

	@RoomTest
	public static void loomsFromTheFirstVersionKeepWhatIsInside(TestRoom room) {
		// 0.1.0 had 9 slots for thread, and the cloth came right after them.
		List<ItemStack> saved = new ArrayList<>();
		for (int slot = 0; slot < 9; slot++)
			saved.add(spools(DyeColor.byId(slot), slot + 1));
		Weave weave = new Weave(Patterns.HEART.cards(), Weave.solid(DyeColor.RED), Weave.solid(DyeColor.PINK));
		saved.add(ItemData.cloth(weave));
		Loom loom = build(room, 0, null);
		loom.load(new SaveReader() {
			@Override
			@SuppressWarnings("unchecked")
			public <T> T get(String name, Codec<T> codec, T fallback) {
				return name.equals("Items") ? (T) saved : fallback;
			}
		});
		for (int slot = 0; slot < 9; slot++)
			checkEquals(loom.countThread(DyeColor.byId(slot)), (slot + 1) * Loom.LENGTHS_PER_SPOOL, "thread " + slot);
		checkEquals(finishedCloth(loom), weave, "cloth in the output");
		room.succeed();
	}

	// Moving items in and out

	@RoomTest
	public static void oneColorLeavesRoomForTheOthers(TestRoom room) {
		Loom loom = build(room, 0, null);
		BlockPos behind = LOOM.north();
		Machines.placeFunnel(room, behind, Direction.NORTH, false);
		room.after(2, () -> {
			for (int i = 0; i < LoomStorage.THREAD_SLOTS; i++)
				Machines.putInFunnel(room, behind, spools(DyeColor.WHITE, 64));
			checkEquals(loom.countThread(DyeColor.WHITE), 64 * Loom.LENGTHS_PER_SPOOL, "white thread from the funnel");
			for (DyeColor color : DyeColor.values())
				if (color != DyeColor.WHITE)
					check(Machines.putInFunnel(room, behind, spools(color, 1))
						.isEmpty(), "There is no room for " + color.getName() + " thread");

			// The same for a belt, with an empty loom
			loom.storage.clearContent();
			for (int i = 0; i < 2; i++)
				Machines.putInFromBelt(room, LOOM, spools(DyeColor.WHITE, 64), Direction.SOUTH);
			checkEquals(loom.countThread(DyeColor.WHITE), 64 * Loom.LENGTHS_PER_SPOOL, "white thread from the belt");
			check(Machines.putInFromBelt(room, LOOM, spools(DyeColor.BLACK, 1), Direction.SOUTH)
				.isEmpty(), "There is no room for black thread from the belt");
			room.succeed();
		});
	}

	@RoomTest(maxTicks = 200)
	public static void hoppersBringThreadAndTakeCloth(TestRoom room) {
		build(room, 256, null);
		BlockPos behind = LOOM.north();
		room.setBlock(behind, Blocks.HOPPER.defaultBlockState()
			.setValue(HopperBlock.FACING, Direction.SOUTH));
		room.setBlock(LOOM.below(), Blocks.HOPPER);
		HopperBlockEntity from = room.blockEntity(behind, HopperBlockEntity.class);
		from.setItem(0, new ItemStack(Items.STRING, 3));
		from.setItem(1, spools(DyeColor.WHITE, 2));
		from.setItem(2, spools(DyeColor.BLACK, 1));
		HopperBlockEntity to = room.blockEntity(LOOM.below(), HopperBlockEntity.class);
		room.succeedWhen(() -> {
			check(isCloth(to.getItem(0)), "There is no cloth in the hopper below");
			check(to.getItem(1)
				.isEmpty(), "The hopper below took thread");
			checkEquals(from.getItem(0)
				.getCount(), 3, "string that is left in the hopper");
		});
	}

	@RoomTest(maxTicks = 200)
	public static void funnelsBringThreadAndTakeCloth(TestRoom room) {
		Loom loom = build(room, 256, null);
		BlockPos behind = LOOM.north();
		Machines.placeFunnel(room, behind, Direction.NORTH, false);
		// A new funnel first has to look at what it is on.
		room.after(2, () -> {
			check(Machines.putInFunnel(room, behind, new ItemStack(Items.STRING))
				.getCount() == 1, "The loom took string");
			check(Machines.putInFunnel(room, behind, spools(DyeColor.WHITE, 1))
				.isEmpty(), "The loom didn't take white thread");
			check(Machines.putInFunnel(room, behind, spools(DyeColor.BLACK, 1))
				.isEmpty(), "The loom didn't take black thread");
			checkEquals(countThread(loom), 32, "thread from the funnel");
			Machines.placeFunnel(room, LOOM.south(), Direction.SOUTH, true);
		});
		room.succeedWhen(() -> check(room.droppedItems(LOOM.south(2))
			.stream()
			.anyMatch(LoomTests::isCloth), "The funnel didn't take the cloth"));
	}

	// Players

	@RoomTest
	public static void playersLoadThreadAndTurnTheLoom(TestRoom room) {
		Loom loom = build(room, 0, null);
		Player player = room.makePlayer(180, spools(DyeColor.CYAN, 5));
		VersionedTests.use(room.helper(), player, LOOM, Direction.SOUTH);
		checkEquals(loom.countThread(DyeColor.CYAN), 5 * Loom.LENGTHS_PER_SPOOL, "cyan thread");
		check(player.getMainHandItem()
			.isEmpty(), "The player still has the spools");

		player.setItemInHand(InteractionHand.MAIN_HAND, Machines.wrench());
		VersionedTests.use(room.helper(), player, LOOM, Direction.UP);
		check(room.getBlock(LOOM)
			.getValue(PowerLoomBlock.HORIZONTAL_FACING)
			.getAxis() == Direction.Axis.X, "The wrench didn't turn the loom");
		room.succeed();
	}

	@RoomTest
	public static void playersSwapCards(TestRoom room) {
		build(room, 0, Patterns.HEART);
		BlockPos head = LOOM.above();
		Player player = room.makePlayer(180, cards(Patterns.LETTER_F));
		VersionedTests.use(room.helper(), player, head, Direction.SOUTH);
		checkEquals(room.blockEntity(head, JacquardHeadBlockEntity.class)
			.getChain(), Patterns.LETTER_F, "cards in the head");
		checkEquals(ItemData.getCards(player.getMainHandItem()), Patterns.HEART, "cards that came out");

		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		VersionedTests.use(room.helper(), player, head, Direction.SOUTH);
		checkEquals(room.blockEntity(head, JacquardHeadBlockEntity.class)
			.getChain(), null, "cards in the head after taking them out");
		checkEquals(ItemData.getCards(player.getMainHandItem()), Patterns.LETTER_F, "cards in the hand");
		room.succeed();
	}

	@RoomTest
	public static void punchingOnlyChangesCardsInTheHand(TestRoom room) {
		Player player = room.makePlayer(0, new ItemStack(Items.PAPER));
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModContent.CARD_CHAIN.get()));
		new PunchedCards(false, Patterns.HEART).apply(player);
		checkEquals(ItemData.getCards(player.getMainHandItem()), CardChain.BLANK, "cards on the paper");
		new PunchedCards(true, Patterns.HEART).apply(player);
		checkEquals(ItemData.getCards(player.getOffhandItem()), Patterns.HEART, "punched cards");

		// A changed game could send a card that is too wide, too many cards, or none at all.
		for (List<Integer> wrong : List.of(List.of(1 << CardChain.COLUMNS),
			Collections.nCopies(CardChain.MAX_CARDS + 1, 0), List.<Integer>of())) {
			JsonElement message = Codec.INT.listOf()
				.encodeStart(JsonOps.INSTANCE, wrong)
				.result()
				.orElseThrow();
			check(CardChain.CODEC.parse(JsonOps.INSTANCE, message)
				.result()
				.isEmpty(), "These cards should be refused: " + wrong);
		}
		room.succeed();
	}

	@RoomTest
	public static void cardsInTheOtherHandCanBeCopied(TestRoom room) {
		Player player = room.makePlayer(0, new ItemStack(ModContent.CARD_CHAIN.get()));
		checkEquals(CardEditor.inOtherHand(player, InteractionHand.MAIN_HAND), null, "cards in an empty hand");
		player.setItemInHand(InteractionHand.OFF_HAND, cards(Patterns.LETTER_F));
		checkEquals(CardEditor.inOtherHand(player, InteractionHand.MAIN_HAND), Patterns.LETTER_F, "cards to copy");
		checkEquals(CardEditor.inOtherHand(player, InteractionHand.OFF_HAND), CardChain.BLANK, "cards in the main hand");
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.PAPER));
		checkEquals(CardEditor.inOtherHand(player, InteractionHand.MAIN_HAND), null, "cards on paper");
		room.succeed();
	}

	@RoomTest(maxTicks = 140)
	public static void gogglesShowWhichCardIsNext(TestRoom room) {
		Loom loom = build(room, 256, new CardChain(List.of(1, 2, 4)));
		JacquardHeadBlockEntity head = room.blockEntity(LOOM.above(), JacquardHeadBlockEntity.class);
		checkEquals(headTooltip(head).get("warpweft.head.card"), List.of(1, 3), "card before the first row");
		head.setCards(ItemStack.EMPTY);
		check(headTooltip(head).containsKey("warpweft.head.no_cards"), "The goggles don't say that there are no cards");
		head.setCards(cards(new CardChain(List.of(1, 2, 4))));
		load(loom, DyeColor.WHITE, 1);
		load(loom, DyeColor.BLACK, 1);
		room.succeedWhen(() -> {
			check(loom.getRowsWoven() >= 4, "The loom is at row " + loom.getRowsWoven());
			checkEquals(headTooltip(head).get("warpweft.head.card"), List.of(loom.getRowsWoven() % 16 % 3 + 1, 3),
				"card after row " + loom.getRowsWoven());
			room.setBlock(LOOM, Blocks.AIR);
			check(headTooltip(head).containsKey("warpweft.head.no_loom"), "The goggles don't say that there is no loom");
		});
	}

	/** The texts in the goggles, and what is filled in. */
	private static Map<String, List<Object>> headTooltip(JacquardHeadBlockEntity head) {
		List<Component> lines = new ArrayList<>();
		HeadTooltip.add(lines, head);
		return texts(lines);
	}

	private static Map<String, List<Object>> texts(List<Component> lines) {
		Map<String, List<Object>> texts = new HashMap<>();
		for (Component line : lines)
			for (Component part : line.getSiblings())
				if (part.getContents() instanceof TranslatableContents text)
					texts.put(text.getKey(), List.of(text.getArgs()));
		return texts;
	}

	// The Card Reader

	/** No holes, a few, almost all, and all of them. Redstone goes up to 15. */
	private static final CardChain SIGNALS = new CardChain(List.of(0, 0x0070, 0x7FFE, 0xFFFF));
	private static final List<Integer> SIGNAL_STRENGTHS = List.of(0, 3, 14, 15);

	@RoomTest(maxTicks = 300)
	public static void holesBecomeRedstone(TestRoom room) {
		CardReading reading = buildReader(room, 64, SIGNALS);
		BlockPos wire = LOOM.south();
		room.setBlock(wire.below(), Blocks.STONE);
		room.setBlock(wire, Blocks.REDSTONE_WIRE);
		room.setBlock(LOOM.north(), Blocks.REDSTONE_LAMP);
		room.setBlock(LOOM.above(), Blocks.HOPPER);
		List<Integer> seen = new ArrayList<>();
		room.helper()
			.onEachTick(() -> {
				int power = room.getBlock(wire)
					.getValue(BlockStateProperties.POWER);
				if (seen.isEmpty() || seen.get(seen.size() - 1) != power)
					seen.add(power);
				for (Direction side : Direction.values())
					checkEquals(signal(room, side), side.getAxis() == Direction.Axis.Z ? reading.getSignal() : 0,
						"signal on side " + side);
				// The redstone in front powers the reader, and that may not go on to what brings the cards.
				check(room.getBlock(LOOM.above())
					.getValue(HopperBlock.ENABLED), "The signal switched off the hopper on top");
			});
		room.succeedWhen(() -> {
			check(seen.size() > 2 * SIGNAL_STRENGTHS.size(), "The redstone only saw " + seen);
			for (int i = 0; i < seen.size(); i++)
				checkEquals(seen.get(i), SIGNAL_STRENGTHS.get(i % SIGNAL_STRENGTHS.size()), "signal " + i + " of " + seen);
			check(room.getBlock(LOOM.north())
				.getValue(RedstoneLampBlock.LIT), "The lamp behind it is off");
		});
	}

	@RoomTest(maxTicks = 300)
	public static void oneCardPerRotation(TestRoom room) {
		CardReading reading = buildReader(room, 128, SIGNALS);
		int[] ticks = new int[1];
		boolean[] isLast = new boolean[1];
		boolean[] isAround = new boolean[1];
		room.helper()
			.onEachTick(() -> {
				isLast[0] |= reading.getCard() == 3;
				isAround[0] |= isLast[0] && reading.getCard() == 0;
				if (!isAround[0] && (reading.getCard() > 0 || reading.getProgress(0) > 0))
					ticks[0]++;
			});
		room.succeedWhen(() -> {
			check(isAround[0], "The reader is at card " + reading.getCard());
			// 4 rotations at 128 RPM
			check(Math.abs(ticks[0] - 37) <= 3, "4 rotations at 128 RPM took " + ticks[0] + " ticks");
		});
	}

	@RoomTest
	public static void playersSwapCardsInTheReader(TestRoom room) {
		CardReading reading = buildReader(room, 0, null);
		Player player = room.makePlayer(180, cards(new CardChain(List.of(0x1F, 0))));
		VersionedTests.use(room.helper(), player, LOOM, Direction.SOUTH);
		check(player.getMainHandItem()
			.isEmpty(), "The player still has the cards");
		room.after(3, () -> {
			checkEquals(signal(room, Direction.SOUTH), 5, "signal of the first card, while the shaft stands still");
			player.setItemInHand(InteractionHand.MAIN_HAND, cards(Patterns.HEART));
			VersionedTests.use(room.helper(), player, LOOM, Direction.SOUTH);
			checkEquals(ItemData.getCards(player.getMainHandItem()), new CardChain(List.of(0x1F, 0)), "cards that came out");
			checkEquals(reading.slot.getChain(), Patterns.HEART, "cards in the reader");
			player.setItemInHand(InteractionHand.MAIN_HAND, cards(new CardChain(List.of(0x1F))));
			VersionedTests.use(room.helper(), player, LOOM, Direction.SOUTH);
		});
		room.after(6, () -> {
			player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			VersionedTests.use(room.helper(), player, LOOM, Direction.SOUTH);
			checkEquals(ItemData.getCards(player.getMainHandItem()), new CardChain(List.of(0x1F)), "cards in the hand");
		});
		room.after(9, () -> {
			checkEquals(signal(room, Direction.SOUTH), 0, "signal without cards");
			room.succeed();
		});
	}

	@RoomTest(maxTicks = 400)
	public static void hoppersBringOneChainAfterAnother(TestRoom room) {
		CardReading reading = buildReader(room, 64, null);
		room.setBlock(LOOM.above(), Blocks.HOPPER);
		room.setBlock(LOOM.below(), Blocks.HOPPER);
		HopperBlockEntity from = room.blockEntity(LOOM.above(), HopperBlockEntity.class);
		HopperBlockEntity to = room.blockEntity(LOOM.below(), HopperBlockEntity.class);
		CardChain first = new CardChain(List.of(0x1, 0x3, 0x7));
		CardChain second = new CardChain(List.of(0xF, 0x1F));
		from.setItem(0, new ItemStack(Items.PAPER));
		from.setItem(1, cards(first));
		from.setItem(2, cards(second));
		Set<Integer> ofFirst = new HashSet<>();
		Set<Integer> ofSecond = new HashSet<>();
		room.helper()
			.onEachTick(() -> {
				if (first.equals(reading.slot.getChain()))
					ofFirst.add(reading.getCard());
				if (second.equals(reading.slot.getChain()))
					ofSecond.add(reading.getCard());
			});
		room.succeedWhen(() -> {
			check(!to.getItem(1)
				.isEmpty(), "The hopper below doesn't have both chains");
			checkEquals(ItemData.getCards(to.getItem(0)), first, "first chain");
			checkEquals(ItemData.getCards(to.getItem(1)), second, "second chain");
			checkEquals(ofFirst, Set.of(0, 1, 2), "cards of the first chain that were read");
			checkEquals(ofSecond, Set.of(0, 1), "cards of the second chain that were read");
			check(from.getItem(0)
				.is(Items.PAPER), "The paper is gone");
		});
	}

	@RoomTest(maxTicks = 300)
	public static void funnelsAndBeltsBringCards(TestRoom room) {
		CardReading reading = buildReader(room, 0, null);
		BlockPos above = LOOM.above();
		Machines.placeFunnel(room, above, Direction.UP, false);
		// A new funnel first has to look at what it is on.
		room.after(2, () -> {
			checkEquals(Machines.putInFunnel(room, above, new ItemStack(Items.PAPER))
				.getCount(), 1, "paper that is left");
			check(Machines.putInFunnel(room, above, cards(Patterns.HEART))
				.isEmpty(), "The reader didn't take the cards from the funnel");
			checkEquals(Machines.putInFunnel(room, above, cards(Patterns.LETTER_F))
				.getCount(), 1, "cards that don't fit");
			checkEquals(reading.slot.getChain(), Patterns.HEART, "cards from the funnel");
			reading.slot.clearContent();
			check(Machines.putInFromBelt(room, LOOM, cards(new CardChain(List.of(1, 3))), Direction.SOUTH)
				.isEmpty(), "The reader didn't take the cards from the belt");
			Machines.placeFunnel(room, LOOM.below(), Direction.DOWN, true);
		});
		boolean[] isTurning = new boolean[1];
		// It stands still, so the cards aren't read yet.
		room.after(40, () -> {
			check(!reading.slot.getCards()
				.isEmpty(), "The funnel took cards that weren't read");
			Machines.placeMotor(room, MOTOR, Direction.EAST, 64);
			isTurning[0] = true;
		});
		room.succeedWhen(() -> check(isTurning[0] && room.droppedItems(LOOM)
			.stream()
			.anyMatch(stack -> stack.is(ModContent.CARD_CHAIN.get())), "The funnel didn't take the cards"));
	}

	@RoomTest(maxTicks = 200)
	public static void remembersWhichCardItIsAt(TestRoom room) {
		CardReading reading = buildReader(room, 64, SIGNALS);
		room.succeedWhen(() -> {
			check(reading.getCard() == 2 && reading.getProgress(0) > 0.3f, "The reader is at card " + reading.getCard());
			CardReading loaded = ((CardReaderBlockEntity) VersionedTests
				.saveAndLoad(room.blockEntity(LOOM, CardReaderBlockEntity.class))).reading;
			checkEquals(loaded.slot.getChain(), SIGNALS, "cards after loading");
			checkEquals(loaded.getCard(), 2, "card after loading");
			checkEquals(loaded.getProgress(0), reading.getProgress(0), "progress after loading");
			checkEquals(loaded.getSignal(), 14, "signal after loading");
		});
	}

	@RoomTest(maxTicks = 200)
	public static void gogglesShowTheSignal(TestRoom room) {
		CardReading reading = buildReader(room, 64, null);
		check(readerTooltip(reading).containsKey("warpweft.head.no_cards"), "The goggles don't say that there are no cards");
		reading.slot.setItem(0, cards(SIGNALS));
		checkEquals(readerTooltip(reading).get("warpweft.head.card"), List.of(1, 4), "first card");
		room.succeedWhen(() -> {
			checkEquals(readerTooltip(reading).get("warpweft.head.card"), List.of(3, 4), "third card");
			checkEquals(readerTooltip(reading).get("warpweft.reader.signal"), List.of(14), "signal of the third card");
		});
	}

	@RoomTest
	public static void readersFromSchematicsAreEmpty(TestRoom room) {
		buildReader(room, 0, SIGNALS);
		BlockPos copy = LOOM.south(2);
		check(Machines.buildFromSchematic(room, LOOM, copy, new ItemStack(ModContent.CARD_READER.get())),
			"The schematic wants more than a reader");
		checkEquals(room.blockEntity(copy, CardReaderBlockEntity.class).reading.slot.getChain(), null,
			"cards that came out of nowhere");
		room.succeed();
	}

	/** What a block on this side of the reader gets. */
	private static int signal(TestRoom room, Direction side) {
		// The game asks for the way from that block to the reader.
		return room.getBlock(LOOM)
			.getSignal(room.helper()
				.getLevel(),
				room.helper()
					.absolutePos(LOOM),
				side.getOpposite());
	}

	private static Map<String, List<Object>> readerTooltip(CardReading reading) {
		List<Component> lines = new ArrayList<>();
		ReaderTooltip.add(lines, reading);
		return texts(lines);
	}

	// Schematics and clipboards

	@RoomTest
	public static void schematicsKeepThePictureOfCloth(TestRoom room) {
		Weave weave = new Weave(Patterns.HEART.cards(), Weave.solid(DyeColor.RED), Weave.solid(DyeColor.PINK));
		Weave other = new Weave(Patterns.HEART.cards(), Weave.solid(DyeColor.BLUE), Weave.solid(DyeColor.PINK));
		BlockPos wall = new BlockPos(2, 2, 2);
		BlockPos original = wall.south();
		BlockPos copy = original.east(2);
		room.setBlock(wall, Blocks.STONE);
		room.setBlock(wall.east(2), Blocks.STONE);
		room.place(room.makePlayer(180, ItemData.cloth(weave)), wall, Direction.SOUTH);
		for (Weave wrong : List.of(other, Weave.PLAIN))
			check(!Machines.buildFromSchematic(room, original, copy, ItemData.cloth(wrong)),
				"The schematic took a cloth with another picture");
		check(Machines.buildFromSchematic(room, original, copy, ItemData.cloth(weave)), "The right cloth doesn't fit");
		checkEquals(room.blockEntity(copy, WovenClothBlockEntity.class)
			.getWeave(), weave, "picture of the cloth from the schematic");
		room.succeed();
	}

	@RoomTest
	public static void schematicsKeepTheColorsOfTheLoom(TestRoom room) {
		Loom loom = build(room, 0, null);
		loom.setWarp(3, DyeColor.LIME);
		loom.setShuttle(DyeColor.RED);
		load(loom, DyeColor.WHITE, 5);
		BlockPos copy = LOOM.south(2);
		check(Machines.buildFromSchematic(room, LOOM, copy, new ItemStack(ModContent.POWER_LOOM.get())),
			"The schematic wants more than a loom");
		Loom copied = room.blockEntity(copy, PowerLoomBlockEntity.class).loom;
		checkEquals(copied.getWarpSetup(), loom.getWarpSetup(), "warp of the loom from the schematic");
		checkEquals(copied.getShuttle(), DyeColor.RED, "shuttle of the loom from the schematic");
		checkEquals(countThread(copied), 0, "thread that came out of nowhere");
		room.succeed();
	}

	@RoomTest
	public static void clipboardsCopyTheColorsOfTheLoom(TestRoom room) {
		Loom loom = build(room, 0, null);
		loom.setWarp(3, DyeColor.LIME);
		loom.setShuttle(DyeColor.RED);
		load(loom, DyeColor.WHITE, 5);
		CompoundTag clipboard = VersionedTests.copyColors(room.blockEntity(LOOM, PowerLoomBlockEntity.class));

		BlockPos second = LOOM.south(2);
		room.setBlock(second, ModContent.POWER_LOOM.get());
		PowerLoomBlockEntity block = room.blockEntity(second, PowerLoomBlockEntity.class);
		Player player = room.makePlayer(0, ItemStack.EMPTY);
		long before = block.loom.getWarpSetup();
		check(!VersionedTests.pasteColors(block, new CompoundTag(), player, false), "An empty clipboard has no colors");
		check(VersionedTests.pasteColors(block, clipboard, player, true), "The clipboard has no colors");
		checkEquals(block.loom.getWarpSetup(), before, "warp before the colors are pasted");
		check(VersionedTests.pasteColors(block, clipboard, player, false), "The colors can't be pasted");
		checkEquals(block.loom.getWarpSetup(), loom.getWarpSetup(), "warp of the second loom");
		checkEquals(block.loom.getShuttle(), DyeColor.RED, "shuttle of the second loom");
		checkEquals(countThread(block.loom), 0, "thread that came out of nowhere");
		room.succeed();
	}

	// Blocks

	@RoomTest
	public static void hangingClothKeepsItsPattern(TestRoom room) {
		Weave weave = new Weave(Patterns.HEART.cards(), Weave.solid(DyeColor.RED), Weave.solid(DyeColor.PINK));
		BlockPos wall = new BlockPos(3, 2, 2);
		BlockPos cloth = wall.south();
		room.setBlock(wall, Blocks.STONE);
		room.place(room.makePlayer(180, ItemData.cloth(weave)), wall, Direction.SOUTH);
		check(room.getBlock(cloth)
			.is(ModContent.WOVEN_CLOTH.get()), "The cloth doesn't hang on the wall");
		checkEquals(room.getBlock(cloth)
			.getValue(ClothPlacement.FACE), AttachFace.WALL, "where the cloth hangs");
		checkEquals(room.getBlock(cloth)
			.getValue(ClothPlacement.FACING), Direction.SOUTH, "side of the picture");
		checkEquals(room.blockEntity(cloth, WovenClothBlockEntity.class)
			.getWeave(), weave, "pattern on the wall");

		room.setBlock(wall, Blocks.AIR);
		room.succeedWhen(() -> {
			List<ItemStack> dropped = room.droppedItems(cloth);
			checkEquals(dropped.size(), 1, "dropped items");
			checkEquals(ItemData.getWeave(dropped.get(0)), weave, "pattern of the dropped cloth");
		});
	}

	@RoomTest
	public static void brokenBlocksDropWhatIsInside(TestRoom room) {
		load(build(room, 0, Patterns.HEART), DyeColor.BLUE, 70);
		room.breakBlock(LOOM);
		room.breakBlock(LOOM.above());
		BlockPos reader = LOOM.south(2);
		room.setBlock(reader, ModContent.CARD_READER.get());
		room.blockEntity(reader, CardReaderBlockEntity.class).reading.slot.setItem(0, cards(SIGNALS));
		room.breakBlock(reader);
		room.after(2, () -> {
			int spools = 0;
			Set<CardChain> cards = new HashSet<>();
			for (ItemStack stack : room.droppedItems(LOOM)) {
				if (ThreadSpoolItem.colorOf(stack) == DyeColor.BLUE)
					spools += stack.getCount();
				if (stack.is(ModContent.CARD_CHAIN.get()))
					cards.add(ItemData.getCards(stack));
			}
			checkEquals(spools, 70, "dropped spools");
			checkEquals(cards, Set.of(Patterns.HEART, SIGNALS), "dropped cards");
			room.succeed();
		});
	}

	@RoomTest
	public static void theHeadFacesTheSameWayAsTheLoom(TestRoom room) {
		build(room, 0, null);
		BlockPos head = LOOM.above();
		room.place(room.makePlayer(90, new ItemStack(ModContent.JACQUARD_HEAD.get())), LOOM, Direction.UP);
		checkEquals(room.getBlock(head)
			.getValue(JacquardHeadBlock.FACING), Direction.SOUTH, "side of the new head");
		room.setBlock(LOOM, room.getBlock(LOOM)
			.setValue(PowerLoomBlock.HORIZONTAL_FACING, Direction.WEST));
		checkEquals(room.getBlock(head)
			.getValue(JacquardHeadBlock.FACING), Direction.WEST, "side of the head after turning the loom");
		room.succeed();
	}

	@RoomTest
	public static void everythingHasARecipeAndDropsItself(TestRoom room) {
		List<String> needed = new ArrayList<>(List.of("power_loom", "jacquard_head", "card_reader", "card_chain"));
		for (DyeColor color : DyeColor.values()) {
			needed.add("thread_spool/" + color.getName() + "_from_wool");
			needed.add("thread_spool/" + color.getName() + "_dyeing");
		}
		Set<String> recipes = VersionedTests.recipes(room.helper());
		for (String recipe : needed)
			check(recipes.contains(recipe), "There is no recipe " + recipe);

		for (Block block : List.of(ModContent.POWER_LOOM.get(), ModContent.JACQUARD_HEAD.get(),
			ModContent.CARD_READER.get())) {
			List<ItemStack> drops = Block.getDrops(block.defaultBlockState(), room.helper()
				.getLevel(),
				room.helper()
					.absolutePos(LOOM),
				null);
			check(drops.size() == 1 && drops.get(0)
				.is(block.asItem()), block + " drops " + drops);
		}
		room.succeed();
	}

	// Helpers

	/** A loom that faces south, with a motor next to it and a head with these cards on top. */
	private static Loom build(TestRoom room, int rpm, CardChain cards) {
		room.setBlock(LOOM, ModContent.POWER_LOOM.get()
			.defaultBlockState()
			.setValue(PowerLoomBlock.HORIZONTAL_FACING, Direction.SOUTH));
		if (cards != null) {
			room.setBlock(LOOM.above(), ModContent.JACQUARD_HEAD.get());
			room.blockEntity(LOOM.above(), JacquardHeadBlockEntity.class)
				.setCards(cards(cards));
		}
		Machines.placeMotor(room, MOTOR, Direction.EAST, rpm);
		return room.blockEntity(LOOM, PowerLoomBlockEntity.class).loom;
	}

	/** A Card Reader in the place of the loom, with a motor next to it. */
	private static CardReading buildReader(TestRoom room, int rpm, CardChain cards) {
		room.setBlock(LOOM, ModContent.CARD_READER.get()
			.defaultBlockState()
			.setValue(PowerLoomBlock.HORIZONTAL_FACING, Direction.SOUTH));
		CardReading reading = room.blockEntity(LOOM, CardReaderBlockEntity.class).reading;
		if (cards != null)
			reading.slot.setItem(0, cards(cards));
		Machines.placeMotor(room, MOTOR, Direction.EAST, rpm);
		return reading;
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

	private static void load(Loom loom, DyeColor color, int spools) {
		loom.storage.insertThread(spools(color, spools));
	}

	private static int countThread(Loom loom) {
		int lengths = 0;
		for (DyeColor color : DyeColor.values())
			lengths += loom.countThread(color);
		return lengths;
	}

	private static boolean isCloth(ItemStack stack) {
		return stack.is(ModContent.WOVEN_CLOTH.get()
			.asItem());
	}

	private static Weave finishedCloth(Loom loom) {
		ItemStack cloth = loom.storage.getItem(LoomStorage.OUTPUT);
		check(isCloth(cloth), "There is no cloth yet");
		return ItemData.getWeave(cloth);
	}
}
