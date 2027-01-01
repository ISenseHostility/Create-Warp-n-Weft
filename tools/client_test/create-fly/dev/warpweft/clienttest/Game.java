package dev.warpweft.clienttest;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.mojang.blaze3d.platform.InputConstants;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.TooltipBehaviour;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import com.zurrtum.create.client.ponder.foundation.PonderScene;
import com.zurrtum.create.client.ponder.foundation.registration.PonderLocalization;
import com.zurrtum.create.client.ponder.foundation.ui.PonderUI;

import dev.warpweft.WarpWeft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.entity.BlockEntity;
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

	/** What the goggles show about this block. Empty if they don't show anything. */
	static List<Component> goggleLines(BlockPos pos) {
		List<Component> lines = new ArrayList<>();
		if (BlockEntityBehaviour.get(Minecraft.getInstance().level, pos,
			TooltipBehaviour.TYPE) instanceof IHaveGoggleInformation block)
			block.addToGoggleTooltip(lines, false);
		return lines;
	}

	// Ponder

	static boolean hasPonderScenes(String item) {
		return PonderIndex.getSceneAccess()
			.doScenesExistForId(WarpWeft.id(item));
	}

	static void openPonder(String item) {
		open(PonderUI.of(WarpWeft.id(item)));
	}

	private static PonderScene ponder() {
		return ((PonderUI) screen()).getActiveScene();
	}

	static String ponderName() {
		return ponder().getId()
			.getPath();
	}

	static int ponderLength() {
		return ponder().getTotalTime();
	}

	/** The names of the texts in this scene. */
	static List<String> ponderTexts() {
		return List.copyOf(((PonderLocalization) PonderIndex.getLangAccess()).specific.get(ponder().getId())
			.keySet());
	}

	static void seekPonder(int ticks) {
		((PonderUI) screen()).seekToTime(ticks);
	}

	static BlockEntity ponderBlock(BlockPos pos) {
		return ponder().getLevel()
			.getBlockEntity(pos);
	}
}
