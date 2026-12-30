package dev.warpweft.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

import dev.warpweft.weave.CardChain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/** The screen for punching cards. Card 1 is at the bottom, because it is woven first. Click or drag to punch holes. */
public class CardPanel {

	private static final int CELL = 10;
	private static final int GRID_SIZE = CardChain.COLUMNS * CELL;
	private static final int GRID_X = 26;
	private static final int GRID_Y = 22;
	private static final int BUTTON_X = GRID_X + GRID_SIZE + 10;
	private static final int BUTTON_WIDTH = 78;
	private static final int BUTTON_HEIGHT = 20;
	private static final int WIDTH = BUTTON_X + BUTTON_WIDTH + 10;
	private static final int HEIGHT = GRID_Y + GRID_SIZE + 24;

	private static final int CARD = 0xFFE3CD9C;
	private static final int CARD_EDGE = 0xFFC9AF7C;
	private static final int HOLE = 0xFF3A2A1E;

	/** A normal button of the game, next to the cards. */
	public record Button(Component text, int x, int y, int width, int height, Runnable action) {}

	/** What the player has in the other hand, or null if those aren't cards. */
	private final CardChain others;
	private CardChain cards;
	private int left;
	private int top;

	private boolean isPainting;
	/** Whether dragging makes holes or fills them. */
	private boolean makesHoles;
	private double lastX;
	private double lastY;

	public CardPanel(CardChain cards, CardChain others) {
		this.cards = cards;
		this.others = others;
	}

	public CardChain getCards() {
		return cards;
	}

	public void moveToMiddle(int screenWidth, int screenHeight) {
		left = (screenWidth - WIDTH) / 2;
		top = (screenHeight - HEIGHT) / 2;
	}

	public List<Button> getButtons(Component doneText, Runnable done) {
		int y = top + GRID_Y - 1;
		List<Button> buttons = new ArrayList<>(List.of(
			button("more", y, cards -> cards.resized(Math.min(CardChain.MAX_CARDS, cards.size() + 1))),
			button("fewer", y + 22, cards -> cards.resized(Math.max(1, cards.size() - 1))),
			button("invert", y + 52, cards -> changeAll(cards, card -> ~card & CardChain.FULL_ROW)),
			button("mirror", y + 74, cards -> changeAll(cards, card -> Integer.reverse(card) >>> 16)),
			button("clear", y + 96, cards -> changeAll(cards, card -> 0)),
			new Button(doneText, left + BUTTON_X, y + GRID_SIZE - BUTTON_HEIGHT + 2, BUTTON_WIDTH, BUTTON_HEIGHT, done)));
		if (others != null)
			buttons.add(button("copy", y + 118, cards -> others));
		return buttons;
	}

	private Button button(String name, int y, UnaryOperator<CardChain> change) {
		return new Button(Component.translatable("warpweft.cards." + name), left + BUTTON_X, y, BUTTON_WIDTH, BUTTON_HEIGHT,
			() -> cards = change.apply(cards));
	}

	private static CardChain changeAll(CardChain cards, UnaryOperator<Integer> change) {
		return new CardChain(cards.cards()
			.stream()
			.map(change)
			.toList());
	}

	// Drawing

	public void draw(Canvas canvas, Component title, int mouseX, int mouseY) {
		int x = left + GRID_X;
		int y = top + GRID_Y;
		WoodenPanel.draw(canvas, left, top, WIDTH, HEIGHT);
		canvas.text(title, left + 9, top + 8, WoodenPanel.TEXT);
		Component size = Component.translatable("warpweft.cards.size", cards.size(), CardChain.MAX_CARDS);
		canvas.text(size, x + GRID_SIZE - canvas.width(size), top + 8, WoodenPanel.TEXT);
		canvas.text(Component.translatable("warpweft.cards.hint"), x, y + GRID_SIZE + 7, WoodenPanel.TEXT);
		WoodenPanel.drawSunken(canvas, x, y, GRID_SIZE, GRID_SIZE, WoodenPanel.SUNKEN);
		for (int card = 0; card < cards.size(); card++)
			drawCard(canvas, card, x, y + (CardChain.MAX_CARDS - 1 - card) * CELL, mouseX, mouseY);
	}

	private void drawCard(Canvas canvas, int card, int left, int y, int mouseX, int mouseY) {
		canvas.fill(left, y, left + GRID_SIZE, y + CELL - 1, CARD);
		canvas.fill(left, y + CELL - 2, left + GRID_SIZE, y + CELL - 1, CARD_EDGE);
		Component number = Component.literal(Integer.toString(card + 1));
		canvas.text(number, left - 4 - canvas.width(number), y + 1, WoodenPanel.TEXT);
		for (int column = 0; column < CardChain.COLUMNS; column++) {
			int x = left + column * CELL;
			if (cards.isPunched(card, column)) {
				canvas.fill(x + 2, y + 1, x + 8, y + 7, HOLE);
				canvas.fill(x + 1, y + 2, x + 9, y + 6, HOLE);
			} else
				canvas.fill(x + 4, y + 3, x + 6, y + 5, CARD_EDGE);
			if (mouseX >= x && mouseX < x + CELL && mouseY >= y && mouseY < y + CELL)
				canvas.fill(x, y, x + CELL, y + CELL - 1, 0x40FFFFFF);
		}
	}

	// The mouse

	/** Punches or fills the hole at this place. Returns false if there is no card there. */
	private boolean paint(double mouseX, double mouseY, boolean isStart) {
		int column = (int) Math.floor((mouseX - left - GRID_X) / CELL);
		int card = CardChain.MAX_CARDS - 1 - (int) Math.floor((mouseY - top - GRID_Y) / CELL);
		if (column < 0 || column >= CardChain.COLUMNS || card < 0 || card >= cards.size())
			return false;
		if (isStart)
			makesHoles = !cards.isPunched(card, column);
		if (cards.isPunched(card, column) != makesHoles) {
			cards = cards.withHole(card, column, makesHoles);
			Minecraft.getInstance()
				.getSoundManager()
				.play(SimpleSoundInstance.forUI(SoundEvents.WOODEN_BUTTON_CLICK_ON, makesHoles ? 1.6f : 1.2f, 0.2f));
		}
		return true;
	}

	/** Returns whether the click was on a card. */
	public boolean mouseClicked(double mouseX, double mouseY) {
		isPainting = paint(mouseX, mouseY, true);
		lastX = mouseX;
		lastY = mouseY;
		return isPainting;
	}

	public boolean mouseDragged(double mouseX, double mouseY) {
		if (!isPainting)
			return false;
		// Someone who drags fast skips holes, so visit all of them on the way.
		int steps = 1 + (int) (Math.max(Math.abs(mouseX - lastX), Math.abs(mouseY - lastY)) / 4);
		for (int i = 1; i <= steps; i++)
			paint(lastX + (mouseX - lastX) * i / steps, lastY + (mouseY - lastY) * i / steps, false);
		lastX = mouseX;
		lastY = mouseY;
		return true;
	}

	public void mouseReleased() {
		isPainting = false;
	}
}
