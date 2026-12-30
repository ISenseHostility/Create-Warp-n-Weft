package dev.warpweft.loom;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import com.mojang.serialization.Codec;

import dev.warpweft.version.ItemData;
import net.minecraft.core.Direction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/**
 * The spools and the finished cloth in a loom. For hoppers, funnels and belts, thread only goes in and cloth only comes
 * out.
 */
public class LoomStorage extends SimpleContainer implements WorldlyContainer {

	/** One for every color, because each warp thread can have its own. */
	public static final int THREAD_SLOTS = 16;
	/** The slot after the thread. */
	public static final int OUTPUT = THREAD_SLOTS;
	/** Version 0.1.0 had 9 slots for thread and then the output. */
	private static final int OLD_OUTPUT = 9;
	private static final int[] ALL_SLOTS = IntStream.rangeClosed(0, OUTPUT)
		.toArray();

	static final Codec<List<ItemStack>> CODEC = ItemData.STACK_CODEC.listOf();

	private final Runnable onChanged;
	private boolean isLoading;

	public LoomStorage(Runnable onChanged) {
		super(ALL_SLOTS.length);
		this.onChanged = onChanged;
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (!isLoading)
			onChanged.run();
	}

	/** Puts as many of these spools in the loom as possible, and removes them from the stack. */
	public void insertThread(ItemStack stack) {
		// The slots that already have this color come first, to keep room for the others.
		for (boolean isEmpty : new boolean[] { false, true })
			for (int slot = 0; slot < THREAD_SLOTS && !stack.isEmpty(); slot++)
				if (getItem(slot).isEmpty() == isEmpty)
					insert(slot, stack);
	}

	/** Returns whether the cloth fits. */
	boolean insertCloth(ItemStack cloth) {
		insert(OUTPUT, cloth);
		return cloth.isEmpty();
	}

	private void insert(int slot, ItemStack stack) {
		ItemStack present = getItem(slot);
		int space = stack.getMaxStackSize() - present.getCount();
		if (space <= 0 || !present.isEmpty() && !ItemData.isSame(present, stack))
			return;
		int moved = Math.min(space, stack.getCount());
		ItemStack total = stack.copy();
		total.setCount(present.getCount() + moved);
		stack.shrink(moved);
		setItem(slot, total);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot < THREAD_SLOTS && ThreadSpoolItem.colorOf(stack) != null;
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return ALL_SLOTS;
	}

	/** Machines only fill one slot with each color. Otherwise a lot of one color could leave no room for the others. */
	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
		return canPlaceItem(slot, stack) && (!getItem(slot).isEmpty() || !hasThread(ThreadSpoolItem.colorOf(stack)));
	}

	private boolean hasThread(DyeColor color) {
		for (int slot = 0; slot < THREAD_SLOTS; slot++)
			if (ThreadSpoolItem.colorOf(getItem(slot)) == color)
				return true;
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot == OUTPUT;
	}

	List<ItemStack> copyItems() {
		List<ItemStack> items = new ArrayList<>();
		for (int slot : ALL_SLOTS)
			items.add(getItem(slot)
				.copy());
		return items;
	}

	void loadItems(List<ItemStack> items) {
		isLoading = true;
		clearContent();
		boolean isOld = items.size() == OLD_OUTPUT + 1;
		for (int slot = 0; slot < Math.min(items.size(), ALL_SLOTS.length); slot++)
			setItem(isOld && slot == OLD_OUTPUT ? OUTPUT : slot, items.get(slot));
		isLoading = false;
	}
}
