package dev.warpweft;

import com.simibubi.create.api.stress.BlockStressValues;

import dev.warpweft.card.PunchedCardsPayload;
import dev.warpweft.loom.PowerLoomBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(WarpWeft.ID)
public class WarpWeft {

	public static final String ID = "warpweft";

	public WarpWeft(IEventBus modBus) {
		ModContent.register(modBus);
		modBus.addListener(this::commonSetup);
		modBus.addListener(this::registerCapabilities);
		modBus.addListener(this::registerMessages);
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(ID, path);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> BlockStressValues.IMPACTS.register(ModContent.POWER_LOOM.get(),
			() -> PowerLoomBlockEntity.STRESS_IMPACT));
	}

	/** Lets funnels, chutes and other mods' machines move items in and out of a loom. */
	private void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModContent.POWER_LOOM_BE.get(),
			(block, side) -> new SidedInvWrapper(block.loom.storage, side));
	}

	private void registerMessages(RegisterPayloadHandlersEvent event) {
		// This has to change when an older game can't play on a newer server, or the other way around.
		event.registrar("2")
			.playToServer(PunchedCardsPayload.TYPE, PunchedCardsPayload.CODEC, (message, context) -> message.cards()
				.apply(context.player()));
	}
}
