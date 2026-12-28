package dev.warpweft.client;

import java.util.List;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;

import dev.warpweft.loom.PowerLoomBlockEntity;
import net.minecraft.network.chat.Component;

/** What you see when you look at a loom through goggles. */
class LoomTooltip extends KineticTooltipBehaviour<PowerLoomBlockEntity> {

	LoomTooltip(PowerLoomBlockEntity block) {
		super(block);
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		blockEntity.loom.addToGoggles(tooltip);
		super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		return true;
	}
}
