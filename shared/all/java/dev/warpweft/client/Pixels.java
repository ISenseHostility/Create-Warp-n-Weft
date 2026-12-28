package dev.warpweft.client;

import java.util.ArrayList;
import java.util.List;

import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.ThreadColors;
import dev.warpweft.weave.Weave;

/**
 * Paints cloth and punch cards.
 *
 * @param argb the colors, row by row from the top left
 */
public record Pixels(int width, int height, int[] argb) {

	/** How many pixels wide and tall one thread is. So a cloth is 64 pixels wide. */
	private static final int THREAD = 4;
	/** How round a thread looks from side to side, and how it goes down where it goes below the next one. */
	private static final float[] ACROSS = { 0.86f, 1, 0.97f, 0.76f };
	private static final float[] ALONG = { 0.9f, 1, 1, 0.9f };

	private static final int CARD_WIDTH = 64;
	private static final int CARD_HEIGHT = 14;
	private static final int CARD_MARGIN = 8;

	private static Pixels empty(int width, int height) {
		return new Pixels(width, height, new int[width * height]);
	}

	private void set(int x, int y, int color) {
		argb[y * width + x] = color;
	}

	public int get(int x, int y) {
		return argb[y * width + x];
	}

	static Pixels cloth(Weave weave) {
		Pixels pixels = empty(Weave.SIZE * THREAD, Weave.SIZE * THREAD);
		for (int y = 0; y < pixels.height; y++)
			for (int x = 0; x < pixels.width; x++) {
				int column = x / THREAD;
				int row = Weave.SIZE - 1 - y / THREAD;
				int inX = x % THREAD;
				int inY = y % THREAD;
				float light = weave.isWarpOnTop(column, row) ? ACROSS[inX] * ALONG[inY] : ACROSS[inY] * ALONG[inX];
				pixels.set(x, y, ThreadColors.shaded(ThreadColors.rgb(weave.colorAt(column, row)), light));
			}
		return pixels;
	}

	/** All cards below each other, with card 0 at the top. You can look through the holes. */
	static Pixels cards(CardChain cards) {
		Pixels pixels = empty(CARD_WIDTH, CARD_HEIGHT * cards.size());
		for (int card = 0; card < cards.size(); card++)
			for (int y = 0; y < CARD_HEIGHT; y++)
				for (int x = 0; x < CARD_WIDTH; x++)
					pixels.set(x, card * CARD_HEIGHT + y, cardColor(cards, card, x, y));
		return pixels;
	}

	private static int cardColor(CardChain cards, int card, int x, int y) {
		int column = Math.floorDiv(x - CARD_MARGIN, 3);
		boolean isInHole = Math.floorMod(x - CARD_MARGIN, 3) < 2 && y >= 5 && y < 9;
		if (isInHole && column >= 0 && column < CardChain.COLUMNS && cards.isPunched(card, column))
			return 0;
		boolean isLacing = (x == 3 || x == CARD_WIDTH - 4) && (y == 3 || y == CARD_HEIGHT - 4);
		boolean isEdge = y == 0 || y == CARD_HEIGHT - 1 || x == 0 || x == CARD_WIDTH - 1;
		boolean isSpeck = (x * 7 + y * 3 + card) % 11 == 0;
		return ThreadColors.shaded(isLacing ? 0x8A5A3A : 0xE3CD9C, isEdge ? 0.8f : isSpeck ? 0.95f : 1);
	}

	/** This picture, followed by smaller and smaller versions for when it is far away. Without them, threads flicker. */
	public List<Pixels> withSmallerVersions(int count) {
		List<Pixels> versions = new ArrayList<>(List.of(this));
		for (int i = 0; i < count; i++)
			versions.add(versions.get(i)
				.half());
		return versions;
	}

	private Pixels half() {
		Pixels half = empty(width / 2, height / 2);
		for (int y = 0; y < half.height; y++)
			for (int x = 0; x < half.width; x++) {
				int color = 0xFF000000;
				for (int shift = 0; shift <= 16; shift += 8) {
					int sum = 0;
					for (int i = 0; i < 4; i++)
						sum += get(2 * x + i % 2, 2 * y + i / 2) >> shift & 0xFF;
					color |= (sum + 2) / 4 << shift;
				}
				half.set(x, y, color);
			}
		return half;
	}
}
