package dev.warpweft.client;

import dev.warpweft.card.PunchedCards;
import dev.warpweft.card.PunchedCardsPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** What this loader does in its own way, in the game itself. */
final class ClientPlatform {

	private ClientPlatform() {}

	static void send(PunchedCards cards) {
		ClientPlayNetworking.send(new PunchedCardsPayload(cards));
	}
}
