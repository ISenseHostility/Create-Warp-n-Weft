package dev.warpweft.client;

import dev.warpweft.Platform;
import dev.warpweft.card.PunchedCards;

/** What this loader does in its own way, in the game itself. */
final class ClientPlatform {

	private ClientPlatform() {}

	static void send(PunchedCards cards) {
		Platform.CHANNEL.sendToServer(cards);
	}
}
