package dev.warpweft.client;

import java.util.List;

import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.KineticStats;
import com.zurrtum.create.client.foundation.item.TooltipModifier;

import com.zurrtum.create.client.catnip.lang.FontHelper.Palette;
import dev.warpweft.ModContent;
import net.minecraft.world.item.Item;

/** "Hold Shift for Summary". The texts are in the language file, next to the items' names. */
public final class Tooltips {

	private Tooltips() {}

	public static void register() {
		for (Item item : List.of(ModContent.POWER_LOOM.get()
			.asItem(),
			ModContent.JACQUARD_HEAD.get()
				.asItem(),
			ModContent.CARD_READER.get()
				.asItem(),
			ModContent.CARD_CHAIN.get()))
			TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, Palette.STANDARD_CREATE)
				.andThen(TooltipModifier.mapNull(KineticStats.create(item))));
	}
}
