package dev.warpweft.loom;

import com.zurrtum.create.AllItems;
import com.zurrtum.create.foundation.block.IBE;

import dev.warpweft.ModContent;
import dev.warpweft.version.VersionedKineticBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/** Weaves cloth while a shaft on its left or right turns. */
public class PowerLoomBlock extends VersionedKineticBlock implements IBE<PowerLoomBlockEntity>, WorldlyContainerHolder {

	public PowerLoomBlock(Properties properties) {
		super(properties);
	}

	/** For the loom and the head. */
	public static Properties machineProperties() {
		return Properties.of()
			.mapColor(MapColor.PODZOL)
			.strength(1.5f, 6)
			.sound(SoundType.WOOD)
			.noOcclusion();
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

	@Override
	protected InteractionResult onUse(Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (player.getItemInHand(hand)
			.is(AllItems.WRENCH))
			return InteractionResult.PASS;
		return onBlockEntityUse(level, pos, loom -> Interactions.useLoom(loom, player, hand));
	}

	/** For hoppers, and on Fabric also for everything else that moves items. */
	@Override
	public WorldlyContainer getContainer(BlockState state, LevelAccessor level, BlockPos pos) {
		return getBlockEntityOptional(level, pos).map(block -> block.loom.storage)
			.orElse(null);
	}

	@Override
	public Class<PowerLoomBlockEntity> getBlockEntityClass() {
		return PowerLoomBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends PowerLoomBlockEntity> getBlockEntityType() {
		return ModContent.POWER_LOOM_BE.get();
	}
}
