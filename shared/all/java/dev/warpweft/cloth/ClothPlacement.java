package dev.warpweft.cloth;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Where cloth can hang, and which way it faces. */
public final class ClothPlacement {

	/** Whether it hangs on a wall or lies on a floor or ceiling. */
	public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
	/** The side people look at on a wall. On a floor or ceiling, where the top of the picture is. */
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

	private static final Map<Direction, VoxelShape> SHAPES = Map.of(Direction.UP, Block.box(0, 0, 0, 16, 1, 16),
		Direction.DOWN, Block.box(0, 15, 0, 16, 16, 16), Direction.NORTH, Block.box(0, 0, 15, 16, 16, 16),
		Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 1), Direction.WEST, Block.box(15, 0, 0, 16, 16, 16), Direction.EAST,
		Block.box(0, 0, 0, 1, 16, 16));

	private ClothPlacement() {}

	/** The first place that works, starting with where the player looks. Returns null if there isn't any. */
	public static BlockState find(BlockState state, BlockPlaceContext context) {
		for (Direction look : context.getNearestLookingDirections()) {
			BlockState candidate = look.getAxis() == Axis.Y
				? state.setValue(FACE, look == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR)
					.setValue(FACING, context.getHorizontalDirection())
				: state.setValue(FACE, AttachFace.WALL)
					.setValue(FACING, look.getOpposite());
			if (holds(candidate, context.getLevel(), context.getClickedPos()))
				return candidate;
		}
		return null;
	}

	/** Whether there is something behind the cloth. */
	public static boolean holds(BlockState state, LevelReader level, BlockPos pos) {
		Direction front = front(state);
		BlockPos behind = pos.relative(front.getOpposite());
		return level.getBlockState(behind)
			.isFaceSturdy(level, behind, front);
	}

	/** The side people look at. */
	public static Direction front(BlockState state) {
		return switch (state.getValue(FACE)) {
			case FLOOR -> Direction.UP;
			case CEILING -> Direction.DOWN;
			case WALL -> state.getValue(FACING);
		};
	}

	public static VoxelShape shape(BlockState state) {
		return SHAPES.get(front(state));
	}
}
