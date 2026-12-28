package dev.warpweft.client;

import java.util.List;

import dev.warpweft.client.gui.LoomPanel;
import dev.warpweft.loom.LoomMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Connects the {@link LoomPanel} to the game. */
public class LoomScreen extends AbstractContainerScreen<LoomMenu> {

	private final LoomPanel panel;

	public LoomScreen(LoomMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, LoomPanel.WIDTH, LoomPanel.HEIGHT);
		panel = new LoomPanel(menu, button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button));
	}

	@Override
	protected void init() {
		super.init();
		panel.moveTo(leftPos, topPos);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(graphics, mouseX, mouseY, partialTicks);
		panel.draw(new GuiCanvas(graphics, font), mouseX, mouseY, partialTicks, minecraft.hasShiftDown());
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		panel.drawTexts(new GuiCanvas(graphics, font), title);
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
		List<Component> tooltip = panel.getTooltip(mouseX, mouseY);
		if (!tooltip.isEmpty())
			graphics.setComponentTooltipForNextFrame(font, tooltip, mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
		return panel.mouseClicked(event.x(), event.y(), event.hasShiftDown()) || super.mouseClicked(event, isDoubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		return panel.mouseDragged(event.x(), event.y(), event.hasShiftDown()) || super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		return panel.mouseReleased() || super.mouseReleased(event);
	}
}
