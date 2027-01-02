package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.warpweft.loom.PowerLoomBlock;
import dev.warpweft.loom.PowerLoomBlockEntity;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Draws the shaft, the threads, the shuttle and the cloth. */
public class LoomRenderer extends SafeBlockEntityRenderer<PowerLoomBlockEntity> {

	public LoomRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	protected void renderSafe(PowerLoomBlockEntity block, float partialTicks, PoseStack ms, MultiBufferSource buffer,
		int light, int overlay) {
		drawShaft(block, ms, buffer, light);

		LoomShapes.View view = LoomShapes.View.of(block.loom, partialTicks);
		ms.pushPose();
		LoomShapes.faceFront(ms, block.getBlockState()
			.getValue(PowerLoomBlock.HORIZONTAL_FACING));
		LoomShapes.drawParts(view,
			new VertexCorners(buffer.getBuffer(RenderType.entityCutoutNoCull(Textures.PARTS)), ms.last(), light, overlay));
		LoomShapes.drawCloth(view,
			new VertexCorners(buffer.getBuffer(RenderType.entityCutoutNoCull(Textures.GENERATED.cloth(view.plannedCloth()))),
				ms.last(), light, overlay));
		ms.popPose();
	}

	/** The shaft from left to right, for every block that has one. */
	static void drawShaft(KineticBlockEntity block, PoseStack ms, MultiBufferSource buffer, int light) {
		KineticBlockEntityRenderer.standardKineticRotationTransform(
			CachedBuffers.block(KineticBlockEntityRenderer.KINETIC_BLOCK,
				KineticBlockEntityRenderer.shaft(KineticBlockEntityRenderer.getRotationAxisOf(block))),
			block, light)
			.renderInto(ms, buffer.getBuffer(RenderType.solid()));
	}
}
