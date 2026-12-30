package dev.warpweft.loom;

import dev.warpweft.ModContent;
import dev.warpweft.weave.Weave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Connects a player to a loom while its screen is open. */
public class LoomMenu extends AbstractContainerMenu {

	/** Buttons 0 to 15 are the warp threads. All of them use the color of the spool that the player holds. */
	public static final int BUTTON_SHUTTLE = 16;
	public static final int BUTTON_WHOLE_WARP = 17;

	private static final int THREAD_X = 134;
	private static final int THREAD_Y = 30;
	private static final int THREAD_COLUMNS = 4;
	private static final int OUTPUT_X = 161;
	private static final int OUTPUT_Y = 108;
	private static final int INVENTORY_X = 27;
	private static final int INVENTORY_Y = 146;
	private static final int SLOT_SIZE = 18;
	private static final int FIRST_PLAYER_SLOT = LoomStorage.OUTPUT + 1;

	/** Null if the player's game doesn't know about the loom yet. */
	private final PowerLoomBlockEntity block;

	/** For the player's game, which only gets to know where the loom is. */
	public LoomMenu(int id, Inventory inventory, BlockPos pos) {
		this(id, inventory, inventory.player.level()
			.getBlockEntity(pos) instanceof PowerLoomBlockEntity loom ? loom : null);
	}

	public LoomMenu(int id, Inventory inventory, PowerLoomBlockEntity block) {
		super(ModContent.LOOM_MENU.get(), id);
		this.block = block;
		LoomStorage storage = block == null ? new LoomStorage(() -> {}) : block.loom.storage;
		for (int i = 0; i < LoomStorage.THREAD_SLOTS; i++)
			addSlot(new LoomSlot(storage, i, THREAD_X + i % THREAD_COLUMNS * SLOT_SIZE,
				THREAD_Y + i / THREAD_COLUMNS * SLOT_SIZE));
		addSlot(new LoomSlot(storage, LoomStorage.OUTPUT, OUTPUT_X, OUTPUT_Y));

		for (int i = 0; i < 27; i++)
			addSlot(new Slot(inventory, 9 + i, INVENTORY_X + i % 9 * SLOT_SIZE, INVENTORY_Y + i / 9 * SLOT_SIZE));
		for (int i = 0; i < 9; i++)
			addSlot(new Slot(inventory, i, INVENTORY_X + i * SLOT_SIZE, INVENTORY_Y + 58));
	}

	/** Only takes what the loom can use. */
	private static class LoomSlot extends Slot {
		LoomSlot(LoomStorage storage, int slot, int x, int y) {
			super(storage, slot, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return container.canPlaceItem(getContainerSlot(), stack);
		}
	}

	/** Null if the player's game doesn't know about the loom yet. */
	public Loom getLoom() {
		return block == null ? null : block.loom;
	}

	@Override
	public boolean stillValid(Player player) {
		return block == null || !block.isRemoved() && player.distanceToSqr(Vec3.atCenterOf(block.getBlockPos())) <= 64;
	}

	@Override
	public boolean clickMenuButton(Player player, int button) {
		DyeColor color = ThreadSpoolItem.colorOf(getCarried());
		if (color == null || block == null)
			return false;
		if (button >= 0 && button < Weave.SIZE)
			block.loom.setWarp(button, color);
		else if (button == BUTTON_SHUTTLE)
			block.loom.setShuttle(color);
		else if (button == BUTTON_WHOLE_WARP)
			block.loom.setWholeWarp(color);
		else
			return false;
		return true;
	}

	/** Shift-clicking. */
	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem())
			return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack before = stack.copy();
		boolean moved = index < FIRST_PLAYER_SLOT ? moveItemStackTo(stack, FIRST_PLAYER_SLOT, slots.size(), true)
			: moveItemStackTo(stack, 0, LoomStorage.THREAD_SLOTS, false);
		if (!moved)
			return ItemStack.EMPTY;
		if (stack.isEmpty())
			slot.setByPlayer(ItemStack.EMPTY);
		else
			slot.setChanged();
		slot.onTake(player, stack);
		return before;
	}
}
