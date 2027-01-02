package dev.warpweft.client;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;

import dev.warpweft.ModContent;
import dev.warpweft.WarpWeft;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.special.SpecialModelRenderers;

/** Only loaded in the game itself, never on a dedicated server. */
public class WarpWeftClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		BlockEntityRenderers.register(ModContent.POWER_LOOM_BE.get(), LoomRenderer::new);
		BlockEntityRenderers.register(ModContent.JACQUARD_HEAD_BE.get(), HeadRenderer::new);
		BlockEntityRenderers.register(ModContent.CARD_READER_BE.get(), ReaderRenderer::new);
		BlockEntityRenderers.register(ModContent.WOVEN_CLOTH_BE.get(), ClothRenderer::new);
		SpecialModelRenderers.ID_MAPPER.put(WarpWeft.id("woven_cloth"), ClothItemRenderer.Unbaked.CODEC);
		MenuScreens.register(ModContent.LOOM_MENU.get(), LoomScreen::new);

		// The information you see through goggles, and the humming of machines that turn.
		BlockEntityBehaviour.addClient(ModContent.POWER_LOOM_BE.get(), LoomTooltip::new);
		BlockEntityBehaviour.addClient(ModContent.POWER_LOOM_BE.get(), KineticAudioBehaviour::new);
		BlockEntityBehaviour.addClient(ModContent.JACQUARD_HEAD_BE.get(), HeadGoggles::new);
		BlockEntityBehaviour.addClient(ModContent.CARD_READER_BE.get(), ReaderGoggles::new);
		BlockEntityBehaviour.addClient(ModContent.CARD_READER_BE.get(), KineticAudioBehaviour::new);
		Setup.run();
	}
}
