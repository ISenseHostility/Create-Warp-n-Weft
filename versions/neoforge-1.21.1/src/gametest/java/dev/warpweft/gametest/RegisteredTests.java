package dev.warpweft.gametest;

import java.util.Collection;

import dev.warpweft.WarpWeft;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.neoforge.gametest.GameTestHolder;

/** Hands the tests to the game. */
@GameTestHolder(WarpWeft.ID)
public class RegisteredTests {

	@GameTestGenerator
	public static Collection<TestFunction> all() {
		return OldTestFunctions.all();
	}
}
