package dev.warpweft.clienttest;

import dev.warpweft.WarpWeft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = WarpWeft.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeEntry {

	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		ClientTest.start();
	}
}
