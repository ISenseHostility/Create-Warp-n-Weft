package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.warpweft.loom.JacquardHeadBlock;
import dev.warpweft.loom.JacquardHeadBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Draws the cards and the hooks. */
public class HeadRenderer extends SafeBlockEntityRenderer<JacquardHeadBlockEntity> {

	public HeadRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	protected void renderSafe(JacquardHeadBlockEntity head, float partialTicks, PoseStack ms, MultiBufferSource buffer,
		int light, int overlay) {
		HeadShapes.View view = HeadShapes.View.of(head, partialTicks);
		ms.pushPose();
		LoomShapes.faceFront(ms, head.getBlockState()
			.getValue(JacquardHeadBlock.FACING));
		HeadShapes.drawParts(view,
			new VertexCorners(buffer.getBuffer(RenderType.entityCutoutNoCull(Textures.PARTS)), ms.last(), light, overlay));
		if (view.cards() != null)
			HeadShapes.drawCards(view,
				new VertexCorners(buffer.getBuffer(RenderType.entityCutoutNoCull(Textures.GENERATED.cards(view.cards()))),
					ms.last(), light, overlay));
		ms.popPose();
	}
}
