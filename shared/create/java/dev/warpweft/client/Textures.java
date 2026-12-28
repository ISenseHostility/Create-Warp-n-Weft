package dev.warpweft.client;

import java.util.List;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;

import dev.warpweft.WarpWeft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Hands the pictures of cloth and cards to the game. */
public class Textures extends TextureCache<ResourceLocation> {

	/** For the parts that move. */
	static final ResourceLocation PARTS = WarpWeft.id("textures/block/loom_parts.png");
	static final Textures GENERATED = new Textures();

	@Override
	protected ResourceLocation upload(String name, List<Pixels> versions) {
		ResourceLocation id = WarpWeft.id(name);
		Minecraft.getInstance()
			.getTextureManager()
			.register(id, new PixelTexture(versions));
		return id;
	}

	@Override
	protected void release(ResourceLocation texture) {
		Minecraft.getInstance()
			.getTextureManager()
			.release(texture);
	}

	private static class PixelTexture extends AbstractTexture {

		private final boolean hasSmallerVersions;

		PixelTexture(List<Pixels> versions) {
			hasSmallerVersions = versions.size() > 1;
			Pixels first = versions.get(0);
			TextureUtil.prepareImage(getId(), versions.size() - 1, first.width(), first.height());
			for (int level = 0; level < versions.size(); level++)
				copy(versions.get(level)).upload(level, 0, 0, 0, 0, versions.get(level)
					.width(),
					versions.get(level)
						.height(),
					hasSmallerVersions, true);
			setFilter(false, hasSmallerVersions);
		}

		private static NativeImage copy(Pixels pixels) {
			NativeImage image = new NativeImage(pixels.width(), pixels.height(), false);
			for (int y = 0; y < pixels.height(); y++)
				for (int x = 0; x < pixels.width(); x++) {
					int argb = pixels.get(x, y);
					// The game wants red and blue the other way around.
					image.setPixelRGBA(x, y, argb & 0xFF00FF00 | (argb & 0xFF) << 16 | argb >> 16 & 0xFF);
				}
			return image;
		}

		/** The game asks not to use the smaller versions for blocks like these, but then the threads flicker. */
		@Override
		public void setFilter(boolean blur, boolean mipmap) {
			super.setFilter(false, hasSmallerVersions);
		}

		@Override
		public void load(ResourceManager resources) {}
	}
}
