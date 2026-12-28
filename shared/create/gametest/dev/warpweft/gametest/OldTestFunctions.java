package dev.warpweft.gametest;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import dev.warpweft.WarpWeft;
import net.minecraft.gametest.framework.TestFunction;

/** Turns {@link LoomTests} into what the game wanted before 26.x. */
final class OldTestFunctions {

	private OldTestFunctions() {}

	static Collection<TestFunction> all() {
		List<TestFunction> tests = new ArrayList<>();
		for (Method method : LoomTests.class.getDeclaredMethods()) {
			RoomTest settings = method.getAnnotation(RoomTest.class);
			if (settings == null)
				continue;
			tests.add(new TestFunction("defaultBatch", method.getName()
				.toLowerCase(Locale.ROOT), WarpWeft.ID + ":empty", settings.maxTicks(), 0, true, helper -> {
					try {
						method.invoke(null, new TestRoom(helper));
					} catch (InvocationTargetException e) {
						throw e.getCause() instanceof RuntimeException cause ? cause : new RuntimeException(e.getCause());
					} catch (IllegalAccessException e) {
						throw new RuntimeException(e);
					}
				}));
		}
		return tests;
	}
}
