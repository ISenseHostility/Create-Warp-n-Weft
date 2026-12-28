package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.warpweft.cloth.WovenClothBlockEntity;
import dev.warpweft.version.ItemData;
import dev.warpweft.weave.Weave;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

/** Draws cloth, both in the world and as an item. */
public class ClothRenderer extends SafeBlockEntityRenderer<WovenClothBlockEntity> {

	public ClothRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	protected void renderSafe(WovenClothBlockEntity cloth, float partialTicks, PoseStack ms, MultiBufferSource buffer,
		int light, int overlay) {
		ms.pushPose();
		ClothShapes.turn(ms, cloth.getBlockState());
		render(cloth.getWeave(), ClothShapes.WALL_BACK, ClothShapes.WALL_FRONT, ms, buffer, light, overlay);
		ms.popPose();
	}

	public static void renderItem(ItemStack stack, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		render(ItemData.getWeave(stack), ClothShapes.ITEM_BACK, ClothShapes.ITEM_FRONT, ms, buffer, light, overlay);
	}

	private static void render(Weave weave, float back, float front, PoseStack ms, MultiBufferSource buffer, int light,
		int overlay) {
		ClothShapes.draw(back, front,
			new VertexCorners(buffer.getBuffer(RenderType.entityCutoutNoCull(Textures.GENERATED.cloth(weave))), ms.last(),
				light, overlay));
	}
}
