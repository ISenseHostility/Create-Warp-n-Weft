package dev.warpweft.client;

import dev.warpweft.card.PunchedCards;
import dev.warpweft.card.PunchedCardsPayload;
import net.neoforged.neoforge.network.PacketDistributor;

/** What this loader does in its own way, in the game itself. */
final class ClientPlatform {

	private ClientPlatform() {}

	static void send(PunchedCards cards) {
		PacketDistributor.sendToServer(new PunchedCardsPayload(cards));
	}
}
