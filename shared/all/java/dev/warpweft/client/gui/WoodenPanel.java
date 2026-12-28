package dev.warpweft.client.gui;

/** The wooden look of this mod's screens, drawn without textures. */
final class WoodenPanel {

	static final int TEXT = 0xFF4A3322;
	static final int DARKEST = 0xFF2E1F15;
	static final int DARK = 0xFF5C412B;
	static final int SUNKEN = 0xFFA5875F;
	private static final int FRAME = 0xFF8A6443;
	static final int WOOD = 0xFFC9AE86;
	private static final int LIGHT = 0xFFE4CFAA;

	private WoodenPanel() {}

	static void draw(Canvas canvas, int x, int y, int width, int height) {
		canvas.fill(x + 1, y, x + width - 1, y + height, DARKEST);
		canvas.fill(x, y + 1, x + width, y + height - 1, DARKEST);
		canvas.fill(x + 1, y + 1, x + width - 1, y + height - 1, FRAME);
		canvas.fill(x + 2, y + 2, x + width - 2, y + height - 2, WOOD);
		canvas.fill(x + 2, y + 2, x + width - 2, y + 3, LIGHT);
	}

	/** A part that looks deeper than the rest. */
	static void drawSunken(Canvas canvas, int x, int y, int width, int height, int color) {
		canvas.fill(x - 1, y - 1, x + width + 1, y + height + 1, DARK);
		canvas.fill(x, y + height, x + width + 1, y + height + 1, LIGHT);
		canvas.fill(x + width, y, x + width + 1, y + height + 1, LIGHT);
		canvas.fill(x, y, x + width, y + height, color);
	}
}
