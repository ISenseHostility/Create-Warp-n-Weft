package dev.warpweft.reader;

import java.util.List;

import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import dev.warpweft.ModContent;
import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import dev.warpweft.version.VersionedKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.state.BlockState;

/** Connects a {@link CardReading} to the shaft and to the redstone around it. */
public class CardReaderBlockEntity extends VersionedKineticBlockEntity implements CardReading.Surroundings {

	/** Stress per RPM. Half of what a loom needs. */
	public static final double STRESS_IMPACT = 2;

	public final CardReading reading = new CardReading(this);

	public CardReaderBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.CARD_READER_BE.get(), pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		super.addBehaviours(behaviours);
		behaviours.add(new DirectBeltInputBehaviour(this));
	}

	@Override
	public void tick() {
		super.tick();
		// In Ponder there is no server, so the reader has to do it by itself.
		reading.tick(!level.isClientSide() || isVirtual());
	}

	@Override
	public void onVisiblyChanged() {
		notifyUpdate();
	}

	@Override
	public void onNextCard() {
		level.playSound(null, worldPosition, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.2f, 1.1f);
	}

	@Override
	public void onSignalChanged() {
		if (!isVirtual())
			level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		ReaderTooltip.add(tooltip, reading);
		super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		return true;
	}

	@Override
	protected void save(SaveWriter writer) {
		reading.save(writer);
	}

	@Override
	protected void load(SaveReader reader) {
		reading.load(reader);
	}

	@Override
	public String getClipboardKey() {
		return "warpweft:card_reader";
	}

	/** The cards are worth items, so there is nothing to copy. */
	@Override
	protected boolean saveSettings(SaveWriter writer) {
		return false;
	}

	@Override
	protected boolean loadSettings(SaveReader reader, boolean simulate) {
		return false;
	}

	@Override
	public void destroy() {
		super.destroy();
		Containers.dropContents(level, worldPosition, reading.slot);
	}
}
