package dev.warpweft.weave;

import java.util.Collections;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.item.DyeColor;

/**
 * A piece of cloth, remembered the way it was made: which warp threads were up in each row, the color of each of the 16
 * warp threads, and the color of the shuttle's thread in each row. Where the warp was up you see its color, and
 * everywhere else you see the shuttle's. Row 0 was woven first and is the bottom of the picture.
 *
 * @param warp 16 dye ids of 4 bits each, with column 0 in the lowest bits
 * @param weft 16 dye ids of 4 bits each, with row 0 in the lowest bits
 */
public record Weave(List<Integer> rows, long warp, long weft) {

	/** How many threads wide and tall a cloth is. */
	public static final int SIZE = 16;

	private static final Codec<List<Integer>> ROWS = Codec.INT.listOf()
		.comapFlatMap(Weave::checkRows, rows -> rows);

	public static final Codec<Weave> CODEC = RecordCodecBuilder.create(i -> i.group(ROWS.fieldOf("rows")
		.forGetter(Weave::rows),
		Codec.LONG.fieldOf("warp")
			.forGetter(Weave::warp),
		Codec.LONG.fieldOf("weft")
			.forGetter(Weave::weft))
		.apply(i, Weave::new));

	/** For cloth without a pattern, such as one that someone got with a command. */
	public static final Weave PLAIN =
		new Weave(Collections.nCopies(SIZE, CardChain.FULL_ROW), solid(DyeColor.WHITE), solid(DyeColor.WHITE));

	public Weave {
		rows = List.copyOf(rows);
	}

	private static DataResult<List<Integer>> checkRows(List<Integer> rows) {
		if (rows.size() > SIZE)
			return DataResult.error(() -> "A cloth has at most " + SIZE + " rows, not " + rows.size());
		for (int row : rows)
			if ((row & ~CardChain.FULL_ROW) != 0)
				return DataResult.error(() -> "A row has " + SIZE + " columns, so it can't be " + row);
		return DataResult.success(rows);
	}

	public boolean isWarpOnTop(int column, int row) {
		return row < rows.size() && (rows.get(row) >> column & 1) != 0;
	}

	public DyeColor colorAt(int column, int row) {
		return isWarpOnTop(column, row) ? color(warp, column) : color(weft, row);
	}

	/** The color of one thread out of 16. */
	public static DyeColor color(long threads, int index) {
		return DyeColor.byId((int) (threads >>> index * 4 & 0xF));
	}

	public static long withColor(long threads, int index, DyeColor color) {
		int shift = index * 4;
		return threads & ~(0xFL << shift) | (long) color.getId() << shift;
	}

	/** 16 threads of the same color. */
	public static long solid(DyeColor color) {
		return color.getId() * 0x1111_1111_1111_1111L;
	}
}
