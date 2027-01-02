package dev.warpweft;

import dev.warpweft.card.PunchedCards;
import dev.warpweft.loom.LoomMenu;
import dev.warpweft.loom.PowerLoomBlockEntity;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** What this loader does in its own way. */
public final class Platform {

	/** Has to change when an older game can't play on a newer server, or the other way around. */
	private static final String VERSION = "3";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(WarpWeft.id("main"), () -> VERSION,
		VERSION::equals, VERSION::equals);

	private Platform() {}

	static void registerMessages() {
		CHANNEL.registerMessage(0, PunchedCards.class,
			(cards, buffer) -> buffer.writeWithCodec(NbtOps.INSTANCE, PunchedCards.CODEC, cards),
			buffer -> buffer.readWithCodec(NbtOps.INSTANCE, PunchedCards.CODEC), (cards, context) -> {
				ServerPlayer player = context.get()
					.getSender();
				if (player != null)
					context.get()
						.enqueueWork(() -> cards.apply(player));
				context.get()
					.setPacketHandled(true);
			});
	}

	public static void openLoom(ServerPlayer player, PowerLoomBlockEntity block) {
		NetworkHooks.openScreen(player, new SimpleMenuProvider((id, inventory, owner) -> new LoomMenu(id, inventory, block),
			block.getBlockState()
				.getBlock()
				.getName()),
			block.getBlockPos());
	}
}
