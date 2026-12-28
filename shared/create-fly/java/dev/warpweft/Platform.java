package dev.warpweft;

import dev.warpweft.loom.LoomMenu;
import dev.warpweft.loom.PowerLoomBlockEntity;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** What this loader does in its own way. */
public final class Platform {

	private Platform() {}

	public static void openLoom(ServerPlayer player, PowerLoomBlockEntity block) {
		player.openMenu(new ExtendedMenuProvider<BlockPos>() {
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
			public BlockPos getScreenOpeningData(ServerPlayer owner) {
				return block.getBlockPos();
			}
		});
	}
}
