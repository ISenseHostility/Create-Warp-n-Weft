package dev.warpweft.version;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Like {@link VersionedBlockEntity}, for blocks with a shaft. */
public abstract class VersionedKineticBlockEntity extends KineticBlockEntity {

	protected VersionedKineticBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected abstract void save(SaveWriter writer);

	protected abstract void load(SaveReader reader);

	@Override
	protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		save(new TagSave(tag, registries));
		super.write(tag, registries, clientPacket);
	}

	@Override
	protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		super.read(tag, registries, clientPacket);
		load(new TagSave(tag, registries));
	}
}
