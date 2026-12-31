package dev.warpweft.gametest;

import java.util.List;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlock;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.zurrtum.create.content.logistics.funnel.FunnelBlock;
import com.zurrtum.create.content.schematics.requirement.ItemRequirement;
import com.zurrtum.create.content.schematics.requirement.ItemRequirement.StackRequirement;
import com.zurrtum.create.foundation.utility.BlockHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Things from Create that the tests need. */
final class Machines {

	private Machines() {}

	static void placeMotor(TestRoom room, BlockPos pos, Direction facing, int rpm) {
		room.setBlock(pos, AllBlocks.CREATIVE_MOTOR.defaultBlockState()
			.setValue(CreativeMotorBlock.FACING, facing));
		room.blockEntity(pos, CreativeMotorBlockEntity.class).generatedSpeed.setValue(rpm);
	}

	/** @param facing away from the block it is on */
	static void placeFunnel(TestRoom room, BlockPos pos, Direction facing, boolean takesItemsOut) {
		room.setBlock(pos, AllBlocks.ANDESITE_FUNNEL.defaultBlockState()
			.setValue(FunnelBlock.FACING, facing)
			.setValue(FunnelBlock.EXTRACTING, takesItemsOut));
	}

	/** Returns what didn't fit. */
	static ItemStack putInFunnel(TestRoom room, BlockPos pos, ItemStack stack) {
		return FunnelBlock.tryInsert(room.helper()
			.getLevel(),
			room.helper()
				.absolutePos(pos),
			stack, false);
	}

	/** What a belt does with an item at its end. Returns what didn't fit. */
	static ItemStack putInFromBelt(TestRoom room, BlockPos pos, ItemStack stack, Direction movement) {
		return BlockEntityBehaviour.get(room.helper()
			.getLevel(),
			room.helper()
				.absolutePos(pos),
			DirectBeltInputBehaviour.TYPE)
			.handleInsertion(stack, movement, false);
	}

	/**
	 * Builds a copy of a block, the way a Schematicannon does it. Returns whether that worked with this item. It has to be
	 * the only thing that the block needs.
	 */
	static boolean buildFromSchematic(TestRoom room, BlockPos original, BlockPos copy, ItemStack item) {
		BlockState state = room.getBlock(original);
		BlockEntity blockEntity = room.blockEntity(original, BlockEntity.class);
		CompoundTag data = VersionedTests.schematicData(blockEntity);
		List<StackRequirement> needed = ItemRequirement.of(state, VersionedTests.fromSchematic(blockEntity, data))
			.getRequiredItems();
		TestRoom.checkEquals(needed.size(), 1, "kinds of items for " + state);
		if (!needed.get(0)
			.matches(item))
			return false;
		BlockHelper.placeSchematicBlock(room.helper()
			.getLevel(), state,
			room.helper()
				.absolutePos(copy),
			needed.get(0).stack, data);
		return true;
	}

	static ItemStack wrench() {
		return new ItemStack(AllItems.WRENCH);
	}
}
