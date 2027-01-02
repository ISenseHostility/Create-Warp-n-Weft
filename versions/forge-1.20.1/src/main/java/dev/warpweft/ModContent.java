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
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Everything this mod adds to the game. */
public final class ModContent {

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, WarpWeft.ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, WarpWeft.ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
		DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WarpWeft.ID);
	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, WarpWeft.ID);
	private static final DeferredRegister<CreativeModeTab> TABS =
		DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WarpWeft.ID);

	/** Weaves cloth. */
	public static final RegistryObject<PowerLoomBlock> POWER_LOOM =
		BLOCKS.register("power_loom", () -> new PowerLoomBlock(PowerLoomBlock.machineProperties()));
	public static final RegistryObject<BlockEntityType<PowerLoomBlockEntity>> POWER_LOOM_BE =
		registerBlockEntity("power_loom", PowerLoomBlockEntity::new, POWER_LOOM);
	public static final RegistryObject<MenuType<LoomMenu>> LOOM_MENU = MENUS.register("power_loom",
		() -> IForgeMenuType.create((id, inventory, data) -> new LoomMenu(id, inventory, data.readBlockPos())));

	/** Goes on top of the loom and reads the cards. */
	public static final RegistryObject<JacquardHeadBlock> JACQUARD_HEAD =
		BLOCKS.register("jacquard_head", () -> new JacquardHeadBlock(PowerLoomBlock.machineProperties()));
	public static final RegistryObject<BlockEntityType<JacquardHeadBlockEntity>> JACQUARD_HEAD_BE =
		registerBlockEntity("jacquard_head", JacquardHeadBlockEntity::new, JACQUARD_HEAD);

	/** What comes out of the loom. */
	public static final RegistryObject<WovenClothBlock> WOVEN_CLOTH =
		BLOCKS.register("woven_cloth", () -> new WovenClothBlock(WovenClothBlock.clothProperties()));
	public static final RegistryObject<BlockEntityType<WovenClothBlockEntity>> WOVEN_CLOTH_BE =
		registerBlockEntity("woven_cloth", WovenClothBlockEntity::new, WOVEN_CLOTH);

	/**
	 * Turns the cards into redstone. It comes after the things that older worlds already have, because Forge warns if
	 * something new gets another number than it asked for.
	 */
	public static final RegistryObject<CardReaderBlock> CARD_READER =
		BLOCKS.register("card_reader", () -> new CardReaderBlock(CardReaderBlock.readerProperties()));
	public static final RegistryObject<BlockEntityType<CardReaderBlockEntity>> CARD_READER_BE =
		registerBlockEntity("card_reader", CardReaderBlockEntity::new, CARD_READER);

	/** The pattern. */
	public static final RegistryObject<CardChainItem> CARD_CHAIN =
		ITEMS.register("card_chain", () -> new CardChainItem(new Item.Properties().stacksTo(1)));

	public static final Map<DyeColor, RegistryObject<ThreadSpoolItem>> THREAD_SPOOLS = new EnumMap<>(DyeColor.class);

	static {
		ITEMS.register("power_loom", () -> new BlockItem(POWER_LOOM.get(), new Item.Properties()));
		ITEMS.register("jacquard_head", () -> new BlockItem(JACQUARD_HEAD.get(), new Item.Properties()));
		ITEMS.register("woven_cloth", () -> new ForgeClothItem(WOVEN_CLOTH.get(), new Item.Properties()));
		for (DyeColor color : DyeColor.values())
			THREAD_SPOOLS.put(color, ITEMS.register(color.getName() + "_thread_spool",
				() -> new ThreadSpoolItem(color, new Item.Properties())));
		ITEMS.register("card_reader", () -> new BlockItem(CARD_READER.get(), new Item.Properties()));
		TABS.register("main", () -> CreativeTab.build(CreativeModeTab.builder())
			.build());
	}

	private ModContent() {}

	private static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> registerBlockEntity(String name,
		BlockEntityType.BlockEntitySupplier<T> factory, Supplier<? extends Block> block) {
		return BLOCK_ENTITIES.register(name, () -> BlockEntityType.Builder.of(factory, block.get())
			.build(null));
	}

	static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);
		TABS.register(modBus);
	}
}
