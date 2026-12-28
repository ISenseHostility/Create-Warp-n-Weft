package dev.warpweft.loom;

import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.foundation.block.IBE;

import dev.warpweft.ModContent;
import dev.warpweft.version.VersionedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Goes on top of a loom and holds the punch cards. It always faces the same way as the loom. */
public class JacquardHeadBlock extends VersionedBlock implements IBE<JacquardHeadBlockEntity>, IWrenchable {

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

	public JacquardHeadBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder.add(FACING));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection()
			.getOpposite());
		return lineUp(state, context.getLevel()
			.getBlockState(context.getClickedPos()
				.below()));
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
		Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
		return direction == Direction.DOWN ? lineUp(state, neighbor) : state;
	}

	private static BlockState lineUp(BlockState state, BlockState below) {
		return below.getBlock() instanceof PowerLoomBlock
			? state.setValue(FACING, below.getValue(PowerLoomBlock.HORIZONTAL_FACING))
			: state;
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected InteractionResult onUse(Level level, BlockPos pos, Player player, InteractionHand hand) {
		return onBlockEntityUse(level, pos, head -> Interactions.useHead(head, player, hand));
	}

	@Override
	public Class<JacquardHeadBlockEntity> getBlockEntityClass() {
		return JacquardHeadBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends JacquardHeadBlockEntity> getBlockEntityType() {
		return ModContent.JACQUARD_HEAD_BE.get();
	}
}
