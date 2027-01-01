package dev.warpweft.client;

import com.zurrtum.create.client.ponder.foundation.PonderIndex;

import dev.warpweft.card.CardEditor;
import dev.warpweft.client.ponder.WarpWeftPonder;

/** What the game itself needs, whichever loader it runs on. */
public final class Setup {

	private Setup() {}

	public static void run() {
		CardEditor.open = (hand, cards) -> ScreenOpener.open(new CardChainScreen(hand, cards));
		Tooltips.register();
		PonderIndex.addPlugin(new WarpWeftPonder());
	}
}
