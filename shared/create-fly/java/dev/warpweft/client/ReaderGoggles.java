package dev.warpweft.client;

import java.util.List;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;

import dev.warpweft.reader.CardReaderBlockEntity;
import dev.warpweft.reader.ReaderTooltip;
import net.minecraft.network.chat.Component;

/** What you see when you look at a Card Reader through goggles. */
class ReaderGoggles extends KineticTooltipBehaviour<CardReaderBlockEntity> {

	ReaderGoggles(CardReaderBlockEntity block) {
		super(block);
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		ReaderTooltip.add(tooltip, blockEntity.reading);
		super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		return true;
	}
}
