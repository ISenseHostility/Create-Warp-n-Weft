package dev.warpweft.version;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Things that screens do differently in other versions of Minecraft. */
public final class Screens {

	private Screens() {}

	/** Call this before drawing a screen. */
	public static void darkenWorld(Screen screen, GuiGraphics graphics) {
		screen.renderBackground(graphics);
	}
}
