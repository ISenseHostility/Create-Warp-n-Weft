package dev.warpweft;

import java.util.List;

import dev.warpweft.version.ItemData;
import dev.warpweft.weave.Weave;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/** Where to find everything in creative mode. */
final class CreativeTab {

	/** A heart, to show what cloth is for. */
	private static final Weave EXAMPLE =
		new Weave(List.of(0x0000, 0x0180, 0x03C0, 0x07E0, 0x0FF0, 0x1FF8, 0x3FFC, 0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
			0x3E7C, 0x1C38, 0x0000, 0x0000), Weave.solid(DyeColor.RED), Weave.solid(DyeColor.WHITE));

	private CreativeTab() {}

	static CreativeModeTab.Builder build(CreativeModeTab.Builder builder) {
		return builder.title(Component.translatable("itemGroup.warpweft"))
			.icon(() -> new ItemStack(ModContent.POWER_LOOM.get()))
			.displayItems((parameters, tab) -> {
				tab.accept(ModContent.POWER_LOOM.get());
				tab.accept(ModContent.JACQUARD_HEAD.get());
				tab.accept(ModContent.CARD_READER.get());
				tab.accept(ModContent.CARD_CHAIN.get());
				ModContent.THREAD_SPOOLS.values()
					.forEach(spool -> tab.accept(spool.get()));
				tab.accept(ItemData.cloth(EXAMPLE));
			});
	}
}
