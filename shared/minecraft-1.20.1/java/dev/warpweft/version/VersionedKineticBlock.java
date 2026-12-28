package dev.warpweft.version;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/** Like {@link VersionedBlock}, for blocks with a shaft. */
public abstract class VersionedKineticBlock extends HorizontalKineticBlock {

	protected VersionedKineticBlock(Properties properties) {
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
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return false;
	}
}
