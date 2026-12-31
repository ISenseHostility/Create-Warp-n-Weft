package dev.warpweft.cloth;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import dev.warpweft.ModContent;
import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import dev.warpweft.version.VersionedBlockEntity;
import dev.warpweft.weave.Weave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Remembers the pattern of a cloth. */
public class WovenClothBlockEntity extends VersionedBlockEntity {

	private Weave weave = Weave.PLAIN;

	public WovenClothBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.WOVEN_CLOTH_BE.get(), pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

	/** Cloth has no collision, and Create Fabric can lose blocks without it when you look straight ahead. */
	@Override
	protected AABB createRenderBoundingBox() {
		return new AABB(worldPosition);
	}

	public Weave getWeave() {
		return weave;
	}

	public void setWeave(Weave weave) {
		this.weave = weave;
		notifyUpdate();
	}

	@Override
	protected void save(SaveWriter writer) {
		writer.put("Weave", Weave.CODEC, weave);
	}

	@Override
	protected void load(SaveReader reader) {
		weave = reader.get("Weave", Weave.CODEC, Weave.PLAIN);
	}

	/** Building it takes a cloth with the same picture. */
	@Override
	protected void saveForSchematics(SaveWriter writer) {
		save(writer);
	}
}
