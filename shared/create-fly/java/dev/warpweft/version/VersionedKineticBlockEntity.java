package dev.warpweft.version;

import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Like {@link VersionedBlockEntity}, for blocks with a shaft. */
public abstract class VersionedKineticBlockEntity extends KineticBlockEntity {

	protected VersionedKineticBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected abstract void save(SaveWriter writer);

	protected abstract void load(SaveReader reader);

	@Override
	protected void write(ValueOutput output, boolean clientPacket) {
		save(new ValueWriter(output));
		super.write(output, clientPacket);
	}

	@Override
	protected void read(ValueInput input, boolean clientPacket) {
		super.read(input, clientPacket);
		load(new ValueReader(input));
	}
}
