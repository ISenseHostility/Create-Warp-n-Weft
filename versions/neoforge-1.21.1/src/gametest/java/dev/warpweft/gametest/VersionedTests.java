package dev.warpweft.gametest;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.mojang.authlib.GameProfile;
import com.simibubi.create.foundation.utility.BlockHelper;

import dev.warpweft.WarpWeft;
import dev.warpweft.loom.PowerLoomBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** What the tests have to do differently in other versions of Minecraft. */
final class VersionedTests {

	private VersionedTests() {}

	/** The game only waits for a test to go right if it gets this kind of exception. */
	static RuntimeException failure(String message) {
		return new GameTestAssertException(message);
	}

	/** In survival mode, unlike the one that comes with the game. */
	static Player makePlayer(GameTestHelper helper) {
		return new Player(helper.getLevel(), BlockPos.ZERO, 0, new GameProfile(UUID.randomUUID(), "test-player")) {
			@Override
			public boolean isSpectator() {
				return false;
			}

			@Override
			public boolean isCreative() {
				return false;
			}
		};
	}

	/** Right-clicks a block with what the player holds. Like in the game, the item only does something if the block doesn't. */
	static void use(GameTestHelper helper, Player player, BlockPos pos, Direction side) {
		BlockPos absolute = helper.absolutePos(pos);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute)
			.relative(side, 0.5), side, absolute, false);
		ItemStack held = player.getMainHandItem();
		boolean isDone = helper.getLevel()
			.getBlockState(hit.getBlockPos())
			.useItemOn(held, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
			.consumesAction();
		if (!isDone)
			held.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
	}

	static BlockEntity saveAndLoad(BlockEntity blockEntity) {
		RegistryAccess registries = blockEntity.getLevel()
			.registryAccess();
		BlockEntity loaded = BlockEntity.loadStatic(blockEntity.getBlockPos(), blockEntity.getBlockState(),
			blockEntity.saveWithFullMetadata(registries), registries);
		loaded.setLevel(blockEntity.getLevel());
		return loaded;
	}

	/** What Create puts in a schematic. */
	static CompoundTag schematicData(BlockEntity blockEntity) {
		return BlockHelper.prepareBlockEntityData(blockEntity.getLevel(), blockEntity.getBlockState(), blockEntity);
	}

	/** The block as it is in the schematic, which decides what items it takes to build it. */
	static BlockEntity fromSchematic(BlockEntity original, CompoundTag data) {
		BlockEntity copy = original.getType()
			.create(original.getBlockPos(), original.getBlockState());
		copy.loadWithComponents(data, original.getLevel()
			.registryAccess());
		return copy;
	}

	/** Right-clicks a loom with a clipboard. */
	static CompoundTag copyColors(PowerLoomBlockEntity loom) {
		CompoundTag clipboard = new CompoundTag();
		loom.writeToClipboard(loom.getLevel()
			.registryAccess(), clipboard, Direction.SOUTH);
		return clipboard;
	}

	/** Left-clicks a loom with that clipboard. */
	static boolean pasteColors(PowerLoomBlockEntity loom, CompoundTag clipboard, Player player, boolean simulate) {
		return loom.readFromClipboard(loom.getLevel()
			.registryAccess(), clipboard, player, Direction.SOUTH, simulate);
	}

	/** The names of this mod's recipes. */
	static Set<String> recipes(GameTestHelper helper) {
		return helper.getLevel()
			.getRecipeManager()
			.getRecipes()
			.stream()
			.filter(recipe -> recipe.id()
				.getNamespace()
				.equals(WarpWeft.ID))
			.map(recipe -> recipe.id()
				.getPath())
			.collect(Collectors.toSet());
	}
}
