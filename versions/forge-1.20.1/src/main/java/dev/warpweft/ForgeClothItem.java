package dev.warpweft;

import java.util.function.Consumer;

import dev.warpweft.client.ClothItemRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Forge wants items to say by themselves how they are rendered. */
public class ForgeClothItem extends BlockItem {

	public ForgeClothItem(Block block, Properties properties) {
		super(block, properties);
	}

	/** Forge doesn't call this on a server. */
	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(new ClothItemRenderer.Extensions());
	}
}
