package net.lopymine.specificslots.gui.widget;

import java.util.function.IntSupplier;
import net.lopymine.specificslots.render.GuiDraw;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public class ColorButton extends ActionButton {

	private final IntSupplier color;

	public ColorButton(int x, int y, int size, Component message, IntSupplier color, OnPress onPress) {
		super(x, y, size, size, message, null, onPress);
		this.color = color;
		this.setTooltip(Tooltip.create(message));
	}

	@Override
	//? if >=26.4 {
	/*protected void extractContents(GuiGraphicsExtractor graphics) {
	*///?} elif >=1.21.9 {
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?} else {
	/*protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	*///?}
		int x = this.getX();
		int y = this.getY();
		int right = x + this.getWidth();
		int bottom = y + this.getHeight();
		graphics.fill(x, y, right, bottom, (this.isHovered() || this.isFocused()) ? 0xFFFFFFFF : 0xFF000000);
		GuiDraw.checker(graphics, x + 1, y + 1, right - 1, bottom - 1);
		graphics.fill(x + 1, y + 1, right - 1, bottom - 1, this.color.getAsInt());
	}
}
