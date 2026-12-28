package dev.warpweft.version;

import com.mojang.serialization.Codec;

import dev.warpweft.save.SaveReader;
import net.minecraft.world.level.storage.ValueInput;

/** The way this version loads things. */
record ValueReader(ValueInput input) implements SaveReader {

	@Override
	public <T> T get(String name, Codec<T> codec, T fallback) {
		return input.read(name, codec)
			.orElse(fallback);
	}
}
