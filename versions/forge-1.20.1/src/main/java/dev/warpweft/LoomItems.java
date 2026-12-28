package dev.warpweft;

import dev.warpweft.loom.PowerLoomBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

/** Lets funnels, chutes and other mods' machines move items in and out of a loom. */
final class LoomItems implements ICapabilityProvider {

	private final LazyOptional<IItemHandler> items;

	private LoomItems(PowerLoomBlockEntity block) {
		items = LazyOptional.of(() -> new SidedInvWrapper(block.loom.storage, null));
	}

	static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
		if (event.getObject() instanceof PowerLoomBlockEntity block) {
			LoomItems items = new LoomItems(block);
			event.addCapability(WarpWeft.id("items"), items);
			event.addListener(items.items::invalidate);
		}
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
		return ForgeCapabilities.ITEM_HANDLER.orEmpty(capability, items);
	}
}
