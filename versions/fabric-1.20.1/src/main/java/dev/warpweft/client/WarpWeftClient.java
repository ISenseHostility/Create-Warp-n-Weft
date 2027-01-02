package dev.warpweft.client;

import dev.warpweft.ModContent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/** Only loaded in the game itself, never on a dedicated server. */
public class WarpWeftClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		BlockEntityRenderers.register(ModContent.POWER_LOOM_BE.get(), LoomRenderer::new);
		BlockEntityRenderers.register(ModContent.JACQUARD_HEAD_BE.get(), HeadRenderer::new);
		BlockEntityRenderers.register(ModContent.CARD_READER_BE.get(), ReaderRenderer::new);
		BlockEntityRenderers.register(ModContent.WOVEN_CLOTH_BE.get(), ClothRenderer::new);
		BuiltinItemRendererRegistry.INSTANCE.register(ModContent.WOVEN_CLOTH.get(),
			(stack, context, ms, buffer, light, overlay) -> ClothRenderer.renderItem(stack, ms, buffer, light, overlay));
		MenuScreens.register(ModContent.LOOM_MENU.get(), LoomScreen::new);
		Setup.run();
	}
}
