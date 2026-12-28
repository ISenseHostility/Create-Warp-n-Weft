package dev.warpweft.card;

import java.util.function.BiConsumer;

import dev.warpweft.weave.CardChain;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

/** What the item for punch cards does, apart from what is written differently in every version. */
public final class CardEditor {

	/** Opens the screen. Only the game itself sets this, because a dedicated server has no screens. */
	public static BiConsumer<InteractionHand, CardChain> open = (hand, cards) -> {};

	private CardEditor() {}

	/** The line below the name of the item. */
	public static Component describe(CardChain cards) {
		return Component.translatable("item.warpweft.card_chain.contents", cards.size(), cards.holes())
			.withStyle(ChatFormatting.GRAY);
	}
}
