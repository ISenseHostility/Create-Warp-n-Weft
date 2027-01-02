package dev.warpweft.client;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.warpweft.reader.CardReaderBlock;
import dev.warpweft.reader.CardReaderBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Draws the shaft, the cards, the needles and the bar on top. */
public class ReaderRenderer implements BlockEntityRenderer<CardReaderBlockEntity, ReaderRenderer.RenderState> {

	/** Everything that is needed to draw the reader. The game does that later. */
	public static class RenderState extends BlockEntityRenderState {
		private SuperByteBufferRenderState shaft;
		private ReaderShapes.View reader;
		private Direction facing;
		private @Nullable Identifier cards;
	}

	public ReaderRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public RenderState createRenderState() {
		return new RenderState();
	}

	@Override
	public void extractRenderState(CardReaderBlockEntity block, RenderState state, float partialTicks, Vec3 camera,
		@Nullable CrumblingOverlay crumbling) {
		Level level = SmartBlockEntityRenderer.extractBase(block, state, crumbling);
		state.shaft = LoomRenderer.extractShaft(block, level, state.lightCoords);
		state.reader = ReaderShapes.View.of(block.reading, partialTicks);
		state.facing = block.getBlockState()
			.getValue(CardReaderBlock.HORIZONTAL_FACING);
		HeadShapes.View loop = state.reader.loop();
		state.cards = loop.cards() == null ? null : Textures.GENERATED.cards(loop.cards());
	}

	@Override
	public void submit(RenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		state.shaft.submit(ms, collector);
		ReaderShapes.View reader = state.reader;
		ms.pushPose();
		LoomShapes.faceFront(ms, state.facing);
		Shapes.submit(corners -> ReaderShapes.drawParts(reader, corners), Textures.PARTS, ms, collector, state.lightCoords,
			OverlayTexture.NO_OVERLAY);
		if (state.cards != null)
			Shapes.submit(corners -> HeadShapes.drawCards(reader.loop(), corners), state.cards, ms, collector,
				state.lightCoords, OverlayTexture.NO_OVERLAY);
		ms.popPose();
	}
}
