package dev.warpweft.client;

import dev.warpweft.card.CardEditor;

/** What the game itself needs, whichever loader it runs on. */
public final class Setup {

	private Setup() {}

	public static void run() {
		CardEditor.open = (hand, cards) -> ScreenOpener.open(new CardChainScreen(hand, cards));
		Tooltips.register();
	}
}
