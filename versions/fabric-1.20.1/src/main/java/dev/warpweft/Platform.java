package dev.warpweft;

import dev.warpweft.card.PunchedCards;
import dev.warpweft.loom.LoomMenu;
import dev.warpweft.loom.PowerLoomBlockEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** What this loader does in its own way. */
public final class Platform {

	public static final ResourceLocation PUNCHED_CARDS = WarpWeft.id("punched_cards");

	private Platform() {}

	static void registerMessages() {
		ServerPlayNetworking.registerGlobalReceiver(PUNCHED_CARDS, (server, player, connection, buffer, answer) -> {
			PunchedCards cards = buffer.readWithCodec(NbtOps.INSTANCE, PunchedCards.CODEC);
			server.execute(() -> cards.apply(player));
		});
	}

	public static void openLoom(ServerPlayer player, PowerLoomBlockEntity block) {
		player.openMenu(new ExtendedScreenHandlerFactory() {
			@Override
			public Component getDisplayName() {
				return block.getBlockState()
					.getBlock()
					.getName();
			}

			@Override
			public AbstractContainerMenu createMenu(int id, Inventory inventory, Player owner) {
				return new LoomMenu(id, inventory, block);
			}

			@Override
			public void writeScreenOpeningData(ServerPlayer owner, FriendlyByteBuf data) {
				data.writeBlockPos(block.getBlockPos());
			}
		});
	}
}
