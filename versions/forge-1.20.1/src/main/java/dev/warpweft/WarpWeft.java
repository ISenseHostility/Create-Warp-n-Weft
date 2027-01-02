package dev.warpweft;

import com.simibubi.create.api.stress.BlockStressValues;

import dev.warpweft.loom.PowerLoomBlockEntity;
import dev.warpweft.reader.CardReaderBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(WarpWeft.ID)
public class WarpWeft {

	public static final String ID = "warpweft";

	/** Newer versions of Forge prefer to get the context as a parameter, but NeoForge and older versions can't do that. */
	@SuppressWarnings("removal")
	public WarpWeft() {
		IEventBus modBus = FMLJavaModLoadingContext.get()
			.getModEventBus();
		ModContent.register(modBus);
		Platform.registerMessages();
		modBus.addListener(this::commonSetup);
		MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, MachineItems::attach);
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(ID, path);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			BlockStressValues.IMPACTS.register(ModContent.POWER_LOOM.get(), () -> PowerLoomBlockEntity.STRESS_IMPACT);
			BlockStressValues.IMPACTS.register(ModContent.CARD_READER.get(), () -> CardReaderBlockEntity.STRESS_IMPACT);
		});
	}
}
