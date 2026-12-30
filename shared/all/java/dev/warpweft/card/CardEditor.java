package dev.warpweft.card;

import java.util.function.BiConsumer;

import dev.warpweft.ModContent;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.CardChain;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** What the item for punch cards does, apart from what is written differently in every version. */
public final class CardEditor {

	/** Opens the screen. Only the game itself sets this, because a dedicated server has no screens. */
	public static BiConsumer<InteractionHand, CardChain> open = (hand, cards) -> {};

	private CardEditor() {}

	/** The cards in the player's other hand, to copy them, or null if there are none. */
	public static CardChain inOtherHand(Player player, InteractionHand hand) {
		ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND
			: InteractionHand.MAIN_HAND);
		return other.is(ModContent.CARD_CHAIN.get()) ? ItemData.getCards(other) : null;
	}

	/** The line below the name of the item. */
	public static Component describe(CardChain cards) {
		return Component.translatable("item.warpweft.card_chain.contents", cards.size(), cards.holes())
			.withStyle(ChatFormatting.GRAY);
	}
}
