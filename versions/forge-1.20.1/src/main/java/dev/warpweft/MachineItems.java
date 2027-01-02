package dev.warpweft;

import java.util.function.Supplier;

import dev.warpweft.loom.PowerLoomBlockEntity;
import dev.warpweft.reader.CardReaderBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

/** Lets funnels, chutes and other mods' machines move items in and out of our machines. */
final class MachineItems implements ICapabilityProvider {

	private final LazyOptional<IItemHandler> items;

	/** The block isn't finished yet when it gets this, so the storage has to wait. */
	private MachineItems(Supplier<WorldlyContainer> storage) {
		items = LazyOptional.of(() -> new SidedInvWrapper(storage.get(), null));
	}

	static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
		Supplier<WorldlyContainer> storage = event.getObject() instanceof PowerLoomBlockEntity loom ? () -> loom.loom.storage
			: event.getObject() instanceof CardReaderBlockEntity reader ? () -> reader.reading.slot : null;
		if (storage == null)
			return;
		MachineItems items = new MachineItems(storage);
		event.addCapability(WarpWeft.id("items"), items);
		event.addListener(items.items::invalidate);
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
		return ForgeCapabilities.ITEM_HANDLER.orEmpty(capability, items);
	}
}
