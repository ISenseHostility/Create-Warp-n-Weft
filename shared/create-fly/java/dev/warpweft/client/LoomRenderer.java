package dev.warpweft.client;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;

import dev.warpweft.loom.PowerLoomBlock;
import dev.warpweft.loom.PowerLoomBlockEntity;
import dev.warpweft.loom.SideShaftBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Draws the shaft, the threads, the shuttle and the cloth. */
public class LoomRenderer implements BlockEntityRenderer<PowerLoomBlockEntity, LoomRenderer.RenderState> {

	/** Everything that is needed to draw the loom. The game does that later. */
	public static class RenderState extends BlockEntityRenderState {
		private SuperByteBufferRenderState shaft;
		private LoomShapes.View loom;
		private Direction facing;
		private Identifier cloth;
	}

	public LoomRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public RenderState createRenderState() {
		return new RenderState();
	}

	@Override
	public void extractRenderState(PowerLoomBlockEntity block, RenderState state, float partialTicks, Vec3 camera,
		@Nullable CrumblingOverlay crumbling) {
		Level level = SmartBlockEntityRenderer.extractBase(block, state, crumbling);
		state.shaft = extractShaft(block, level, state.lightCoords);
		state.loom = LoomShapes.View.of(block.loom, partialTicks);
		state.facing = block.getBlockState()
			.getValue(PowerLoomBlock.HORIZONTAL_FACING);
		state.cloth = Textures.GENERATED.cloth(state.loom.plannedCloth());
	}

	/** The shaft from left to right, for every block that has one. */
	static SuperByteBufferRenderState extractShaft(KineticBlockEntity block, Level level, int light) {
		BlockState blockState = block.getBlockState();
		Axis axis = ((SideShaftBlock) blockState.getBlock()).getRotationAxis(blockState);
		return CachedBuffers.block(KineticBlockEntityRenderer.KINETIC_BLOCK, KineticBlockEntityRenderer.shaft(axis))
			.cardinalLighting(level)
			.rotateCentered(KineticBlockEntityRenderer.getAngleForBe(block, block.getBlockPos(), axis),
				Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE))
			.light(light)
			.color(KineticBlockEntityRenderer.getTintColor(block))
			.extractRenderState();
	}

	@Override
	public void submit(RenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		state.shaft.submit(ms, collector);
		LoomShapes.View loom = state.loom;
		ms.pushPose();
		LoomShapes.faceFront(ms, state.facing);
		Shapes.submit(corners -> LoomShapes.drawParts(loom, corners), Textures.PARTS, ms, collector, state.lightCoords,
			OverlayTexture.NO_OVERLAY);
		if (loom.visibleRows() > 0)
			Shapes.submit(corners -> LoomShapes.drawCloth(loom, corners), state.cloth, ms, collector, state.lightCoords,
				OverlayTexture.NO_OVERLAY);
		ms.popPose();
	}
}
