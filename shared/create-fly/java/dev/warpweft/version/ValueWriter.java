package dev.warpweft.version;

import com.mojang.serialization.Codec;

import dev.warpweft.save.SaveWriter;
import net.minecraft.world.level.storage.ValueOutput;

/** The way this version saves things. */
record ValueWriter(ValueOutput output) implements SaveWriter {

	@Override
	public <T> void put(String name, Codec<T> codec, T value) {
		output.store(name, codec, value);
	}
}
