package dev.warpweft.card;

import java.util.function.Consumer;

import dev.warpweft.version.ItemData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** A loop of punch cards. Use it to punch holes, or put it in a Jacquard Head. */
public class CardChainItem extends Item {

	public CardChainItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide())
			CardEditor.open.accept(hand, ItemData.getCards(player.getItemInHand(hand)));
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
		TooltipFlag flag) {
		tooltip.accept(CardEditor.describe(ItemData.getCards(stack)));
	}
}
