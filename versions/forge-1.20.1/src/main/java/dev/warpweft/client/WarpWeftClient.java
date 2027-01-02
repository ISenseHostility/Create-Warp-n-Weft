package dev.warpweft.client;

import dev.warpweft.ModContent;
import dev.warpweft.WarpWeft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Only loaded in the game itself, never on a dedicated server. */
@Mod.EventBusSubscriber(modid = WarpWeft.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class WarpWeftClient {

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ModContent.POWER_LOOM_BE.get(), LoomRenderer::new);
		event.registerBlockEntityRenderer(ModContent.JACQUARD_HEAD_BE.get(), HeadRenderer::new);
		event.registerBlockEntityRenderer(ModContent.CARD_READER_BE.get(), ReaderRenderer::new);
		event.registerBlockEntityRenderer(ModContent.WOVEN_CLOTH_BE.get(), ClothRenderer::new);
	}

	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			MenuScreens.register(ModContent.LOOM_MENU.get(), LoomScreen::new);
			Setup.run();
		});
	}
}
