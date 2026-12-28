package dev.warpweft.gametest;

import java.util.List;
import java.util.Objects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The small empty room that a test runs in. Positions count from its corner. */
public record TestRoom(GameTestHelper helper) {

	public void setBlock(BlockPos pos, BlockState state) {
		helper.setBlock(pos, state);
	}

	public void setBlock(BlockPos pos, Block block) {
		helper.setBlock(pos, block);
	}

	public BlockState getBlock(BlockPos pos) {
		return helper.getLevel()
			.getBlockState(helper.absolutePos(pos));
	}

	/** Breaks a block without its own drop, so only what is inside comes out. */
	public void breakBlock(BlockPos pos) {
		helper.destroyBlock(pos);
	}

	public <T extends BlockEntity> T blockEntity(BlockPos pos, Class<T> type) {
		return type.cast(helper.getLevel()
			.getBlockEntity(helper.absolutePos(pos)));
	}

	/** Someone in survival mode. */
	public Player makePlayer(float yaw, ItemStack held) {
		Player player = VersionedTests.makePlayer(helper);
		player.setYRot(yaw);
		player.setItemInHand(InteractionHand.MAIN_HAND, held);
		return player;
	}

	/** Puts the item in the player's hand against a block. */
	public void place(Player player, BlockPos against, Direction side) {
		helper.placeAt(player, player.getMainHandItem(), against, side);
	}

	/** Everything that lies on the ground around this place. */
	public List<ItemStack> droppedItems(BlockPos pos) {
		return helper.getLevel()
			.getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(pos)).inflate(4))
			.stream()
			.map(ItemEntity::getItem)
			.toList();
	}

	public void after(int ticks, Runnable action) {
		helper.runAfterDelay(ticks, action);
	}

	/** Keeps trying until nothing in here fails. */
	public void succeedWhen(Runnable checks) {
		helper.succeedWhen(checks);
	}

	public void succeed() {
		helper.succeed();
	}

	public static void check(boolean isRight, String what) {
		if (!isRight)
			throw VersionedTests.failure(what);
	}

	public static void checkEquals(Object actual, Object expected, String what) {
		check(Objects.equals(actual, expected), "Expected " + what + " to be " + expected + ", but it is " + actual);
	}
}
