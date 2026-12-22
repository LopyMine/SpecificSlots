package net.lopymine.specificslots.gui.widget;

import net.lopymine.specificslots.config.SpecificSlotsConfig;
import net.lopymine.specificslots.config.sub.SpecificSlotsShadowsConfig;
import net.lopymine.specificslots.shadow.ShadowGenerator;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.*;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;

//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}

public class SpectrumSlider extends AbstractWidget {

	public static final int HEIGHT = 30;

	private final float[] values;
	private final Runnable onChange;
	private int dragging = -1;

	public SpectrumSlider(int x, int y, int width, float[] values, Runnable onChange) {
		super(x, y, width, HEIGHT, Component.empty());
		this.values   = values;
		this.onChange = onChange;
	}

	@Override
	//? if >=26.4 {
	/*protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
		int mouseX = graphics.mouseX();
	*///?} else {
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?}
		Font font = Minecraft.getInstance().font;
		SpecificSlotsShadowsConfig config = SpecificSlotsConfig.getInstance().getShadowsConfig();
		int left = this.getX();
		int right = left + this.getWidth();
		int top = this.getY();
		int barTop = top + 6;
		int barBottom = top + 19;

		for (int x = left; x < right; x++) {
			float progress = (x - left) / (float) Math.max(1, this.getWidth() - 1);
			int gray = Math.round((1.0F - progress) * 255.0F);
			graphics.fill(x, top, x + 1, top + 4, Argb.color(255, gray, gray, gray));
		}

		int[] levels = {0, ShadowGenerator.LIGHT, ShadowGenerator.MEDIUM, ShadowGenerator.DARK};
		float previous = 0.0F;
		for (int zone = 0; zone < 4; zone++) {
			float next = zone < 3 ? this.values[zone] : 1.0F;
			int x0 = this.toX(previous);
			int x1 = this.toX(next);
			if (x1 > x0) {
				if (zone == 0) {
					this.extractChecker(graphics, x0, barTop, x1, barBottom);
				} else {
					graphics.fill(x0, barTop, x1, barBottom, 0xFF8B8B8B);
					int alpha = Mth.clamp(Math.round(levels[zone] * config.getShadowOpacity()), 0, 255);
					graphics.fill(x0, barTop, x1, barBottom, Argb.color(alpha, config.getShadowColor()));
				}
				String label = Math.round((next - previous) * 100.0F) + "%";
				if (font.width(label) + 2 <= x1 - x0) {
					graphics.centeredText(font, label, (x0 + x1) / 2, barBottom + 3, 0xFFFFFFFF);
				}
			}
			previous = next;
		}
		graphics.outline(left - 1, barTop - 1, this.getWidth() + 2, barBottom - barTop + 2, 0xFF000000);

		int hovered = this.dragging >= 0 ? this.dragging : (this.isHovered() ? this.nearestHandle(mouseX) : -1);
		for (int i = 0; i < this.values.length; i++) {
			int x = this.toX(this.values[i]);
			graphics.fill(x - 2, barTop - 3, x + 2, barBottom + 3, 0xFF000000);
			graphics.fill(x - 1, barTop - 2, x + 1, barBottom + 2, i == hovered ? 0xFFFFD54F : 0xFFFFFFFF);
		}
	}

	private void extractChecker(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1) {
		int cell = 3;
		for (int y = y0; y < y1; y += cell) {
			for (int x = x0; x < x1; x += cell) {
				boolean light = ((x - x0) / cell + (y - y0) / cell) % 2 == 0;
				graphics.fill(x, y, Math.min(x + cell, x1), Math.min(y + cell, y1), light ? 0xFFA6A6A6 : 0xFF8B8B8B);
			}
		}
	}

	private int toX(float value) {
		return this.getX() + Math.round(value * (this.getWidth() - 1));
	}

	private int nearestHandle(double mouseX) {
		int best = 0;
		double bestDistance = Double.MAX_VALUE;
		for (int i = 0; i < this.values.length; i++) {
			double distance = Math.abs(this.toX(this.values[i]) - mouseX);
			boolean tie = Math.abs(distance - bestDistance) < 0.5;
			if (distance < bestDistance - 0.5 || (tie && mouseX >= this.toX(this.values[i]))) {
				best         = i;
				bestDistance = Math.min(distance, bestDistance);
			}
		}
		return best;
	}

	private void moveHandle(int index, double mouseX) {
		float value = (float) ((mouseX - this.getX()) / Math.max(1, this.getWidth() - 1));
		value = Math.round(Mth.clamp(value, 0.0F, 1.0F) * 100.0F) / 100.0F;
		float lower = index > 0 ? this.values[index - 1] : 0.0F;
		float upper = index < this.values.length - 1 ? this.values[index + 1] : 1.0F;
		float clamped = Mth.clamp(value, lower, upper);
		if (clamped != this.values[index]) {
			this.values[index] = clamped;
			this.onChange.run();
		}
	}

	@Override
	//? if >=1.21.9 {
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
	//?} else {
	/*public void onClick(double mouseX, double mouseY) {
	*///?}
		this.dragging = this.nearestHandle(mouseX);
		this.moveHandle(this.dragging, mouseX);
	}

	@Override
	//? if >=1.21.9 {
	protected void onDrag(MouseButtonEvent event, double dx, double dy) {
		double mouseX = event.x();
	//?} else {
	/*protected void onDrag(double mouseX, double mouseY, double dx, double dy) {
	*///?}
		if (this.dragging >= 0) {
			this.moveHandle(this.dragging, mouseX);
		}
	}

	@Override
	//? if >=1.21.9 {
	public void onRelease(MouseButtonEvent event) {
	//?} else {
	/*public void onRelease(double mouseX, double mouseY) {
	*///?}
		this.dragging = -1;
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		this.defaultButtonNarrationText(output);
	}
}
