package dev.warpweft.version;

import com.zurrtum.create.content.equipment.clipboard.ClipboardCloneable;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
		saveSettings(new ValueWriter(output));
	}

	@Override
	public boolean writeToClipboard(ValueOutput output, Direction side) {
		return saveSettings(new ValueWriter(output));
	}

	@Override
	public boolean readFromClipboard(ValueInput input, Player player, Direction side, boolean simulate) {
		return loadSettings(new ValueReader(input), simulate);
	}
}
