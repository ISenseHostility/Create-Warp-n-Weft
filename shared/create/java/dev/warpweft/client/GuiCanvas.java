package dev.warpweft.client;

import dev.warpweft.client.gui.Canvas;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

record GuiCanvas(GuiGraphics graphics, Font font) implements Canvas {

	@Override
	public void fill(int left, int top, int right, int bottom, int color) {
		graphics.fill(left, top, right, bottom, color);
	}

	@Override
	public void text(Component text, int x, int y, int color) {
		graphics.drawString(font, text, x, y, color, false);
	}

	@Override
	public int width(Component text) {
		return font.width(text);
	}
}
