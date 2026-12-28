package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Shows the pattern of the cloth, instead of a normal icon. */
public class ClothItemRenderer extends BlockEntityWithoutLevelRenderer {

	private ClothItemRenderer() {
		super(Minecraft.getInstance()
			.getBlockEntityRenderDispatcher(),
			Minecraft.getInstance()
				.getEntityModels());
	}

	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack ms, MultiBufferSource buffer, int light,
		int overlay) {
		ClothRenderer.renderItem(stack, ms, buffer, light, overlay);
	}

	/** Makes the renderer when it is needed for the first time. Before that, the game isn't ready for it. */
	public static class Extensions implements IClientItemExtensions {

		private ClothItemRenderer renderer;

		@Override
		public BlockEntityWithoutLevelRenderer getCustomRenderer() {
			if (renderer == null)
				renderer = new ClothItemRenderer();
			return renderer;
		}
	}
}
