package dev.warpweft.client.gui;

import net.minecraft.network.chat.Component;

/** What the screens draw with. Every version of Minecraft has its own class for that. */
public interface Canvas {

	void fill(int left, int top, int right, int bottom, int color);

	/** Without a shadow. */
	void text(Component text, int x, int y, int color);

	int width(Component text);
}
