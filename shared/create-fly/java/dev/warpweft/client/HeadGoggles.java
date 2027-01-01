package dev.warpweft.client;

import java.util.List;

import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.TooltipBehaviour;

import dev.warpweft.loom.HeadTooltip;
import dev.warpweft.loom.JacquardHeadBlockEntity;
import net.minecraft.network.chat.Component;

/** What you see when you look at a Jacquard Head through goggles. */
class HeadGoggles extends TooltipBehaviour<JacquardHeadBlockEntity> implements IHaveGoggleInformation {

	HeadGoggles(JacquardHeadBlockEntity block) {
		super(block);
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		HeadTooltip.add(tooltip, blockEntity);
		return true;
	}
}
