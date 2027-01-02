package dev.warpweft.client;

import dev.warpweft.ModContent;
import dev.warpweft.WarpWeft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Only loaded in the game itself, never on a dedicated server. */
@Mod(value = WarpWeft.ID, dist = Dist.CLIENT)
public class WarpWeftClient {

	public WarpWeftClient(IEventBus modBus) {
		modBus.addListener(this::registerRenderers);
		modBus.addListener(this::registerItemRenderer);
		modBus.addListener(this::registerScreens);
		modBus.addListener(this::setup);
	}

	private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ModContent.POWER_LOOM_BE.get(), LoomRenderer::new);
		event.registerBlockEntityRenderer(ModContent.JACQUARD_HEAD_BE.get(), HeadRenderer::new);
		event.registerBlockEntityRenderer(ModContent.CARD_READER_BE.get(), ReaderRenderer::new);
		event.registerBlockEntityRenderer(ModContent.WOVEN_CLOTH_BE.get(), ClothRenderer::new);
	}

	private void registerItemRenderer(RegisterClientExtensionsEvent event) {
		event.registerItem(new ClothItemRenderer.Extensions(), ModContent.WOVEN_CLOTH_ITEM.get());
	}

	private void registerScreens(RegisterMenuScreensEvent event) {
		event.register(ModContent.LOOM_MENU.get(), LoomScreen::new);
	}

	private void setup(FMLClientSetupEvent event) {
		event.enqueueWork(Setup::run);
	}
}
