package dev.warpweft.client;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.warpweft.loom.JacquardHeadBlock;
import dev.warpweft.loom.JacquardHeadBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** Draws the cards and the hooks. */
public class HeadRenderer implements BlockEntityRenderer<JacquardHeadBlockEntity, HeadRenderer.RenderState> {

	/** Everything that is needed to draw the head. The game does that later. */
	public static class RenderState extends BlockEntityRenderState {
		private HeadShapes.View head;
		private Direction facing;
		private @Nullable Identifier cards;
	}

	public HeadRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public RenderState createRenderState() {
		return new RenderState();
	}

	@Override
	public void extractRenderState(JacquardHeadBlockEntity head, RenderState state, float partialTicks, Vec3 camera,
		@Nullable CrumblingOverlay crumbling) {
		SmartBlockEntityRenderer.extractBase(head, state, crumbling);
		state.head = HeadShapes.View.of(head, partialTicks);
		state.facing = head.getBlockState()
			.getValue(JacquardHeadBlock.FACING);
		state.cards = state.head.cards() == null ? null : Textures.GENERATED.cards(state.head.cards());
	}

	@Override
	public void submit(RenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		HeadShapes.View head = state.head;
		ms.pushPose();
		LoomShapes.faceFront(ms, state.facing);
		Shapes.submit(corners -> HeadShapes.drawParts(head, corners), Textures.PARTS, ms, collector, state.lightCoords,
			OverlayTexture.NO_OVERLAY);
		if (state.cards != null)
			Shapes.submit(corners -> HeadShapes.drawCards(head, corners), state.cards, ms, collector, state.lightCoords,
				OverlayTexture.NO_OVERLAY);
		ms.popPose();
	}
}
