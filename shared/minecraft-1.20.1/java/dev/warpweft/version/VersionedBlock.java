package dev.warpweft.version;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/** The parts of this mod's blocks that are written differently in other versions of Minecraft. */
public abstract class VersionedBlock extends Block {

	protected VersionedBlock(Properties properties) {
		super(properties);
	}

	/** Someone right-clicked the block, with or without something in their hand. */
	protected abstract InteractionResult onUse(Level level, BlockPos pos, Player player, InteractionHand hand);

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
		BlockHitResult hit) {
		return onUse(level, pos, player, hand);
	}

	@Override
	public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
		return getPickedItem(level, pos);
	}

	/** What you get if you use the pick block key on it. */
	protected ItemStack getPickedItem(BlockGetter level, BlockPos pos) {
		return new ItemStack(this);
	}

	@Override
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return false;
	}
}
