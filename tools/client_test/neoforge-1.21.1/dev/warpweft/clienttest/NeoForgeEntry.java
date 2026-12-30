package dev.warpweft.clienttest;

import dev.warpweft.WarpWeft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = WarpWeft.ID, value = Dist.CLIENT)
public class NeoForgeEntry {

	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		ClientTest.start();
	}
}
