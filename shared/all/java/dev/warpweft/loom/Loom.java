package dev.warpweft.loom;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/**
 * The rules of weaving. The shaft turns once for every row of cloth. The 16 warp threads are used up when a cloth is
 * started, and then every row uses one length of the shuttle's thread. The punch cards in the Jacquard Head decide which
 * warp threads go up. Without one all of them do, and that gives stripes in the warp's colors.
 */
public class Loom {

	/** One length is one warp thread for a whole cloth, or one row of the shuttle's thread. */
	public static final int LENGTHS_PER_SPOOL = 16;
	private static final float TICKS_PER_MINUTE = 60 * 20;

	public enum Status implements StringRepresentable {

		WEAVING("weaving"), NEEDS_THREAD("needs_thread"), OUTPUT_FULL("output_full");

		static final Codec<Status> CODEC = StringRepresentable.fromEnum(Status::values);

		private final String name;

		Status(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	/** What the loom needs from the block it is in. */
	public interface Surroundings {

		/** In rotations per minute. Negative if it turns the other way. */
		float getSpeed();

		/** The cards above the loom, or null if there are none. */
		CardChain cards();

		/** Something changed that has to be saved. */
		void onChanged();

		/** Something changed that players have to see right away. */
		void onVisiblyChanged();

		void onRowDone(int rowsWoven);
	}

	/** What a player chose. A new warp waits for the next cloth, but a new shuttle starts with the next row. */
	private record Setup(long warp, DyeColor shuttle) {
		static final Codec<Setup> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("warp")
			.forGetter(Setup::warp),
			DyeColor.CODEC.fieldOf("shuttle")
				.forGetter(Setup::shuttle))
			.apply(i, Setup::new));
	}

