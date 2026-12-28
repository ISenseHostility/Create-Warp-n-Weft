package dev.warpweft.card;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.warpweft.ModContent;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.CardChain;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * What a player's game sends to the server after punching cards.
 *
 * @param offHand which hand the cards are in
 */
public record PunchedCards(boolean offHand, CardChain cards) {

	public static final Codec<PunchedCards> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.BOOL.fieldOf("off_hand")
		.forGetter(PunchedCards::offHand),
		CardChain.CODEC.fieldOf("cards")
			.forGetter(PunchedCards::cards))
		.apply(i, PunchedCards::new));

	/** Only changes cards that the player really holds. Reading the message already checked the cards themselves. */
	public void apply(Player player) {
		ItemStack stack = player.getItemInHand(offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
		if (!stack.is(ModContent.CARD_CHAIN.get()) || ItemData.getCards(stack)
			.equals(cards))
			return;
		ItemData.setCards(stack, cards);
		player.level()
			.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 1);
	}
}
