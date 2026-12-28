package dev.warpweft.gametest;

import java.util.ArrayList;
import java.util.List;

import dev.warpweft.weave.CardChain;

/** Pictures to weave. */
public final class Patterns {

	/** Different in both directions, so a mirrored or upside down cloth doesn't look right. */
	public static final CardChain LETTER_F = of(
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
		"................");

	public static final CardChain HEART = of(
		"................",
		"..###......###..",
		".#####....#####.",
		".######..######.",
		".##############.",
		".##############.",
		".##############.",
		"..############..",
		"...##########...",
		"....########....",
		".....######.....",
		"......####......",
		".......##.......",
		"................",
		"................",
		"................");

	private Patterns() {}

	private static CardChain of(String... picture) {
		List<Integer> cards = new ArrayList<>();
		// The bottom row is woven first.
		for (int line = picture.length - 1; line >= 0; line--) {
			int card = 0;
			for (int column = 0; column < CardChain.COLUMNS; column++)
				if (picture[line].charAt(column) == '#')
					card |= 1 << column;
			cards.add(card);
		}
		return new CardChain(cards);
	}
}
