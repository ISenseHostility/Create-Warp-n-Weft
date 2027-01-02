package dev.warpweft.client;

import dev.warpweft.client.PartShapes.Material;
import dev.warpweft.reader.CardReading;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.util.Mth;

/**
 * Everything on the Card Reader that moves. A needle for every column pushes against the card, and goes through it where
 * there is a hole. Then all of them go back, and the loop brings the next card. The bar on top shows the signal.
 */
public final class ReaderShapes {

	// The reader from the side, in pixels. The front is at 16.
	private static final float NEEDLE_HEIGHT = 12.5f;
	private static final float NEEDLE_BACK = 2;
	private static final float NEEDLE_FRONT = 9.9f;
	/** How far a needle goes if the card stops it, and if it finds a hole. */
	private static final float STOPPED = 0.9f;
	private static final float THROUGH = 1.6f;

	private static final int SIGNAL_OFF = 0x4A0A06;
	private static final int SIGNAL_WEAK = 0x9A1408;
	private static final int SIGNAL_STRONG = 0xFF3A20;

	/**
	 * Everything that decides what the reader looks like right now.
	 *
	 * @param loop the cards, or the roll without them. Its rows are the cards that went by
	 * @param nextCard the one that the needles find at the end of this rotation
	 */
	public record View(HeadShapes.View loop, int nextCard, int signal) {

		public static View of(CardReading reading, float partialTicks) {
			CardChain cards = reading.slot.getChain();
			int card = reading.getCard();
			if (cards == null)
				return new View(new HeadShapes.View(0, 0, 0, null), 0, reading.getSignal());
			return new View(new HeadShapes.View(reading.getProgress(partialTicks), card, cards.cardForRow(card), cards),
				cards.cardForRow(card + 1), reading.getSignal());
		}
	}

	private ReaderShapes() {}

	public static void drawParts(View reader, Corners corners) {
		HeadShapes.drawRoll(reader.loop.progress(), corners);

		float progress = reader.loop.progress();
		boolean isNext = progress > 0.85f;
		float push = isNext ? LoomShapes.ease((progress - 0.95f) / 0.05f) : 1 - LoomShapes.ease((progress - 0.6f) / 0.15f);
		int card = isNext ? reader.nextCard : reader.loop.card();
		PartShapes needles = new PartShapes(corners).of(Material.METAL, 0xE8E8E8);
		for (int column = 0; column < Weave.SIZE; column++) {
			float x = LoomShapes.CLOTH_LEFT + (column + 0.5f) * LoomShapes.COLUMN;
			// Without cards, nothing pushes them.
			float moved = reader.loop.cards() == null ? 0 : push * ((card >> column & 1) != 0 ? THROUGH : STOPPED);
			needles.box(x - 0.15f, NEEDLE_HEIGHT - 0.15f, NEEDLE_BACK + moved, x + 0.15f, NEEDLE_HEIGHT + 0.15f,
				NEEDLE_FRONT + moved);
		}

		float strength = reader.signal / (float) CardReading.STRONGEST_SIGNAL;
		float end = Mth.lerp(strength, LoomShapes.CLOTH_LEFT, LoomShapes.CLOTH_RIGHT);
		PartShapes bar = new PartShapes(corners);
		if (reader.signal > 0)
			bar.of(Material.WOOL, mix(SIGNAL_WEAK, SIGNAL_STRONG, strength))
				.box(LoomShapes.CLOTH_LEFT, 14.4f, 5.8f, end, 15.6f, 7.2f);
		if (reader.signal < CardReading.STRONGEST_SIGNAL)
			bar.of(Material.WOOL, SIGNAL_OFF)
				.box(end, 14.4f, 5.8f, LoomShapes.CLOTH_RIGHT, 15.6f, 7.2f);
	}

	private static int mix(int from, int to, float amount) {
		int mixed = 0;
		for (int shift = 0; shift <= 16; shift += 8)
			mixed |= (int) Mth.lerp(amount, from >> shift & 0xFF, to >> shift & 0xFF) << shift;
		return mixed;
	}
}
