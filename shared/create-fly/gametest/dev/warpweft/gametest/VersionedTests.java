package dev.warpweft.gametest;

import java.util.Set;
import java.util.stream.Collectors;

import dev.warpweft.WarpWeft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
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
