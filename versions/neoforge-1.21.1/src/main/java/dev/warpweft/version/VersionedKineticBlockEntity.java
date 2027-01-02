package dev.warpweft.version;

import com.simibubi.create.content.equipment.clipboard.ClipboardCloneable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Like {@link VersionedBlockEntity}, for blocks with a shaft. */
public abstract class VersionedKineticBlockEntity extends KineticBlockEntity implements ClipboardCloneable {

	protected VersionedKineticBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected abstract void save(SaveWriter writer);

	protected abstract void load(SaveReader reader);

	/**
	 * What a player chose. Schematics and clipboards copy this, so it can't be anything that is worth items.
	 *
	 * @return whether this block has something to copy
	 */
	protected abstract boolean saveSettings(SaveWriter writer);

	/**
	 * Takes over what is on a clipboard.
	 *
	 * @param simulate if this should only find out whether that is possible
	 * @return whether there is something on it for this block
	 */
	protected abstract boolean loadSettings(SaveReader reader, boolean simulate);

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

	/** For schematics. */
	@Override
	public void writeSafe(CompoundTag tag, HolderLookup.Provider registries) {
		super.writeSafe(tag, registries);
		saveSettings(new TagSave(tag, registries));
	}

	@Override
	public boolean writeToClipboard(HolderLookup.Provider registries, CompoundTag tag, Direction side) {
		return saveSettings(new TagSave(tag, registries));
	}

	@Override
	public boolean readFromClipboard(HolderLookup.Provider registries, CompoundTag tag, Player player, Direction side,
		boolean simulate) {
		return loadSettings(new TagSave(tag, registries), simulate);
	}
}
