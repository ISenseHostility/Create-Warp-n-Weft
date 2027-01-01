package dev.warpweft.loom;

import java.util.List;

import dev.warpweft.card.CardEditor;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** What you see when you look at a Jacquard Head through goggles. */
public final class HeadTooltip {

	private HeadTooltip() {}

	/** The spaces leave room for the picture of the goggles, like Create does it. */
	public static void add(List<Component> tooltip, JacquardHeadBlockEntity head) {
		tooltip.add(Component.literal("    ")
			.append(Component.translatable("block.warpweft.jacquard_head"))
			.append(":"));
		Loom loom = head.findLoom();
		if (loom == null)
			addLine(tooltip, Component.translatable("warpweft.head.no_loom")
				.withStyle(ChatFormatting.GOLD));
		CardChain cards = head.getChain();
		if (cards == null) {
			addLine(tooltip, Component.translatable("warpweft.head.no_cards")
				.withStyle(ChatFormatting.GOLD));
			return;
		}
		addLine(tooltip, CardEditor.describe(cards));
		if (loom != null)
			addLine(tooltip, Component.translatable("warpweft.head.card", loom.getRowsWoven() % Weave.SIZE % cards.size() + 1,
				cards.size())
				.withStyle(ChatFormatting.GRAY));
	}

	private static void addLine(List<Component> tooltip, Component line) {
		tooltip.add(Component.literal("     ")
			.append(line));
	}
}
