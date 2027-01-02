package dev.warpweft;

import com.zurrtum.create.api.stress.BlockStressValues;

import dev.warpweft.card.PunchedCardsPayload;
import dev.warpweft.loom.PowerLoomBlockEntity;
import dev.warpweft.reader.CardReaderBlockEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;

public class WarpWeft implements ModInitializer {

	public static final String ID = "warpweft";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.register();
		PayloadTypeRegistry.serverboundPlay()
			.register(PunchedCardsPayload.TYPE, PunchedCardsPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(PunchedCardsPayload.TYPE, (message, context) -> message.cards()
			.apply(context.player()));
		BlockStressValues.IMPACTS.register(ModContent.POWER_LOOM.get(), () -> PowerLoomBlockEntity.STRESS_IMPACT);
		BlockStressValues.IMPACTS.register(ModContent.CARD_READER.get(), () -> CardReaderBlockEntity.STRESS_IMPACT);
	}
}
