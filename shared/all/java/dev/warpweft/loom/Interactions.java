package dev.warpweft.loom;

import dev.warpweft.Platform;
import dev.warpweft.card.CardSwap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** What happens when someone right-clicks the blocks of the loom. */
public final class Interactions {

	private Interactions() {}

	/** Spools go into the loom. Anything else opens its screen. */
	public static InteractionResult useLoom(PowerLoomBlockEntity block, Player player, InteractionHand hand) {
		Level level = block.getLevel();
		ItemStack held = player.getItemInHand(hand);
		if (ThreadSpoolItem.colorOf(held) != null) {
			if (level.isClientSide())
				return InteractionResult.SUCCESS;
			ItemStack rest = held.copy();
			block.loom.storage.insertThread(rest);
			if (rest.getCount() < held.getCount()) {
				if (!player.getAbilities().instabuild)
					player.setItemInHand(hand, rest);
				level.playSound(null, block.getBlockPos(), SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.6f, 1.2f);
				return InteractionResult.SUCCESS;
			}
		}
		if (hand != InteractionHand.MAIN_HAND)
			return InteractionResult.PASS;
		if (player instanceof ServerPlayer serverPlayer)
			Platform.openLoom(serverPlayer, block);
		return InteractionResult.SUCCESS;
	}

	/** Cards go into the head, and an empty hand takes them out again. */
	public static InteractionResult useHead(JacquardHeadBlockEntity head, Player player, InteractionHand hand) {
		return CardSwap.use(head.getLevel(), head.getBlockPos(), head.getCards(), head::setCards, player, hand);
	}
}
