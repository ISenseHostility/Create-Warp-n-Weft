package dev.warpweft.version;

import com.mojang.serialization.Codec;

import dev.warpweft.ModContent;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.world.item.ItemStack;

/** How items remember things, which is written differently in other versions of Minecraft. */
public final class ItemData {

	/** Also for empty stacks. */
	public static final Codec<ItemStack> STACK_CODEC = ItemStack.OPTIONAL_CODEC;

	private ItemData() {}

	/** Whether these can be in one stack. */
	public static boolean isSame(ItemStack a, ItemStack b) {
		return ItemStack.isSameItemSameComponents(a, b);
	}

	public static CardChain getCards(ItemStack stack) {
		return stack.getOrDefault(ModContent.CARDS_DATA.get(), CardChain.BLANK);
	}

	public static void setCards(ItemStack stack, CardChain cards) {
		stack.set(ModContent.CARDS_DATA.get(), cards);
	}

	public static Weave getWeave(ItemStack stack) {
		return stack.getOrDefault(ModContent.WEAVE_DATA.get(), Weave.PLAIN);
	}

	public static ItemStack cloth(Weave weave) {
		ItemStack stack = new ItemStack(ModContent.WOVEN_CLOTH.get());
		stack.set(ModContent.WEAVE_DATA.get(), weave);
		return stack;
	}
}
