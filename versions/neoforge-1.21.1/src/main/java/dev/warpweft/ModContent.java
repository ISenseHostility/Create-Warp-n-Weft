package dev.warpweft;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;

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
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything this mod adds to the game. */
public final class ModContent {

	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(WarpWeft.ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WarpWeft.ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
		DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WarpWeft.ID);
	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, WarpWeft.ID);
	private static final DeferredRegister<CreativeModeTab> TABS =
		DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WarpWeft.ID);
	private static final DeferredRegister.DataComponents DATA =
		DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, WarpWeft.ID);

	/** Weaves cloth. */
	public static final DeferredBlock<PowerLoomBlock> POWER_LOOM =
		BLOCKS.register("power_loom", () -> new PowerLoomBlock(PowerLoomBlock.machineProperties()));
	public static final Supplier<BlockEntityType<PowerLoomBlockEntity>> POWER_LOOM_BE =
		registerBlockEntity("power_loom", PowerLoomBlockEntity::new, POWER_LOOM);
	public static final Supplier<MenuType<LoomMenu>> LOOM_MENU = MENUS.register("power_loom",
		() -> IMenuTypeExtension.create((id, inventory, data) -> new LoomMenu(id, inventory, data.readBlockPos())));

	/** Goes on top of the loom and reads the cards. */
	public static final DeferredBlock<JacquardHeadBlock> JACQUARD_HEAD =
		BLOCKS.register("jacquard_head", () -> new JacquardHeadBlock(PowerLoomBlock.machineProperties()));
	public static final Supplier<BlockEntityType<JacquardHeadBlockEntity>> JACQUARD_HEAD_BE =
		registerBlockEntity("jacquard_head", JacquardHeadBlockEntity::new, JACQUARD_HEAD);

	/** Turns the cards into redstone. */
	public static final DeferredBlock<CardReaderBlock> CARD_READER =
		BLOCKS.register("card_reader", () -> new CardReaderBlock(CardReaderBlock.readerProperties()));
	public static final Supplier<BlockEntityType<CardReaderBlockEntity>> CARD_READER_BE =
		registerBlockEntity("card_reader", CardReaderBlockEntity::new, CARD_READER);

	/** What comes out of the loom. */
	public static final DeferredBlock<WovenClothBlock> WOVEN_CLOTH =
		BLOCKS.register("woven_cloth", () -> new WovenClothBlock(WovenClothBlock.clothProperties()));
	public static final Supplier<BlockEntityType<WovenClothBlockEntity>> WOVEN_CLOTH_BE =
		registerBlockEntity("woven_cloth", WovenClothBlockEntity::new, WOVEN_CLOTH);
	public static final DeferredItem<BlockItem> WOVEN_CLOTH_ITEM = ITEMS.registerSimpleBlockItem(WOVEN_CLOTH);

	/** The pattern. */
	public static final DeferredItem<CardChainItem> CARD_CHAIN =
		ITEMS.register("card_chain", () -> new CardChainItem(new Item.Properties().stacksTo(1)));

	public static final Map<DyeColor, DeferredItem<ThreadSpoolItem>> THREAD_SPOOLS = new EnumMap<>(DyeColor.class);

	/** What is punched in the cards, for the item. */
	public static final Supplier<DataComponentType<CardChain>> CARDS_DATA = registerData("cards", CardChain.CODEC);
	/** The pattern of the cloth, for the item. */
	public static final Supplier<DataComponentType<Weave>> WEAVE_DATA = registerData("weave", Weave.CODEC);

	static {
		ITEMS.registerSimpleBlockItem(POWER_LOOM);
		ITEMS.registerSimpleBlockItem(JACQUARD_HEAD);
		ITEMS.registerSimpleBlockItem(CARD_READER);
		for (DyeColor color : DyeColor.values())
			THREAD_SPOOLS.put(color, ITEMS.register(color.getName() + "_thread_spool",
				() -> new ThreadSpoolItem(color, new Item.Properties())));
		TABS.register("main", () -> CreativeTab.build(CreativeModeTab.builder())
			.build());
	}

	private ModContent() {}

	private static <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name,
		BlockEntityType.BlockEntitySupplier<T> factory, Supplier<? extends Block> block) {
		return BLOCK_ENTITIES.register(name, () -> BlockEntityType.Builder.of(factory, block.get())
			.build(null));
	}

	private static <T> Supplier<DataComponentType<T>> registerData(String name, Codec<T> codec) {
		return DATA.registerComponentType(name, builder -> builder.persistent(codec)
			.networkSynchronized(ByteBufCodecs.fromCodec(codec))
			.cacheEncoding());
	}

	static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);
		TABS.register(modBus);
		DATA.register(modBus);
	}
}
