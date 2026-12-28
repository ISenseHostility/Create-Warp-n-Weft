package dev.warpweft.client;

import dev.warpweft.Platform;
import dev.warpweft.card.PunchedCards;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;

/** What this loader does in its own way, in the game itself. */
final class ClientPlatform {

	private ClientPlatform() {}

	static void send(PunchedCards cards) {
		FriendlyByteBuf buffer = PacketByteBufs.create();
		buffer.writeWithCodec(NbtOps.INSTANCE, PunchedCards.CODEC, cards);
		ClientPlayNetworking.send(Platform.PUNCHED_CARDS, buffer);
	}
}
