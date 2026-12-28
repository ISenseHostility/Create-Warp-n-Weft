package dev.warpweft.loom;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Thread in one color. There is an item for each of the 16. */
public class ThreadSpoolItem extends Item {

	private final DyeColor color;

	public ThreadSpoolItem(DyeColor color, Properties properties) {
		super(properties);
		this.color = color;
	}

	/** The color of the thread, or null if this isn't a spool of thread. */
	public static DyeColor colorOf(ItemStack stack) {
		return stack.getItem() instanceof ThreadSpoolItem spool ? spool.color : null;
	}
}
