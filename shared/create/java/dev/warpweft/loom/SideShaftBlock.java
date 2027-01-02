package dev.warpweft.loom;

import dev.warpweft.version.VersionedKineticBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** A machine with a front, and a shaft through its left and right side. */
public abstract class SideShaftBlock extends VersionedKineticBlock {

	protected SideShaftBlock(Properties properties) {
		super(properties);
	}

	/** Lines up with a shaft next to it, if there is one. Other than that, the front is on the player's side. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction front = context.getHorizontalDirection()
			.getOpposite();
		Direction shaft = getPreferredHorizontalFacing(context);
		if (shaft != null && shaft.getAxis() == front.getAxis() && !context.isSecondaryUseActive())
			front = front.getClockWise();
		return defaultBlockState().setValue(HORIZONTAL_FACING, front);
	}

	@Override
	public Axis getRotationAxis(BlockState state) {
		return state.getValue(HORIZONTAL_FACING)
			.getClockWise()
			.getAxis();
	}

	@Override
	public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
		return face.getAxis() == getRotationAxis(state);
	}
}
