package dev.warpweft.version;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Saving and loading, which is written differently in other versions of Minecraft. */
public abstract class VersionedBlockEntity extends SmartBlockEntity {

	protected VersionedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected abstract void save(SaveWriter writer);

	protected abstract void load(SaveReader reader);

	/** What schematics remember. Never anything that is worth items, because a schematic can be built many times. */
	protected void saveForSchematics(SaveWriter writer) {}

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

	/** For schematics. */
	@Override
	public void writeSafe(ValueOutput output) {
		super.writeSafe(output);
		saveForSchematics(new ValueWriter(output));
	}
}
