package dev.warpweft.save;

import com.mojang.serialization.Codec;

/** Where blocks write what they have to remember. Every version of Minecraft has its own way to save things. */
public interface SaveWriter {

	<T> void put(String name, Codec<T> codec, T value);
}
