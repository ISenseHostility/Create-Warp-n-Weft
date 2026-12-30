package dev.warpweft.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/** Things from Create that the tests need. */
final class Machines {

	private Machines() {}

	static void placeMotor(TestRoom room, BlockPos pos, Direction facing, int rpm) {
		room.setBlock(pos, AllBlocks.CREATIVE_MOTOR.getDefaultState()
			.setValue(CreativeMotorBlock.FACING, facing));
		room.blockEntity(pos, CreativeMotorBlockEntity.class).generatedSpeed.setValue(rpm);
	}

	/** @param facing away from the block it is on */
	static void placeFunnel(TestRoom room, BlockPos pos, Direction facing, boolean takesItemsOut) {
		room.setBlock(pos, AllBlocks.ANDESITE_FUNNEL.getDefaultState()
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

	static ItemStack wrench() {
		return AllItems.WRENCH.asStack();
	}
}
