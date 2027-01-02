package dev.warpweft.card;

import java.util.function.Consumer;

import dev.warpweft.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** What happens when someone right-clicks a block that holds punch cards. */
public final class CardSwap {

	private CardSwap() {}

	/**
	 * Cards go into the block, and an empty hand takes them out again.
	 *
	 * @param cards what is in the block now
	 * @param setCards puts other cards in the block, or none
	 */
	public static InteractionResult use(Level level, BlockPos pos, ItemStack cards, Consumer<ItemStack> setCards,
		Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		boolean takes = held.isEmpty() && hand == InteractionHand.MAIN_HAND && !cards.isEmpty();
		if (!takes && !held.is(ModContent.CARD_CHAIN.get()))
			return InteractionResult.PASS;
		if (!level.isClientSide()) {
			setCards.accept(held.copy());
			player.setItemInHand(hand, cards);
			level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1, takes ? 1.1f : 0.8f);
		}
		return InteractionResult.SUCCESS;
	}
}
