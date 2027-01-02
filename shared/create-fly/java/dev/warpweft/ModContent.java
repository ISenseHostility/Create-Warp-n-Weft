package dev.warpweft;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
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
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Everything this mod adds to the game. */
public final class ModContent {

	/** Weaves cloth. */
	public static final Supplier<PowerLoomBlock> POWER_LOOM =
		block("power_loom", PowerLoomBlock::new, PowerLoomBlock.machineProperties());
	public static final Supplier<BlockEntityType<PowerLoomBlockEntity>> POWER_LOOM_BE =
		blockEntity("power_loom", PowerLoomBlockEntity::new, POWER_LOOM.get());
	public static final Supplier<MenuType<LoomMenu>> LOOM_MENU = register(BuiltInRegistries.MENU, "power_loom",
		new ExtendedMenuType<LoomMenu, BlockPos>(LoomMenu::new, BlockPos.STREAM_CODEC));

	/** Goes on top of the loom and reads the cards. */
	public static final Supplier<JacquardHeadBlock> JACQUARD_HEAD =
		block("jacquard_head", JacquardHeadBlock::new, PowerLoomBlock.machineProperties());
	public static final Supplier<BlockEntityType<JacquardHeadBlockEntity>> JACQUARD_HEAD_BE =
		blockEntity("jacquard_head", JacquardHeadBlockEntity::new, JACQUARD_HEAD.get());

	/** Turns the cards into redstone. */
	public static final Supplier<CardReaderBlock> CARD_READER =
		block("card_reader", CardReaderBlock::new, CardReaderBlock.readerProperties());
	public static final Supplier<BlockEntityType<CardReaderBlockEntity>> CARD_READER_BE =
		blockEntity("card_reader", CardReaderBlockEntity::new, CARD_READER.get());

	/** What comes out of the loom. */
	public static final Supplier<WovenClothBlock> WOVEN_CLOTH =
		block("woven_cloth", WovenClothBlock::new, WovenClothBlock.clothProperties());
	public static final Supplier<BlockEntityType<WovenClothBlockEntity>> WOVEN_CLOTH_BE =
		blockEntity("woven_cloth", WovenClothBlockEntity::new, WOVEN_CLOTH.get());

	/** The pattern. */
	public static final Supplier<CardChainItem> CARD_CHAIN =
		item("card_chain", properties -> new CardChainItem(properties.stacksTo(1)));

	public static final Map<DyeColor, Supplier<ThreadSpoolItem>> THREAD_SPOOLS = new EnumMap<>(DyeColor.class);

	/** What is punched in the cards, for the item. */
	public static final Supplier<DataComponentType<CardChain>> CARDS_DATA = data("cards", CardChain.CODEC);
	/** The pattern of the cloth, for the item. */
	public static final Supplier<DataComponentType<Weave>> WEAVE_DATA = data("weave", Weave.CODEC);

	static {
		blockItem("power_loom", POWER_LOOM.get());
		blockItem("jacquard_head", JACQUARD_HEAD.get());
		blockItem("card_reader", CARD_READER.get());
		blockItem("woven_cloth", WOVEN_CLOTH.get());
		for (DyeColor color : DyeColor.values())
			THREAD_SPOOLS.put(color,
				item(color.getName() + "_thread_spool", properties -> new ThreadSpoolItem(color, properties)));
		register(BuiltInRegistries.CREATIVE_MODE_TAB, "main", CreativeTab.build(FabricCreativeModeTab.builder())
			.build());
	}

	private ModContent() {}

	/** Calling this is enough: it makes the game run everything above. */
	static void register() {}

	private static <T extends Block> Supplier<T> block(String name, Function<BlockBehaviour.Properties, T> factory,
		BlockBehaviour.Properties properties) {
		return register(BuiltInRegistries.BLOCK, name,
			factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, WarpWeft.id(name)))));
	}

	private static <T extends Item> Supplier<T> item(String name, Function<Item.Properties, T> factory) {
		return register(BuiltInRegistries.ITEM, name,
			factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, WarpWeft.id(name)))));
	}

	private static void blockItem(String name, Block block) {
		item(name, properties -> new BlockItem(block, properties.useBlockDescriptionPrefix()));
	}

	private static <T extends BlockEntity> Supplier<BlockEntityType<T>> blockEntity(String name,
		FabricBlockEntityTypeBuilder.Factory<T> factory, Block block) {
		return register(BuiltInRegistries.BLOCK_ENTITY_TYPE, name, FabricBlockEntityTypeBuilder.<T>create(factory, block)
			.build());
	}

	private static <T> Supplier<DataComponentType<T>> data(String name, Codec<T> codec) {
		return register(BuiltInRegistries.DATA_COMPONENT_TYPE, name, DataComponentType.<T>builder()
			.persistent(codec)
			.networkSynchronized(ByteBufCodecs.fromCodec(codec))
			.cacheEncoding()
			.build());
	}

	private static <V, T extends V> Supplier<T> register(Registry<V> registry, String name, T thing) {
		Registry.register(registry, WarpWeft.id(name), thing);
		return () -> thing;
	}
}
