package dev.warpweft.weave;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/**
 * A loop of punch cards. Each card is one row of 16 bits. Bit {@code n} is the hole for column {@code n}, counted from
 * the left when you look at the front of the cloth. Card 0 is woven first, so it is the bottom row of the picture.
 */
public record CardChain(List<Integer> cards) {

	public static final int COLUMNS = 16;
	public static final int MAX_CARDS = 16;
	/** Every hole punched. */
	public static final int FULL_ROW = 0xFFFF;

	public static final Codec<CardChain> CODEC = Codec.INT.listOf()
		.comapFlatMap(CardChain::check, CardChain::cards);

	/** What a new chain looks like. */
	public static final CardChain BLANK = new CardChain(Collections.nCopies(MAX_CARDS, 0));

	public CardChain {
		if (cards.isEmpty() || cards.size() > MAX_CARDS)
			throw new IllegalArgumentException("A chain has 1 to " + MAX_CARDS + " cards, not " + cards.size());
		for (int card : cards)
			if ((card & ~FULL_ROW) != 0)
				throw new IllegalArgumentException("A card has " + COLUMNS + " columns, so it can't be " + card);
		cards = List.copyOf(cards);
	}

	private static DataResult<CardChain> check(List<Integer> cards) {
		try {
			return DataResult.success(new CardChain(cards));
		} catch (IllegalArgumentException e) {
			return DataResult.error(e::getMessage);
		}
	}

	public int size() {
		return cards.size();
	}

	/** The card that decides this row. The chain is a loop, so a short one repeats. */
	public int cardForRow(int row) {
		return cards.get(Math.floorMod(row, cards.size()));
	}

	public boolean isPunched(int card, int column) {
		return (cards.get(card) >> column & 1) != 0;
	}

	public CardChain withHole(int card, int column, boolean punched) {
		List<Integer> copy = new ArrayList<>(cards);
		int bit = 1 << column;
		copy.set(card, punched ? copy.get(card) | bit : copy.get(card) & ~bit);
		return new CardChain(copy);
	}

	/** Adds blank cards to the end of the chain, or removes cards there. That is the top of the picture. */
	public CardChain resized(int size) {
		List<Integer> copy = new ArrayList<>(cards.subList(0, Math.min(size, cards.size())));
		while (copy.size() < size)
			copy.add(0);
		return new CardChain(copy);
	}

	public int holes() {
		return cards.stream()
			.mapToInt(Integer::bitCount)
			.sum();
	}
}
