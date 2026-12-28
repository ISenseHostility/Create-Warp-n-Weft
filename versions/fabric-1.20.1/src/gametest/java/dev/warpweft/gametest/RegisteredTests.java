package dev.warpweft.gametest;

import java.util.Collection;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.minecraft.gametest.framework.GameTestRegistry;
import net.minecraft.gametest.framework.TestFunction;

/**
 * Hands the tests to the game, instead of the ones that come with Create. Fabric adds those while mods load, in a random
 * order. This runs after all of that.
 */
public class RegisteredTests implements DedicatedServerModInitializer {

	@Override
	public void onInitializeServer() {
		Collection<TestFunction> tests = GameTestRegistry.getAllTestFunctions();
		tests.clear();
		tests.addAll(OldTestFunctions.all());
	}
}
