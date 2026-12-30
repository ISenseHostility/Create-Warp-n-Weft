package dev.warpweft.client.gui;

import java.util.List;
import java.util.function.IntConsumer;

import dev.warpweft.client.LoomShapes;
import dev.warpweft.loom.Loom;
import dev.warpweft.loom.LoomMenu;
import dev.warpweft.loom.ThreadSpoolItem;
import dev.warpweft.weave.ThreadColors;
import dev.warpweft.weave.Weave;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;

/**
 * The screen of the loom. On the left is what the cloth is going to look like, with the color of each warp thread above
 * its column and the shuttle next to its row. Rows that aren't done yet are pale. Click or drag with a spool to change
 * colors.
 */
public class LoomPanel {

	public static final int WIDTH = 214;
	public static final int HEIGHT = 230;

	private static final int MARGIN = 9;
	private static final int THREAD = 6;
	private static final int CLOTH_X = 28;
	private static final int CLOTH_Y = 30;
	private static final int CLOTH_SIZE = Weave.SIZE * THREAD;
	private static final int WARP_Y = 18;
	private static final int WARP_HEIGHT = 9;
	private static final int SHUTTLE_SIZE = 12;
	private static final int PALE = 0x90C9AE86;

	private static final int NONE = -1;

	private final LoomMenu menu;
	private final IntConsumer sendButton;
	private int left;
	private int top;
	private int lastPressed = NONE;

	/** @param sendButton tells the server which button of the {@link LoomMenu} was pressed */
	public LoomPanel(LoomMenu menu, IntConsumer sendButton) {
		this.menu = menu;
		this.sendButton = sendButton;
	}

	public void moveTo(int left, int top) {
		this.left = left;
		this.top = top;
	}

	// Drawing

	public void draw(Canvas canvas, int mouseX, int mouseY, float partialTicks, boolean isShiftDown) {
		WoodenPanel.draw(canvas, left, top, WIDTH, HEIGHT);
		for (Slot slot : menu.slots)
			WoodenPanel.drawSunken(canvas, left + slot.x, top + slot.y, 16, 16, WoodenPanel.SUNKEN);
		Loom loom = menu.getLoom();
		if (loom == null)
			return;
		int hovered = findButton(mouseX, mouseY);
		drawWarp(canvas, loom, hovered, isShiftDown);
		drawCloth(canvas, loom, partialTicks);
		drawShuttle(canvas, loom, hovered);
	}

	private void drawWarp(Canvas canvas, Loom loom, int hovered, boolean isShiftDown) {
		int x = left + CLOTH_X;
		int y = top + WARP_Y;
		WoodenPanel.drawSunken(canvas, x, y, CLOTH_SIZE, WARP_HEIGHT, WoodenPanel.DARK);
		for (int column = 0; column < Weave.SIZE; column++)
			drawThread(canvas, x + column * THREAD, y, THREAD, WARP_HEIGHT, true, Weave.color(loom.getWarpSetup(), column),
				hovered == column || isWarp(hovered) && isShiftDown);
	}

	private void drawCloth(Canvas canvas, Loom loom, float partialTicks) {
		int x = left + CLOTH_X;
		int y = top + CLOTH_Y;
		WoodenPanel.drawSunken(canvas, x, y, CLOTH_SIZE, CLOTH_SIZE, WoodenPanel.DARK);
		Weave cloth = loom.getPlannedCloth();
		for (int row = 0; row < Weave.SIZE; row++)
			for (int column = 0; column < Weave.SIZE; column++)
				drawThread(canvas, x + column * THREAD, y + (Weave.SIZE - 1 - row) * THREAD, THREAD, THREAD,
					cloth.isWarpOnTop(column, row), cloth.colorAt(column, row), false);
		float done = loom.getRowsWoven() + LoomShapes.beat(loom.getProgress(partialTicks));
		int edge = y + CLOTH_SIZE - Math.round(done * THREAD);
		canvas.fill(x, y, x + CLOTH_SIZE, edge, PALE);
		canvas.fill(x, edge - 1, x + CLOTH_SIZE, edge, WoodenPanel.DARKEST);
	}

	private void drawShuttle(Canvas canvas, Loom loom, int hovered) {
		int x = left + MARGIN;
		int y = findShuttle(loom);
		WoodenPanel.drawSunken(canvas, x, y, SHUTTLE_SIZE, SHUTTLE_SIZE, WoodenPanel.DARK);
		for (int i = 0; i < 3; i++)
			drawThread(canvas, x, y + i * 4, SHUTTLE_SIZE, 4, false, loom.getShuttle(), hovered == LoomMenu.BUTTON_SHUTTLE);
	}

