package net.lopymine.specificslots.gui.widget;

import java.util.function.Supplier;
import lombok.Setter;
import net.lopymine.specificslots.render.GuiDraw;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class IconButton extends Button {

	private final Identifier icon;
	private final int iconWidth;
	private final int iconHeight;
	@Setter
	@Nullable
	private Supplier<String> badge;

	public IconButton(int x, int y, int size, Identifier icon, int iconWidth, int iconHeight, Component message, OnPress onPress) {
		super(x, y, size, size, message, onPress, DEFAULT_NARRATION);
		this.icon       = icon;
		this.iconWidth  = iconWidth;
		this.iconHeight = iconHeight;
		this.setTooltip(Tooltip.create(message));
	}

	//? if >=1.21.9 {
	@Override
	//? if >=26.4 {
	/*protected void extractContents(GuiGraphicsExtractor graphics) {
	*///?} else {
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?}
		this.extractDefaultSprite(graphics);
		this.renderIcon(graphics);
	}
	//?} else {
	/*@Override
	public void renderString(GuiGraphicsExtractor graphics, Font font, int color) {
		this.renderIcon(graphics);
	}
	*///?}

	private void renderIcon(GuiGraphicsExtractor graphics) {
		int color = Argb.white(this.active ? this.alpha : this.alpha * 0.45F);
		int x = this.getX() + (this.getWidth() - this.iconWidth) / 2;
		int y = this.getY() + (this.getHeight() - this.iconHeight) / 2;
		GuiDraw.sprite(graphics, this.icon, x, y, this.iconWidth, this.iconHeight, color);

		String text = this.badge == null ? null : this.badge.get();
		if (text != null && !text.isEmpty()) {
			Font font = Minecraft.getInstance().font;
			graphics.text(font, text, this.getX() + this.getWidth() - font.width(text), this.getY() + this.getHeight() - 7, 0xFFFFD54F, true);
		}
	}
}
