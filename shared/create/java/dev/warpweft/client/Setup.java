package dev.warpweft.client;

import dev.warpweft.card.CardEditor;
import net.minecraft.client.Minecraft;

/** What the game itself needs, whichever loader it runs on. */
public final class Setup {

	private Setup() {}

	public static void run() {
		CardEditor.open = (hand, cards) -> Minecraft.getInstance()
			.setScreen(new CardChainScreen(hand, cards));
		Tooltips.register();
	}
}
