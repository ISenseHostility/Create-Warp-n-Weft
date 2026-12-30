package dev.warpweft.clienttest;

import java.util.function.Function;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** What is written differently before 26.x. */
final class Game {

	private Game() {}

	/** 26.1.2 has this in another place than newer versions, but with the same names. */
	private static Object screenHolder() throws ReflectiveOperationException {
		Minecraft minecraft = Minecraft.getInstance();
		try {
			Minecraft.class.getField("screen");
			return minecraft;
		} catch (NoSuchFieldException e) {
			return Minecraft.class.getField("gui")
				.get(minecraft);
		}
	}

	static Screen screen() {
		try {
			Object holder = screenHolder();
			// The game is still starting
			if (holder == null)
				return null;
			return (Screen) (holder instanceof Minecraft ? Minecraft.class.getField("screen")
				.get(holder)
				: holder.getClass()
					.getMethod("screen")
					.invoke(holder));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static void open(Screen screen) {
		try {
			Object holder = screenHolder();
			holder.getClass()
				.getMethod("setScreen", Screen.class)
				.invoke(holder, screen);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static void createFlatWorld(String name) {
		LevelSettings settings = new LevelSettings(name, GameType.CREATIVE,
			new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
		Function<HolderLookup.Provider, WorldDimensions> flat =
			registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
				.getOrThrow(WorldPresets.FLAT)
				.value()
				.createWorldDimensions();
		Minecraft.getInstance()
			.createWorldOpenFlows()
			.createFreshLevel(name, settings, new WorldOptions(1, false, false), flat, screen());
	}

	private static MouseButtonEvent mouse(double x, double y) {
		return new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
	}

	static void press(Screen screen, double x, double y) {
		screen.mouseClicked(mouse(x, y), false);
	}

	static void drag(Screen screen, double fromX, double fromY, double x, double y) {
		screen.mouseDragged(mouse(x, y), x - fromX, y - fromY);
	}

	static void release(Screen screen, double x, double y) {
		screen.mouseReleased(mouse(x, y));
	}

	/** Takes what is in this slot, or puts down what the mouse holds. */
	static void clickSlot(int slot) {
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.gameMode.handleContainerInput(minecraft.player.containerMenu.containerId, slot, 0, ContainerInput.PICKUP,
			minecraft.player);
	}

	/** Like the number keys. The game itself tells the server. */
	static void selectSlot(int slot) {
		Minecraft.getInstance().player.getInventory()
			.setSelectedSlot(slot);
	}
}
