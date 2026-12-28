package dev.warpweft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Opening a screen is written differently in other versions of Minecraft. */
final class ScreenOpener {

	private ScreenOpener() {}

	static void open(Screen screen) {
		Minecraft.getInstance().gui
			.setScreen(screen);
	}
}
