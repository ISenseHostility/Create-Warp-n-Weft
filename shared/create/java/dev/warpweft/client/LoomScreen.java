package dev.warpweft.client;

import java.util.List;

import dev.warpweft.client.gui.LoomPanel;
import dev.warpweft.loom.LoomMenu;
import dev.warpweft.version.Screens;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Connects the {@link LoomPanel} to the game. */
public class LoomScreen extends AbstractContainerScreen<LoomMenu> {

	private final LoomPanel panel;

	public LoomScreen(LoomMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		imageWidth = LoomPanel.WIDTH;
		imageHeight = LoomPanel.HEIGHT;
		panel = new LoomPanel(menu, button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button));
	}

	@Override
	protected void init() {
		super.init();
		panel.moveTo(leftPos, topPos);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		Screens.darkenWorld(this, graphics);
		super.render(graphics, mouseX, mouseY, partialTicks);
		renderTooltip(graphics, mouseX, mouseY);
		List<Component> tooltip = panel.getTooltip(mouseX, mouseY);
		if (!tooltip.isEmpty())
			graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
		panel.draw(new GuiCanvas(graphics, font), mouseX, mouseY, partialTicks, hasShiftDown());
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		panel.drawTexts(new GuiCanvas(graphics, font), title);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		return panel.mouseClicked(mouseX, mouseY, hasShiftDown()) || super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		return panel.mouseDragged(mouseX, mouseY, hasShiftDown()) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		return panel.mouseReleased() || super.mouseReleased(mouseX, mouseY, button);
	}
}
