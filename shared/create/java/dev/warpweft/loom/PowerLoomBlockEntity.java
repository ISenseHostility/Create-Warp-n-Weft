package dev.warpweft.loom;

import java.util.List;

import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import dev.warpweft.ModContent;
import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import dev.warpweft.version.VersionedKineticBlockEntity;
import dev.warpweft.weave.CardChain;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.state.BlockState;

/** Connects a {@link Loom} to the shaft and to the head on top. */
public class PowerLoomBlockEntity extends VersionedKineticBlockEntity implements Loom.Surroundings {

	/** Stress per RPM. The same as a millstone. */
	public static final double STRESS_IMPACT = 4;

	public final Loom loom = new Loom(this);

	public PowerLoomBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.POWER_LOOM_BE.get(), pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		super.addBehaviours(behaviours);
		behaviours.add(new DirectBeltInputBehaviour(this));
	}

	@Override
	public void tick() {
		super.tick();
		// In Ponder there is no server, so the loom has to do it by itself.
		loom.tick(!level.isClientSide() || isVirtual());
	}

	@Override
	public CardChain cards() {
		return level != null && level.getBlockEntity(worldPosition.above()) instanceof JacquardHeadBlockEntity head
			? head.getChain()
			: null;
	}

	@Override
	public void onChanged() {
		setChanged();
	}

	@Override
	public void onVisiblyChanged() {
		notifyUpdate();
	}

	@Override
	public void onRowDone(int rowsWoven) {
		level.playSound(null, worldPosition, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.2f,
			rowsWoven % 2 == 0 ? 0.75f : 0.85f);
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		loom.addToGoggles(tooltip);
		super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		return true;
	}

	@Override
	protected void save(SaveWriter writer) {
		loom.save(writer);
	}

	@Override
	protected void load(SaveReader reader) {
		loom.load(reader);
	}

	@Override
	public String getClipboardKey() {
		return "warpweft:loom_colors";
	}

	@Override
	protected boolean saveSettings(SaveWriter writer) {
		loom.saveColors(writer);
		return true;
	}

	@Override
	protected boolean loadSettings(SaveReader reader, boolean simulate) {
		return loom.loadColors(reader, simulate);
	}

	@Override
	public void destroy() {
		super.destroy();
		Containers.dropContents(level, worldPosition, loom.storage);
	}
}
