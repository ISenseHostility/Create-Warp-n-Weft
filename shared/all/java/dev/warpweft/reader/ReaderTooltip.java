package dev.warpweft.reader;

import java.util.List;

import dev.warpweft.card.CardEditor;
import dev.warpweft.weave.CardChain;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What you see when you look at a Card Reader through goggles. */
public final class ReaderTooltip {

	private ReaderTooltip() {}

	/** The spaces leave room for the picture of the goggles, like Create does it. */
	public static void add(List<Component> tooltip, CardReading reading) {
		tooltip.add(Component.literal("    ")
			.append(Component.translatable("block.warpweft.card_reader"))
			.append(":"));
		CardChain cards = reading.slot.getChain();
		if (cards == null) {
			addLine(tooltip, Component.translatable("warpweft.head.no_cards"), ChatFormatting.GOLD);
			return;
		}
		addLine(tooltip, CardEditor.describe(cards)
			.copy(), ChatFormatting.GRAY);
		addLine(tooltip, Component.translatable("warpweft.head.card", reading.getCard() + 1, cards.size()),
			ChatFormatting.GRAY);
		addLine(tooltip, Component.translatable("warpweft.reader.signal", reading.getSignal()), ChatFormatting.GRAY);
	}

	private static void addLine(List<Component> tooltip, MutableComponent line, ChatFormatting color) {
		tooltip.add(Component.literal("     ")
			.append(line.withStyle(color)));
	}
}
