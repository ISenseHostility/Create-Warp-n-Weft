package dev.warpweft.loom;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.block.IBE;

import dev.warpweft.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/** Weaves cloth while a shaft on its left or right turns. */
public class PowerLoomBlock extends SideShaftBlock implements IBE<PowerLoomBlockEntity>, WorldlyContainerHolder {

	public PowerLoomBlock(Properties properties) {
		super(properties);
	}

	/** For all machines. */
	public static Properties machineProperties() {
		return Properties.of()
			.mapColor(MapColor.PODZOL)
			.strength(1.5f, 6)
			.sound(SoundType.WOOD)
			.noOcclusion();
	}

	@Override
	protected InteractionResult onUse(Level level, BlockPos pos, Player player, InteractionHand hand) {
		if (AllItems.WRENCH.isIn(player.getItemInHand(hand)))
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
