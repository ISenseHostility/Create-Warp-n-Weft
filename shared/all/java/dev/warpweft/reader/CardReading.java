package dev.warpweft.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.CardChain;
import net.minecraft.world.item.ItemStack;

/**
 * The rules of reading. Every rotation brings the next card, and the number of holes in it is the strength of the signal.
 * After the last card comes the first one again.
 */
public class CardReading {

	/** Redstone can't get stronger than this, so a card with 16 holes is the same as one with 15. */
	public static final int STRONGEST_SIGNAL = 15;
	private static final float TICKS_PER_MINUTE = 60 * 20;

	/** What the reader needs from the block it is in. */
	public interface Surroundings {

		/** In rotations per minute. Negative if it turns the other way. */
		float getSpeed();

		/** Something changed that players have to see right away. */
		void onVisiblyChanged();

		void onNextCard();

		/** The blocks around it have to look at the signal again. */
		void onSignalChanged();
	}

	/**
	 * Where it is in the chain.
	 *
	 * @param card counted from 0
	 * @param progress how far this card is, from 0 to 1
	 * @param finished whether all cards were read at least once
	 */
	private record Place(int card, float progress, boolean finished) {
		static final Codec<Place> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("card")
			.forGetter(Place::card),
			Codec.FLOAT.fieldOf("progress")
				.forGetter(Place::progress),
			Codec.BOOL.fieldOf("finished")
				.forGetter(Place::finished))
			.apply(i, Place::new));
	}

	private static final Place START = new Place(0, 0, false);

	private final Surroundings surroundings;
	public final CardSlot slot;

	private Place place = START;
	/** What the blocks around it know about. Only changes once per tick, so swapping chains doesn't make it flicker. */
	private int signal;

	public CardReading(Surroundings surroundings) {
		this.surroundings = surroundings;
		slot = new CardSlot(() -> place.finished, this::startAgain);
	}

	/** Other cards always start with the first one. */
	private void startAgain() {
		place = START;
		surroundings.onVisiblyChanged();
	}

	/** @param isInCharge whether this is the server. Players' games only show what the server does. */
	public void tick(boolean isInCharge) {
		CardChain chain = slot.getChain();
		float rotations = Math.abs(surroundings.getSpeed()) / TICKS_PER_MINUTE;
		if (!isInCharge) {
			// Go on until the end of the card. The server tells when the next one comes.
			if (chain != null)
				place = new Place(place.card, Math.min(1, place.progress + rotations), place.finished);
			return;
		}
		if (chain != null && rotations > 0)
			turn(chain, rotations);

		int strength = chain == null ? 0 : strength(chain, getCard());
		if (strength == signal)
			return;
		signal = strength;
		surroundings.onVisiblyChanged();
		surroundings.onSignalChanged();
	}

	private void turn(CardChain chain, float rotations) {
		place = new Place(getCard(), place.progress + rotations, place.finished);
		while (place.progress >= 1) {
			int next = (place.card + 1) % chain.size();
			place = new Place(next, place.progress - 1, place.finished || next == 0);
			surroundings.onNextCard();
			surroundings.onVisiblyChanged();
		}
	}

	private static int strength(CardChain chain, int card) {
		return Math.min(STRONGEST_SIGNAL, Integer.bitCount(chain.cardForRow(card)));
	}

	// What there is to see

	/** Counted from 0. */
	public int getCard() {
		CardChain chain = slot.getChain();
		return chain == null ? 0 : Math.floorMod(place.card, chain.size());
	}

	/** How far the card is, from 0 to 1. */
	public float getProgress(float partialTicks) {
		if (slot.getChain() == null)
			return 0;
		return Math.min(1, place.progress + partialTicks * Math.abs(surroundings.getSpeed()) / TICKS_PER_MINUTE);
	}

	/** From 0 to 15. */
	public int getSignal() {
		return signal;
	}

	// Saving

	public void save(SaveWriter writer) {
		writer.put("Cards", ItemData.STACK_CODEC, slot.getCards());
		writer.put("Place", Place.CODEC, place);
		writer.put("Signal", Codec.INT, signal);
	}

	public void load(SaveReader reader) {
		slot.loadCards(reader.get("Cards", ItemData.STACK_CODEC, ItemStack.EMPTY));
		place = reader.get("Place", Place.CODEC, START);
		signal = reader.get("Signal", Codec.INT, 0);
	}
}
