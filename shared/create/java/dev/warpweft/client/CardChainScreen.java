package dev.warpweft.client;

import dev.warpweft.card.CardEditor;
import dev.warpweft.card.PunchedCards;
import dev.warpweft.client.gui.CardPanel;
import dev.warpweft.version.Screens;
import dev.warpweft.weave.CardChain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

/** Connects the {@link CardPanel} to the game. */
public class CardChainScreen extends Screen {

	private final InteractionHand hand;
	private final CardChain original;
	private final CardPanel panel;

	public CardChainScreen(InteractionHand hand, CardChain cards) {
		super(Component.translatable("item.warpweft.card_chain"));
		this.hand = hand;
		original = cards;
		panel = new CardPanel(cards, CardEditor.inOtherHand(Minecraft.getInstance().player, hand));
	}

	@Override
	protected void init() {
		panel.moveToMiddle(width, height);
		addRenderableOnly((graphics, mouseX, mouseY, partialTicks) -> panel.draw(new GuiCanvas(graphics, font), title, mouseX,
			mouseY));
		for (CardPanel.Button button : panel.getButtons(CommonComponents.GUI_DONE, this::onClose))
			addRenderableWidget(Button.builder(button.text(), pressed -> button.action()
				.run())
				.bounds(button.x(), button.y(), button.width(), button.height())
				.build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		Screens.darkenWorld(this, graphics);
		super.render(graphics, mouseX, mouseY, partialTicks);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		return panel.mouseClicked(mouseX, mouseY) || super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		return panel.mouseDragged(mouseX, mouseY) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		panel.mouseReleased();
		return super.mouseReleased(mouseX, mouseY, button);
	}

	/** Saves the cards, however the screen was closed. */
	@Override
	public void removed() {
		if (!panel.getCards()
			.equals(original))
			ClientPlatform.send(new PunchedCards(hand == InteractionHand.OFF_HAND, panel.getCards()));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
