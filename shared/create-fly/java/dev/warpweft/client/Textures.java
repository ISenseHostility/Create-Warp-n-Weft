package dev.warpweft.client;

import java.util.List;

import dev.warpweft.WarpWeft;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Hands the pictures of cloth and cards to the game. */
public class Textures extends TextureCache<Identifier> {

	/** For the parts that move. */
	static final Identifier PARTS = WarpWeft.id("textures/block/loom_parts.png");
	static final Textures GENERATED = new Textures();

	@Override
	protected Identifier upload(String name, List<Pixels> versions) {
		Identifier id = WarpWeft.id(name);
		Minecraft.getInstance()
			.getTextureManager()
			.register(id, new PixelTexture(name, versions));
		return id;
	}

	@Override
	protected void release(Identifier texture) {
		Minecraft.getInstance()
			.getTextureManager()
			.release(texture);
	}
}
