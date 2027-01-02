package dev.warpweft.reader;

import com.simibubi.create.foundation.block.IBE;

import dev.warpweft.ModContent;
import dev.warpweft.card.CardSwap;
import dev.warpweft.loom.PowerLoomBlock;
import dev.warpweft.loom.SideShaftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Turns the holes in punch cards into redstone, while a shaft on its left or right turns. */
public class CardReaderBlock extends SideShaftBlock implements IBE<CardReaderBlockEntity>, WorldlyContainerHolder {

	public CardReaderBlock(Properties properties) {
		super(properties);
	}

	/** Redstone that points at it may not go through it, or its own signal would switch off the hoppers on top and below. */
	public static Properties readerProperties() {
		return PowerLoomBlock.machineProperties()
			.isRedstoneConductor((state, level, pos) -> false);
	}

	@Override
	protected InteractionResult onUse(Level level, BlockPos pos, Player player, InteractionHand hand) {
		return onBlockEntityUse(level, pos, block -> CardSwap.use(level, pos, block.reading.slot.getCards(),
			cards -> block.reading.slot.setItem(0, cards), player, hand));
	}

	@Override
	public boolean isSignalSource(BlockState state) {
		return true;
	}

	/**
	 * Only at the front and the back. On the other sides it would also switch off the hoppers and funnels that bring the
	 * cards, and the clutch or gearshift that drives it.
	 */
	@Override
	public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
		if (side.getAxis() != state.getValue(HORIZONTAL_FACING)
			.getAxis())
			return 0;
		return getBlockEntityOptional(level, pos).map(block -> block.reading.getSignal())
			.orElse(0);
	}

	/** For hoppers, and on Fabric also for everything else that moves items. */
	@Override
	public WorldlyContainer getContainer(BlockState state, LevelAccessor level, BlockPos pos) {
		return getBlockEntityOptional(level, pos).map(block -> block.reading.slot)
			.orElse(null);
	}

	@Override
	public Class<CardReaderBlockEntity> getBlockEntityClass() {
		return CardReaderBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends CardReaderBlockEntity> getBlockEntityType() {
		return ModContent.CARD_READER_BE.get();
	}
}
