package dev.warpweft.gametest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marks the tests in {@link LoomTests}. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RoomTest {

	/** After how many ticks the test fails. */
	int maxTicks() default 100;
}
