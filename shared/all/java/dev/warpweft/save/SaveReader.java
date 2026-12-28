package dev.warpweft.save;

import com.mojang.serialization.Codec;

/** Reads what a {@link SaveWriter} wrote. */
public interface SaveReader {

	/** Returns the fallback if there is nothing with this name, or if it doesn't make sense. */
	<T> T get(String name, Codec<T> codec, T fallback);
}
