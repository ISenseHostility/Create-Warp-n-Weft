package dev.warpweft.card;

import dev.warpweft.version.ItemData;
import dev.warpweft.version.VersionedItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A loop of punch cards. Use it to punch holes, or put it in a Jacquard Head. */
public class CardChainItem extends VersionedItem {

	public CardChainItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide())
			CardEditor.open.accept(hand, ItemData.getCards(stack));
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	protected Component describe(ItemStack stack) {
		return CardEditor.describe(ItemData.getCards(stack));
	}
}