	private static void drawThread(Canvas canvas, int x, int y, int width, int height, boolean isUpright, DyeColor color,
		boolean isBright) {
		int rgb = ThreadColors.rgb(color);
		canvas.fill(x, y, x + width, y + height, ThreadColors.shaded(rgb, 1));
		int dark = ThreadColors.shaded(rgb, 0.78f);
		if (isUpright)
			canvas.fill(x + width - 1, y, x + width, y + height, dark);
		else
			canvas.fill(x, y + height - 1, x + width, y + height, dark);
		if (isBright)
			canvas.fill(x, y, x + width, y + height, 0x59FFFFFF);
	}

	/** Compared to the corner of the panel, unlike the rest. */
	public void drawTexts(Canvas canvas, Component title) {
		canvas.text(title, MARGIN, 6, WoodenPanel.TEXT);
		if (menu.getLoom() != null)
			canvas.text(menu.getLoom()
				.getStatusText(), MARGIN, CLOTH_Y + CLOTH_SIZE + 6, WoodenPanel.TEXT);
	}

	/** What to show next to the mouse. Empty if there is nothing to tell. */
	public List<Component> getTooltip(double mouseX, double mouseY) {
		int button = findButton(mouseX, mouseY);
		if (button == NONE || ThreadSpoolItem.colorOf(menu.getCarried()) != null)
			return List.of();
		Loom loom = menu.getLoom();
		if (button == LoomMenu.BUTTON_SHUTTLE)
			return List.of(Component.translatable("warpweft.loom.shuttle", colorName(loom.getShuttle())),
				hint("warpweft.loom.shuttle.hint"));
		Component thread =
			Component.translatable("warpweft.loom.warp", button + 1, colorName(Weave.color(loom.getWarpSetup(), button)));
		Component hint = hint("warpweft.loom.warp.hint");
		if (!loom.hasNewWarpWaiting())
			return List.of(thread, hint);
		return List.of(thread, Component.translatable("warpweft.loom.warp.waiting")
			.withStyle(ChatFormatting.GOLD), hint);
	}

	private static Component colorName(DyeColor color) {
		return Component.translatable("color.minecraft." + color.getName());
	}

	private static Component hint(String key) {
		return Component.translatable(key)
			.withStyle(ChatFormatting.GRAY);
	}

	// The mouse

	/** The top of the shuttle, which is next to the row that is being woven. */
	private int findShuttle(Loom loom) {
		int row = Math.min(loom.getRowsWoven(), Weave.SIZE - 1);
		int y = CLOTH_Y + (Weave.SIZE - 1 - row) * THREAD + (THREAD - SHUTTLE_SIZE) / 2;
		return top + Math.min(y, CLOTH_Y + CLOTH_SIZE - SHUTTLE_SIZE);
	}

	private static boolean isWarp(int button) {
		return button >= 0 && button < Weave.SIZE;
	}

	private int findButton(double mouseX, double mouseY) {
		if (menu.getLoom() == null)
			return NONE;
		if (isInside(mouseX, mouseY, left + CLOTH_X, top + WARP_Y, CLOTH_SIZE, WARP_HEIGHT))
			return (int) (mouseX - left - CLOTH_X) / THREAD;
		if (isInside(mouseX, mouseY, left + MARGIN, findShuttle(menu.getLoom()), SHUTTLE_SIZE, SHUTTLE_SIZE))
			return LoomMenu.BUTTON_SHUTTLE;
		return NONE;
	}

	private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	private void press(int button, boolean isShiftDown) {
		if (isWarp(button) && isShiftDown)
			button = LoomMenu.BUTTON_WHOLE_WARP;
		if (button == lastPressed)
			return;
		lastPressed = button;
		sendButton.accept(button);
	}

	/** Returns whether the click was on something. */
	public boolean mouseClicked(double mouseX, double mouseY, boolean isShiftDown) {
		lastPressed = NONE;
		int button = findButton(mouseX, mouseY);
		if (button == NONE)
			return false;
		press(button, isShiftDown);
		return true;
	}

	public boolean mouseDragged(double mouseX, double mouseY, boolean isShiftDown) {
		int button = findButton(mouseX, mouseY);
		if (!isWarp(button) || !isWarp(lastPressed))
			return lastPressed != NONE;
		// Someone who drags fast skips threads, so visit all of them on the way.
		while (lastPressed != button && isWarp(lastPressed))
			press(lastPressed + Integer.signum(button - lastPressed), isShiftDown);
		return true;
	}

	public boolean mouseReleased() {
		boolean wasPressed = lastPressed != NONE;
		lastPressed = NONE;
		return wasPressed;
	}
}
