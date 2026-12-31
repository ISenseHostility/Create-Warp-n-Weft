package dev.warpweft.version;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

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
	protected void write(CompoundTag tag, boolean clientPacket) {
		save(new TagSave(tag));
		super.write(tag, clientPacket);
	}

	@Override
	protected void read(CompoundTag tag, boolean clientPacket) {
		super.read(tag, clientPacket);
		load(new TagSave(tag));
	}

	/** For schematics. */
	@Override
	public void writeSafe(CompoundTag tag) {
		super.writeSafe(tag);
		saveForSchematics(new TagSave(tag));
	}
}
