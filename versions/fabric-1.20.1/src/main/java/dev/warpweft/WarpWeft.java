package dev.warpweft;

import com.simibubi.create.api.stress.BlockStressValues;

import dev.warpweft.loom.PowerLoomBlockEntity;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public class WarpWeft implements ModInitializer {

	public static final String ID = "warpweft";

	public static ResourceLocation id(String path) {
		return new ResourceLocation(ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.register();
		Platform.registerMessages();
		BlockStressValues.IMPACTS.register(ModContent.POWER_LOOM.get(), () -> PowerLoomBlockEntity.STRESS_IMPACT);
	}
}
