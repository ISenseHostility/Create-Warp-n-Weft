package dev.warpweft.clienttest;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** What is written differently in 26.x. */
final class Game {

	private Game() {}

	static Screen screen() {
		return Minecraft.getInstance().screen;
	}

	static void open(Screen screen) {
		Minecraft.getInstance()
			.setScreen(screen);
	}

	static void createFlatWorld(String name) throws ReflectiveOperationException {
		LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
			new GameRules(), WorldDataConfiguration.DEFAULT);
		Function<RegistryAccess, WorldDimensions> flat = registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
			.getHolderOrThrow(WorldPresets.FLAT)
			.value()
			.createWorldDimensions();
		WorldOptions options = new WorldOptions(1, false, false);
		// 1.21.1 also wants to know which screen to go back to.
		Method create = Arrays.stream(WorldOpenFlows.class.getMethods())
			.filter(method -> method.getName()
				.equals("createFreshLevel"))
			.findFirst()
			.orElseThrow();
		Object[] arguments = { name, settings, options, flat, screen() };
		create.invoke(Minecraft.getInstance()
			.createWorldOpenFlows(), Arrays.copyOf(arguments, create.getParameterCount()));
	}

	static void press(Screen screen, double x, double y) {
		screen.mouseClicked(x, y, 0);
	}

	static void drag(Screen screen, double fromX, double fromY, double x, double y) {
		screen.mouseDragged(x, y, 0, x - fromX, y - fromY);
	}

	static void release(Screen screen, double x, double y) {
		screen.mouseReleased(x, y, 0);
	}

	/** Takes what is in this slot, or puts down what the mouse holds. */
	static void clickSlot(int slot) {
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.gameMode.handleInventoryMouseClick(minecraft.player.containerMenu.containerId, slot, 0, ClickType.PICKUP,
			minecraft.player);
	}

	/** Like the number keys. The game itself tells the server. */
	static void selectSlot(int slot) {
		Minecraft.getInstance().player.getInventory().selected = slot;
	}
}
