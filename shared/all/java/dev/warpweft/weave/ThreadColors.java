package dev.warpweft.weave;

import net.minecraft.world.item.DyeColor;

/** What the 16 colors of thread look like. The same as the game's own wool colors, which older versions don't expose. */
public final class ThreadColors {

	/** In the order of the game's dye ids. */
	private static final int[] RGB = { 0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
		0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21 };

	private ThreadColors() {}

	public static int rgb(DyeColor color) {
		return RGB[color.getId()];
	}

	/** Solid, and darker the lower the light is. */
	public static int shaded(int rgb, float light) {
		int red = (int) ((rgb >> 16 & 0xFF) * light);
		int green = (int) ((rgb >> 8 & 0xFF) * light);
		int blue = (int) ((rgb & 0xFF) * light);
		return 0xFF000000 | red << 16 | green << 8 | blue;
	}
}
