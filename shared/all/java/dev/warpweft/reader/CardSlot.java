package dev.warpweft.reader;

import java.util.function.BooleanSupplier;

import dev.warpweft.ModContent;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.CardChain;
import net.minecraft.core.Direction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;

/**
 * The chain in a Card Reader. Hoppers, funnels and belts can only take it out after all of its cards were read, so they
 * can bring one chain after another.
 */
public class CardSlot extends SimpleContainer implements WorldlyContainer {

	private static final int[] SLOTS = { 0 };

	private final BooleanSupplier isFinished;
	private final Runnable onChanged;
	private boolean isLoading;
	/** Null if there are no cards. Kept here, because it takes some work to find out what is on an item. */
	private CardChain chain;

	CardSlot(BooleanSupplier isFinished, Runnable onChanged) {
		super(SLOTS.length);
		this.isFinished = isFinished;
		this.onChanged = onChanged;
	}

	public ItemStack getCards() {
		return getItem(0);
	}

	/** What is on the cards, or null if there are none. */
	public CardChain getChain() {
		return chain;
	}

	@Override
	public void setChanged() {
		super.setChanged();
		chain = getCards().isEmpty() ? null : ItemData.getCards(getCards());
		if (!isLoading)
			onChanged.run();
	}

	void loadCards(ItemStack cards) {
		isLoading = true;
		setItem(0, cards);
		isLoading = false;
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return getCards().isEmpty() && stack.is(ModContent.CARD_CHAIN.get());
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
		return canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return isFinished.getAsBoolean();
	}
}
