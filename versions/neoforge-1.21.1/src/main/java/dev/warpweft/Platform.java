package dev.warpweft;

import dev.warpweft.loom.LoomMenu;
import dev.warpweft.loom.PowerLoomBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

/** What this loader does in its own way. */
public final class Platform {

	private Platform() {}

	public static void openLoom(ServerPlayer player, PowerLoomBlockEntity block) {
		player.openMenu(new SimpleMenuProvider((id, inventory, owner) -> new LoomMenu(id, inventory, block),
			block.getBlockState()
				.getBlock()
				.getName()),
			block.getBlockPos());
	}
}
