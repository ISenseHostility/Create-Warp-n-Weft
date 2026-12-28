package dev.warpweft.version;

import com.mojang.serialization.Codec;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

/** The way this version saves things. */
record TagSave(CompoundTag tag) implements SaveWriter, SaveReader {

	@Override
	public <T> void put(String name, Codec<T> codec, T value) {
		codec.encodeStart(NbtOps.INSTANCE, value)
			.result()
			.ifPresent(encoded -> tag.put(name, encoded));
	}

	@Override
	public <T> T get(String name, Codec<T> codec, T fallback) {
		return tag.contains(name) ? codec.parse(NbtOps.INSTANCE, tag.get(name))
			.result()
			.orElse(fallback) : fallback;
	}
}
