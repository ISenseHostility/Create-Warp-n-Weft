package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.warpweft.reader.CardReaderBlock;
import dev.warpweft.reader.CardReaderBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Draws the shaft, the cards, the needles and the bar on top. */
public class ReaderRenderer extends SafeBlockEntityRenderer<CardReaderBlockEntity> {

	public ReaderRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	protected void renderSafe(CardReaderBlockEntity block, float partialTicks, PoseStack ms, MultiBufferSource buffer,
		int light, int overlay) {
		LoomRenderer.drawShaft(block, ms, buffer, light);

		ReaderShapes.View view = ReaderShapes.View.of(block.reading, partialTicks);
		ms.pushPose();
		LoomShapes.faceFront(ms, block.getBlockState()
			.getValue(CardReaderBlock.HORIZONTAL_FACING));
		ReaderShapes.drawParts(view,
			new VertexCorners(buffer.getBuffer(RenderType.entityCutoutNoCull(Textures.PARTS)), ms.last(), light, overlay));
		if (view.loop()
			.cards() != null)
			HeadShapes.drawCards(view.loop(),
				new VertexCorners(buffer.getBuffer(RenderType.entityCutoutNoCull(Textures.GENERATED.cards(view.loop()
					.cards()))), ms.last(), light, overlay));
		ms.popPose();
	}
}
