package dev.warpweft.client;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.warpweft.cloth.WovenClothBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Draws cloth in the world. */
public class ClothRenderer implements BlockEntityRenderer<WovenClothBlockEntity, ClothRenderer.RenderState> {

	/** Everything that is needed to draw the cloth. The game does that later. */
	public static class RenderState extends BlockEntityRenderState {
		private BlockState cloth;
		private Identifier texture;
	}

	public ClothRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public RenderState createRenderState() {
		return new RenderState();
	}

	@Override
	public void extractRenderState(WovenClothBlockEntity cloth, RenderState state, float partialTicks, Vec3 camera,
		@Nullable CrumblingOverlay crumbling) {
		SmartBlockEntityRenderer.extractBase(cloth, state, crumbling);
		state.cloth = cloth.getBlockState();
		state.texture = Textures.GENERATED.cloth(cloth.getWeave());
	}

	@Override
	public void submit(RenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		ms.pushPose();
		ClothShapes.turn(ms, state.cloth);
		Shapes.submit(corners -> ClothShapes.draw(ClothShapes.WALL_BACK, ClothShapes.WALL_FRONT, corners), state.texture, ms,
			collector, state.lightCoords, OverlayTexture.NO_OVERLAY);
		ms.popPose();
	}
}
