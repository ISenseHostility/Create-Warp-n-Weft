package dev.warpweft.client;

import dev.warpweft.card.CardEditor;
import dev.warpweft.card.PunchedCards;
import dev.warpweft.client.gui.CardPanel;
import dev.warpweft.weave.CardChain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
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
	public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
		return panel.mouseClicked(event.x(), event.y()) || super.mouseClicked(event, isDoubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		return panel.mouseDragged(event.x(), event.y()) || super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		panel.mouseReleased();
		return super.mouseReleased(event);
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
