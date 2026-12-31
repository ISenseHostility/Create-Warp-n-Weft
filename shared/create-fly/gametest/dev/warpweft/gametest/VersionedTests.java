package dev.warpweft.gametest;

import java.util.Set;
import java.util.stream.Collectors;

import com.zurrtum.create.foundation.utility.BlockHelper;

import dev.warpweft.WarpWeft;
import dev.warpweft.loom.PowerLoomBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** What the tests have to do differently in other versions of Minecraft. */
final class VersionedTests {

	private VersionedTests() {}

	/** The game only waits for a test to go right if it gets this kind of exception. */
	static RuntimeException failure(String message) {
		return new GameTestAssertException(Component.literal(message), 0);
	}

	static Player makePlayer(GameTestHelper helper) {
		return helper.makeMockPlayer(GameType.SURVIVAL);
	}

	/** Right-clicks a block with what the player holds. Like in the game, the item only does something if the block doesn't. */
	static void use(GameTestHelper helper, Player player, BlockPos pos, Direction side) {
		BlockPos absolute = helper.absolutePos(pos);
		helper.useBlock(pos, player, new BlockHitResult(Vec3.atCenterOf(absolute)
			.relative(side, 0.5), side, absolute, false));
	}

	static BlockEntity saveAndLoad(BlockEntity blockEntity) {
		HolderLookup.Provider registries = blockEntity.getLevel()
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
		copy.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, original.getLevel()
			.registryAccess(), data));
		return copy;
	}

	/** Right-clicks a loom with a clipboard. */
	static CompoundTag copyColors(PowerLoomBlockEntity loom) {
		TagValueOutput clipboard = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, loom.getLevel()
			.registryAccess());
		loom.writeToClipboard(clipboard, Direction.SOUTH);
		return clipboard.buildResult();
	}

	/** Left-clicks a loom with that clipboard. */
	static boolean pasteColors(PowerLoomBlockEntity loom, CompoundTag clipboard, Player player, boolean simulate) {
		return loom.readFromClipboard(TagValueInput.create(ProblemReporter.DISCARDING, loom.getLevel()
			.registryAccess(), clipboard), player, Direction.SOUTH, simulate);
	}

	/** The names of this mod's recipes. */
	static Set<String> recipes(GameTestHelper helper) {
		return helper.getLevel()
			.recipeAccess()
			.getRecipes()
			.stream()
			.map(recipe -> recipe.id()
				.identifier())
			.filter(id -> id.getNamespace()
				.equals(WarpWeft.ID))
			.map(id -> id.getPath())
			.collect(Collectors.toSet());
	}
}
