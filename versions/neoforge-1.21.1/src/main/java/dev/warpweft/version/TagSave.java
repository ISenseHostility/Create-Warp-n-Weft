package dev.warpweft.version;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

/** The way this version saves things. */
record TagSave(CompoundTag tag, HolderLookup.Provider registries) implements SaveWriter, SaveReader {

	private DynamicOps<Tag> ops() {
		return registries.createSerializationContext(NbtOps.INSTANCE);
	}

	@Override
	public <T> void put(String name, Codec<T> codec, T value) {
		codec.encodeStart(ops(), value)
			.result()
			.ifPresent(encoded -> tag.put(name, encoded));
	}

	@Override
	public <T> T get(String name, Codec<T> codec, T fallback) {
		return tag.contains(name) ? codec.parse(ops(), tag.get(name))
			.result()
			.orElse(fallback) : fallback;
	}
}
