package net.lopymine.specificslots.gui.widget;

import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.render.GuiDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}

public class OpacitySlider extends AbstractSliderButton {

	public static final int HEIGHT = 12;

	private static final Identifier ICON = SpecificSlots.id("icon/opacity");
	//? if <1.20.2 {
	/*private static final Identifier SLIDER_LOCATION = GuiDraw.vanilla("textures/gui/slider.png");
	*///?}

	private final int left;
	private final int right;
	private final OpacityConsumer onChange;
	private final Runnable onSave;

	public OpacitySlider(int x, int y, int width, OpacityConsumer onChange, Runnable onSave) {
		super(x, y, width, HEIGHT, Component.empty(), 1.0);
		this.left     = x;
		this.right    = x + width;
		this.onChange = onChange;
		this.onSave   = onSave;
		int gap = 4;
		int side = Math.max(ActionButton.ICON_SIZE, Minecraft.getInstance().font.width("100%")) + gap;
		this.setX(x + side);
		this.setWidth(width - side * 2);
		this.updateMessage();
	}

	public void placeMarker(MarkerButton marker, float opacity) {
		int handleWidth = 8;
		int handleX = this.getX() + (int) (opacity * (this.getWidth() - handleWidth));
		Component message = SpecificSlots.text("screen.profiles.opacity.default", Math.round(opacity * 100.0F));
		marker.setPosition(handleX + (handleWidth - MarkerButton.WIDTH) / 2, this.getY() + this.getHeight());
		marker.setMessage(message);
		marker.setTooltip(Tooltip.create(message));
	}

	public void setOpacity(float opacity) {
		this.value = Mth.clamp(opacity, 0.0F, 1.0F);
		this.updateMessage();
	}

	private float getOpacity() {
		return Math.round(this.value * 100.0) / 100.0F;
	}

	private int getPercent() {
		return Math.round(this.getOpacity() * 100.0F);
	}

	@Override
	//? if >=26.4 {
	/*public void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		float a = graphics.partialTicks();
	*///?} else {
	public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?}
		//? if >=1.20.2 {
		super.extractWidgetRenderState(graphics/*? if <26.4 {*/, mouseX, mouseY, a/*?}*/);
		//?} else {
		/*int handleWidth = 8;
		int handleX = this.getX() + (int) (this.value * (this.getWidth() - handleWidth));
		int handleV = this.isHoveredOrFocused() ? 60 : 40;
		com.mojang.blaze3d.systems.RenderSystem.enableBlend();
		com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
		graphics.blitNineSliced(SLIDER_LOCATION, this.getX(), this.getY(), this.getWidth(), this.getHeight(), 20, 4, 200, 20, 0, 0);
		graphics.blitNineSliced(SLIDER_LOCATION, handleX, this.getY(), handleWidth, this.getHeight(), 20, 4, 200, 20, 0, handleV);
		*///?}
		Font font = Minecraft.getInstance().font;
		String percent = this.getPercent() + "%";
		int size = ActionButton.ICON_SIZE;
		int iconY = this.getY() + (this.getHeight() - size) / 2;
		GuiDraw.sprite(graphics, ICON, this.left, iconY, size, size);
		graphics.text(font, percent, this.right - font.width(percent), this.getY() + 2, 0xFFFFFFFF, true);
		if (mouseX >= this.left && mouseX < this.left + size && mouseY >= iconY && mouseY < iconY + size) {
			GuiDraw.tooltip(graphics, font, this.getMessage(), mouseX, mouseY);
		}
	}

	@Override
	//? if >=1.21.9 {
	public void extractScrollingStringOverContents(ActiveTextCollector collector, Component message, int margin) {
	//?} else {
	/*protected void renderScrollingString(GuiGraphicsExtractor graphics, Font font, int margin, int color) {
	*///?}
	}

	@Override
	protected void updateMessage() {
		this.setMessage(SpecificSlots.text("screen.profiles.opacity", this.getPercent()));
	}

	@Override
	protected void applyValue() {
		this.onChange.accept(this.getOpacity());
	}

	@Override
	//? if >=1.21.9 {
	public void onRelease(MouseButtonEvent event) {
		super.onRelease(event);
	//?} else {
	/*public void onRelease(double mouseX, double mouseY) {
		super.onRelease(mouseX, mouseY);
	*///?}
		this.onSave.run();
	}

	@FunctionalInterface
	public interface OpacityConsumer {

		void accept(float opacity);

	}
}
