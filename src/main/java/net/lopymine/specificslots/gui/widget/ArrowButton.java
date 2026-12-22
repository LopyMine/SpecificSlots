package net.lopymine.specificslots.gui.widget;

import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.render.GuiDraw;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ArrowButton extends Button {

	public static final int WIDTH = 15;
	public static final int HEIGHT = 18;

	private final Identifier sprite;
	private final Identifier highlightedSprite;

	public ArrowButton(String name, Component message, OnPress onPress) {
		super(0, 0, WIDTH, HEIGHT, message, onPress, DEFAULT_NARRATION);
		this.sprite            = SpecificSlots.id("icon/" + name);
		this.highlightedSprite = SpecificSlots.id("icon/" + name + "_highlighted");
	}

	@Override
	//? if >=26.4 {
	/*protected void extractContents(GuiGraphicsExtractor graphics) {
	*///?} elif >=1.21.9 {
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?} else {
	/*protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	*///?}
		int width = 9;
		int height = 12;
		int x = this.getX() + (this.getWidth() - width) / 2;
		int y = this.getY() + (this.getHeight() - height) / 2;
		Identifier texture = this.active && this.isHovered() ? this.highlightedSprite : this.sprite;
		GuiDraw.sprite(graphics, texture, x, y, width, height, Argb.white(this.active ? this.alpha : this.alpha * 0.35F));
	}
}
