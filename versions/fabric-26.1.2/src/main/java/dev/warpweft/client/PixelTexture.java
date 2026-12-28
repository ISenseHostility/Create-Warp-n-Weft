package dev.warpweft.client;

import java.util.List;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;

import net.minecraft.client.renderer.texture.AbstractTexture;

/** A picture that this mod painted. The way to the video card is different in every version of Minecraft. */
class PixelTexture extends AbstractTexture {

	/** @param versions the picture itself, and possibly smaller versions of it for when it is far away */
	PixelTexture(String name, List<Pixels> versions) {
		Pixels first = versions.get(0);
		texture = RenderSystem.getDevice()
			.createTexture("Warp & Weft " + name, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
				TextureFormat.RGBA8, first.width(), first.height(), 1, versions.size());
		textureView = RenderSystem.getDevice()
			.createTextureView(texture);
		// Without the smaller versions, threads flicker.
		sampler = RenderSystem.getSamplerCache()
			.getRepeat(FilterMode.NEAREST, versions.size() > 1);
		for (int level = 0; level < versions.size(); level++)
			try (NativeImage image = copy(versions.get(level))) {
				RenderSystem.getDevice()
					.createCommandEncoder()
					.writeToTexture(texture, image, level, 0, 0, 0, image.getWidth(), image.getHeight(), 0, 0);
			}
	}

	private static NativeImage copy(Pixels pixels) {
		NativeImage image = new NativeImage(pixels.width(), pixels.height(), false);
		for (int y = 0; y < pixels.height(); y++)
			for (int x = 0; x < pixels.width(); x++)
				image.setPixel(x, y, pixels.get(x, y));
		return image;
	}
}
