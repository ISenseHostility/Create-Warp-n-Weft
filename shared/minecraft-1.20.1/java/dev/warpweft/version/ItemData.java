package dev.warpweft.version;

import com.mojang.serialization.Codec;

import dev.warpweft.ModContent;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

/** How items remember things, which is written differently in other versions of Minecraft. */
public final class ItemData {

	/** Also for empty stacks. */
	public static final Codec<ItemStack> STACK_CODEC = ItemStack.CODEC;

	private static final String CARDS = "Cards";
	private static final String WEAVE = "Weave";

	private ItemData() {}

	/** Whether these can be in one stack. */
	public static boolean isSame(ItemStack a, ItemStack b) {
		return ItemStack.isSameItemSameTags(a, b);
	}

	public static CardChain getCards(ItemStack stack) {
		return get(stack, CARDS, CardChain.CODEC, CardChain.BLANK);
	}

	public static void setCards(ItemStack stack, CardChain cards) {
		set(stack, CARDS, CardChain.CODEC, cards);
	}

	public static Weave getWeave(ItemStack stack) {
		return get(stack, WEAVE, Weave.CODEC, Weave.PLAIN);
	}

	public static ItemStack cloth(Weave weave) {
		ItemStack stack = new ItemStack(ModContent.WOVEN_CLOTH.get());
		set(stack, WEAVE, Weave.CODEC, weave);
		return stack;
	}

	private static <T> T get(ItemStack stack, String name, Codec<T> codec, T fallback) {
		CompoundTag tag = stack.getTag();
		return tag != null && tag.contains(name) ? codec.parse(NbtOps.INSTANCE, tag.get(name))
			.result()
			.orElse(fallback) : fallback;
	}

	private static <T> void set(ItemStack stack, String name, Codec<T> codec, T value) {
		codec.encodeStart(NbtOps.INSTANCE, value)
			.result()
			.ifPresent(encoded -> stack.addTagElement(name, encoded));
	}
}