	/**
	 * What the loom is doing.
	 *
	 * @param raised the row that is being woven, or -1 between rows. Its thread is already used up
	 * @param progress how far that row is, from 0 to 1
	 * @param missing the color it is out of, if that is why it stopped
	 */
	private record Work(int raised, float progress, Status status, DyeColor missing) {
		static final Codec<Work> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("raised")
			.forGetter(Work::raised),
			Codec.FLOAT.fieldOf("progress")
				.forGetter(Work::progress),
			Status.CODEC.fieldOf("status")
				.forGetter(Work::status),
			DyeColor.CODEC.fieldOf("missing")
				.forGetter(Work::missing))
			.apply(i, Work::new));
	}

	/** What the colors are called when they are saved. */
	private static final String SETUP = "Setup";
	private static final Setup FIRST_SETUP = new Setup(Weave.solid(DyeColor.WHITE), DyeColor.BLACK);
	private static final Work NO_WORK = new Work(-1, 0, Status.WEAVING, DyeColor.WHITE);
	private static final Weave NO_CLOTH = new Weave(List.of(), 0, 0);

	private final Surroundings surroundings;
	public final LoomStorage storage;
	/** What is left of the spools that were started, for each dye id. */
	private final int[] startedSpools = new int[16];

	private Setup setup = FIRST_SETUP;
	private Work work = NO_WORK;

	// The cloth on the loom
	private final List<Integer> rows = new ArrayList<>();
	private long warp;
	private long weft;

	public Loom(Surroundings surroundings) {
		this.surroundings = surroundings;
		storage = new LoomStorage(surroundings::onChanged);
	}

	// Weaving

	/** @param isInCharge whether this is the server. Players' games only show what the server does. */
	public void tick(boolean isInCharge) {
		float rotations = Math.abs(surroundings.getSpeed()) / TICKS_PER_MINUTE;
		if (rotations == 0)
			return;
		if (!isInCharge) {
			// Go on until the end of the row. The server tells when the next one starts.
			if (work.raised >= 0)
				setProgress(Math.min(1, work.progress + rotations));
			return;
		}

		if (work.raised < 0 && !startRow(0))
			return;
		setProgress(work.progress + rotations);
		while (work.progress >= 1) {
			float left = work.progress - 1;
			finishRow();
			if (!startRow(left))
				return;
		}
	}

	private void setProgress(float progress) {
		work = new Work(work.raised, progress, work.status, work.missing);
	}

	private boolean startRow(float progress) {
		if (rows.size() == Weave.SIZE && !unload())
			return stop(Status.OUTPUT_FULL, work.missing);

		if (rows.isEmpty()) {
			DyeColor missing = findMissingThread();
			if (missing != null)
				return stop(Status.NEEDS_THREAD, missing);
			warp = setup.warp;
			weft = 0;
			for (int column = 0; column < Weave.SIZE; column++)
				useThread(Weave.color(warp, column));
		} else if (countThread(setup.shuttle) < 1)
			return stop(Status.NEEDS_THREAD, setup.shuttle);

		useThread(setup.shuttle);
		weft = Weave.withColor(weft, rows.size(), setup.shuttle);
		work = new Work(nextCard(rows.size()), progress, Status.WEAVING, work.missing);
		surroundings.onVisiblyChanged();
		return true;
	}

	private void finishRow() {
		rows.add(work.raised);
		work = new Work(-1, 0, work.status, work.missing);
		surroundings.onRowDone(rows.size());
		surroundings.onChanged();
	}

	/** Moves the finished cloth to the output, if it fits. */
	private boolean unload() {
		ItemStack cloth = ItemData.cloth(new Weave(rows, warp, weft));
		if (!storage.insertCloth(cloth))
			return false;
		rows.clear();
		return true;
	}

	private boolean stop(Status reason, DyeColor missing) {
		Work stopped = new Work(-1, 0, reason, missing);
		if (!work.equals(stopped)) {
			work = stopped;
			surroundings.onVisiblyChanged();
		}
		return false;
	}

	/** Without cards, every warp thread goes up. */
	private int nextCard(int row) {
		CardChain cards = surroundings.cards();
		return cards == null ? CardChain.FULL_ROW : cards.cardForRow(row);
	}

	// Thread

	/** The first color that there isn't enough of for the whole warp and one row, or null if there is enough. */
	private DyeColor findMissingThread() {
		int[] needed = new int[16];
		for (int column = 0; column < Weave.SIZE; column++)
			needed[Weave.color(setup.warp, column)
				.getId()]++;
		needed[setup.shuttle.getId()]++;
		for (DyeColor color : DyeColor.values())
			if (countThread(color) < needed[color.getId()])
				return color;
		return null;
	}

	/** How many lengths of this color there are. */
	public int countThread(DyeColor color) {
		int lengths = startedSpools[color.getId()];
		for (int slot = 0; slot < LoomStorage.THREAD_SLOTS; slot++) {
			ItemStack spools = storage.getItem(slot);
			if (ThreadSpoolItem.colorOf(spools) == color)
				lengths += spools.getCount() * LENGTHS_PER_SPOOL;
		}
		return lengths;
	}

	/** Uses one length, and starts a new spool if that is necessary. */
	private void useThread(DyeColor color) {
		int id = color.getId();
		for (int slot = 0; slot < LoomStorage.THREAD_SLOTS && startedSpools[id] == 0; slot++)
			if (ThreadSpoolItem.colorOf(storage.getItem(slot)) == color) {
				storage.removeItem(slot, 1);
				startedSpools[id] = LENGTHS_PER_SPOOL;
			}
		if (startedSpools[id] == 0)
			throw new IllegalStateException("The loom is out of " + color.getName() + " thread");
		startedSpools[id]--;
	}

	// What players choose

	public long getWarpSetup() {
		return setup.warp;
	}

	public DyeColor getShuttle() {
		return setup.shuttle;
	}

	public void setWarp(int column, DyeColor color) {
		setUp(Weave.withColor(setup.warp, column, color), setup.shuttle);
	}

	public void setWholeWarp(DyeColor color) {
		setUp(Weave.solid(color), setup.shuttle);
	}

	public void setShuttle(DyeColor color) {
		setUp(setup.warp, color);
	}

	private void setUp(long warp, DyeColor shuttle) {
		setup = new Setup(warp, shuttle);
		surroundings.onVisiblyChanged();
	}

	// What there is to see

	public Status getStatus() {
		return work.status;
	}

	public DyeColor getMissingThread() {
		return work.missing;
	}

	public int getRowsWoven() {
		return rows.size();
	}

	/** The card that is being woven, or the next one if the loom is between rows. */
	public int getCurrentCard() {
		return work.raised >= 0 ? work.raised : nextCard(rows.size() % Weave.SIZE);
	}

	/** How far the row is, from 0 to 1. */
	public float getProgress(float partialTicks) {
		if (work.raised < 0)
			return 0;
		return Math.min(1, work.progress + partialTicks * Math.abs(surroundings.getSpeed()) / TICKS_PER_MINUTE);
	}

	/** The warp on the loom, or the one for the next cloth if there is no cloth yet. */
	public long getVisibleWarp() {
		return rows.isEmpty() && work.raised < 0 ? setup.warp : warp;
	}

	/** Whether someone changed the warp after this cloth was started. */
	public boolean hasNewWarpWaiting() {
		return getVisibleWarp() != setup.warp;
	}

	/** What the cloth is going to look like if nobody changes anything. */
	public Weave getPlannedCloth() {
		List<Integer> planned = new ArrayList<>(rows);
		long plannedWeft = weft;
		if (work.raised >= 0)
			planned.add(work.raised);
		while (planned.size() < Weave.SIZE) {
			plannedWeft = Weave.withColor(plannedWeft, planned.size(), setup.shuttle);
			planned.add(nextCard(planned.size()));
		}
		return new Weave(planned, getVisibleWarp(), plannedWeft);
	}

	public Component getStatusText() {
		if (surroundings.getSpeed() == 0)
			return Component.translatable("warpweft.loom.status.no_rotation");
		return switch (work.status) {
			case WEAVING -> Component.translatable("warpweft.loom.status.weaving", Math.min(Weave.SIZE, rows.size() + 1),
				Weave.SIZE);
			case NEEDS_THREAD -> Component.translatable("warpweft.loom.status.needs_thread",
				Component.translatable("color.minecraft." + work.missing.getName()));
			case OUTPUT_FULL -> Component.translatable("warpweft.loom.status.output_full");
		};
	}

	/** What you see through goggles. The spaces leave room for the picture of the goggles, like Create does it. */
	public void addToGoggles(List<Component> tooltip) {
		tooltip.add(Component.literal("    ")
			.append(Component.translatable("block.warpweft.power_loom"))
			.append(":"));
		tooltip.add(Component.literal("     ")
			.append(getStatusText().copy()
				.withStyle(work.status == Status.WEAVING ? ChatFormatting.GRAY : ChatFormatting.GOLD)));
	}

	// Saving

	public void save(SaveWriter writer) {
		writer.put("Items", LoomStorage.CODEC, storage.copyItems());
		writer.put("StartedSpools", Codec.INT.listOf(), IntStream.of(startedSpools)
			.boxed()
			.toList());
		writer.put(SETUP, Setup.CODEC, setup);
		writer.put("Cloth", Weave.CODEC, new Weave(rows, warp, weft));
		writer.put("Work", Work.CODEC, work);
	}

	public void load(SaveReader reader) {
		storage.loadItems(reader.get("Items", LoomStorage.CODEC, List.of()));
		List<Integer> lengths = reader.get("StartedSpools", Codec.INT.listOf(), List.of());
		for (int id = 0; id < startedSpools.length; id++)
			startedSpools[id] = id < lengths.size() ? lengths.get(id) : 0;
		setup = reader.get(SETUP, Setup.CODEC, FIRST_SETUP);
		Weave cloth = reader.get("Cloth", Weave.CODEC, NO_CLOTH);
		rows.clear();
		rows.addAll(cloth.rows());
		warp = cloth.warp();
		weft = cloth.weft();
		work = reader.get("Work", Work.CODEC, NO_WORK);
	}

	/** Only the colors that a player chose, for schematics and clipboards. */
	public void saveColors(SaveWriter writer) {
		writer.put(SETUP, Setup.CODEC, setup);
	}

	/** Returns whether there are colors in here. With "simulate", the loom keeps its own. */
	public boolean loadColors(SaveReader reader, boolean simulate) {
		Setup copied = reader.get(SETUP, Setup.CODEC, null);
		if (copied == null)
			return false;
		if (!simulate)
			setUp(copied.warp, copied.shuttle);
		return true;
	}
}
