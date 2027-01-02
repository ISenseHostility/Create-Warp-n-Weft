package dev.warpweft;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import dev.warpweft.card.CardChainItem;
import dev.warpweft.cloth.WovenClothBlock;
import dev.warpweft.cloth.WovenClothBlockEntity;
import dev.warpweft.loom.JacquardHeadBlock;
import dev.warpweft.loom.JacquardHeadBlockEntity;
import dev.warpweft.loom.LoomMenu;
import dev.warpweft.loom.PowerLoomBlock;
import dev.warpweft.loom.PowerLoomBlockEntity;
import dev.warpweft.loom.ThreadSpoolItem;
import dev.warpweft.reader.CardReaderBlock;
import dev.warpweft.reader.CardReaderBlockEntity;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Everything this mod adds to the game. */
public final class ModContent {

	/** Weaves cloth. */
	public static final Supplier<PowerLoomBlock> POWER_LOOM =
		register(BuiltInRegistries.BLOCK, "power_loom", new PowerLoomBlock(PowerLoomBlock.machineProperties()));
	public static final Supplier<BlockEntityType<PowerLoomBlockEntity>> POWER_LOOM_BE =
		registerBlockEntity("power_loom", PowerLoomBlockEntity::new, POWER_LOOM.get());
	public static final Supplier<MenuType<LoomMenu>> LOOM_MENU = register(BuiltInRegistries.MENU, "power_loom",
		new ExtendedScreenHandlerType<>((id, inventory, data) -> new LoomMenu(id, inventory, data.readBlockPos())));

	/** Goes on top of the loom and reads the cards. */
	public static final Supplier<JacquardHeadBlock> JACQUARD_HEAD =
		register(BuiltInRegistries.BLOCK, "jacquard_head", new JacquardHeadBlock(PowerLoomBlock.machineProperties()));
	public static final Supplier<BlockEntityType<JacquardHeadBlockEntity>> JACQUARD_HEAD_BE =
		registerBlockEntity("jacquard_head", JacquardHeadBlockEntity::new, JACQUARD_HEAD.get());

	/** Turns the cards into redstone. */
	public static final Supplier<CardReaderBlock> CARD_READER =
		register(BuiltInRegistries.BLOCK, "card_reader", new CardReaderBlock(CardReaderBlock.readerProperties()));
	public static final Supplier<BlockEntityType<CardReaderBlockEntity>> CARD_READER_BE =
		registerBlockEntity("card_reader", CardReaderBlockEntity::new, CARD_READER.get());

	/** What comes out of the loom. */
	public static final Supplier<WovenClothBlock> WOVEN_CLOTH =
		register(BuiltInRegistries.BLOCK, "woven_cloth", new WovenClothBlock(WovenClothBlock.clothProperties()));
	public static final Supplier<BlockEntityType<WovenClothBlockEntity>> WOVEN_CLOTH_BE =
		registerBlockEntity("woven_cloth", WovenClothBlockEntity::new, WOVEN_CLOTH.get());

	/** The pattern. */
	public static final Supplier<CardChainItem> CARD_CHAIN =
		register(BuiltInRegistries.ITEM, "card_chain", new CardChainItem(new Item.Properties().stacksTo(1)));

	public static final Map<DyeColor, Supplier<ThreadSpoolItem>> THREAD_SPOOLS = new EnumMap<>(DyeColor.class);

	static {
		registerItemFor("power_loom", POWER_LOOM.get());
		registerItemFor("jacquard_head", JACQUARD_HEAD.get());
		registerItemFor("card_reader", CARD_READER.get());
		registerItemFor("woven_cloth", WOVEN_CLOTH.get());
		for (DyeColor color : DyeColor.values())
			THREAD_SPOOLS.put(color, register(BuiltInRegistries.ITEM, color.getName() + "_thread_spool",
				new ThreadSpoolItem(color, new Item.Properties())));
		register(BuiltInRegistries.CREATIVE_MODE_TAB, "main", CreativeTab.build(FabricItemGroup.builder())
			.build());
	}

	private ModContent() {}

	/** Calling this is enough: it makes the game run everything above. */
	static void register() {}

	private static <V, T extends V> Supplier<T> register(Registry<V> registry, String name, T thing) {
		Registry.register(registry, WarpWeft.id(name), thing);
		return () -> thing;
	}

	private static void registerItemFor(String name, Block block) {
		register(BuiltInRegistries.ITEM, name, new BlockItem(block, new Item.Properties()));
	}

	private static <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name,
		FabricBlockEntityTypeBuilder.Factory<T> factory, Block block) {
		return register(BuiltInRegistries.BLOCK_ENTITY_TYPE, name, FabricBlockEntityTypeBuilder.create(factory, block)
			.build());
	}
}
