package net.lopymine.specificslots.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class MarkerButton extends Button {

	public static final int WIDTH = 9;
	public static final int HEIGHT = 5;

	public MarkerButton(OnPress onPress) {
		super(0, 0, WIDTH, HEIGHT, Component.empty(), onPress, DEFAULT_NARRATION);
	}

	@Override
	//? if >=26.4 {
	/*protected void extractContents(GuiGraphicsExtractor graphics) {
	*///?} elif >=1.21.9 {
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?} else {
	/*protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	*///?}
		int center = this.getX() + WIDTH / 2;
		int y = this.getY() + 1;
		int color = this.isHovered() || this.isFocused() ? 0xFFFFFFFF : 0xFFA0A0A0;
		int rows = 3;
		for (int row = 0; row < rows; row++) {
			graphics.fill(center - row + 1, y + row + 1, center + row + 2, y + row + 2, 0xFF000000);
		}
		for (int row = 0; row < rows; row++) {
			graphics.fill(center - row, y + row, center + row + 1, y + row + 1, color);
		}
	}
}
