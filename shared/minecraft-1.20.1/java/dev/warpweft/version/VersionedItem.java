package dev.warpweft.version;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** An item with a line below its name, which is written differently in other versions of Minecraft. */
public abstract class VersionedItem extends Item {

	protected VersionedItem(Properties properties) {
		super(properties);
	}

	protected abstract Component describe(ItemStack stack);

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		tooltip.add(describe(stack));
	}
}
