package net.lopymine.specificslots.gui.widget;

import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.SpecificSlotsPaletteConfig;
import net.lopymine.specificslots.render.GuiDraw;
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

	private static final int SPECTRUM_HEIGHT = 4;

	private final SpecificSlotsPaletteConfig palette;
	private final boolean spectrumVisible;
	private int dragging = -1;

	public SpectrumSlider(int x, int y, int width, SpecificSlotsPaletteConfig palette) {
		super(x, y, width, getHeight(palette), Component.empty());
		this.palette         = palette;
		this.spectrumVisible = isSpectrumVisible(palette);
	}

	public static int getHeight(SpecificSlotsPaletteConfig palette) {
		return isSpectrumVisible(palette) ? 30 : 27;
	}

	private static boolean isSpectrumVisible(SpecificSlotsPaletteConfig palette) {
		return palette.getMode() == PaletteMode.GRADIENT;
	}

	@Override
	//? if >=26.4 {
	/*protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
		int mouseX = graphics.mouseX();
	*///?} else {
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?}
		Font font = Minecraft.getInstance().font;
		float opacity = SpecificSlotsConfig.getInstance().getShadowsConfig().getShadowOpacity();
		int left = this.getX();
		int right = left + this.getWidth();
		int top = this.getY();
		int barTop = top + (this.spectrumVisible ? SPECTRUM_HEIGHT + 2 : 3);
		int barBottom = barTop + 13;

		if (this.spectrumVisible) {
			for (int x = left; x < right; x++) {
				float progress = (x - left) / (float) Math.max(1, this.getWidth() - 1);
				int gray = Math.round((1.0F - progress) * 255.0F);
				graphics.fill(x, top, x + 1, top + SPECTRUM_HEIGHT, Argb.color(255, gray, gray, gray));
			}
		}

		for (int zone = 0; zone < this.palette.getShadeCount(); zone++) {
			int x0 = this.toX(this.palette.getStart(zone));
			int x1 = this.toX(this.palette.getEnd(zone));
			if (x1 <= x0) {
				continue;
			}
			int shade = this.palette.getShade(zone);
			if (Argb.alpha(shade) == 0) {
				GuiDraw.checker(graphics, x0, barTop, x1, barBottom);
			} else {
				int alpha = Mth.clamp(Math.round(Argb.alpha(shade) * opacity), 0, 255);
				graphics.fill(x0, barTop, x1, barBottom, 0xFF8B8B8B);
				graphics.fill(x0, barTop, x1, barBottom, Argb.color(alpha, shade));
			}
			String label = this.palette.getPercent(zone) + "%";
			if (font.width(label) + 2 <= x1 - x0) {
				graphics.centeredText(font, label, (x0 + x1) / 2, barBottom + 3, 0xFFFFFFFF);
			}
		}
		graphics.outline(left - 1, barTop - 1, this.getWidth() + 2, barBottom - barTop + 2, 0xFF000000);

		int hovered = this.dragging >= 0 ? this.dragging : (this.isHovered() ? this.nearestHandle(mouseX) : -1);
		for (int i = 0; i < this.palette.getThresholds().size(); i++) {
			int x = this.toX(this.palette.getThresholds().get(i));
			graphics.fill(x - 2, barTop - 3, x + 2, barBottom + 3, 0xFF000000);
			graphics.fill(x - 1, barTop - 2, x + 1, barBottom + 2, i == hovered ? 0xFFFFD54F : 0xFFFFFFFF);
		}
	}

	private int toX(float value) {
		return this.getX() + Math.round(value * (this.getWidth() - 1));
	}

	private int nearestHandle(double mouseX) {
		int best = -1;
		double bestDistance = Double.MAX_VALUE;
		for (int i = 0; i < this.palette.getThresholds().size(); i++) {
			int x = this.toX(this.palette.getThresholds().get(i));
			double distance = Math.abs(x - mouseX);
			boolean tie = Math.abs(distance - bestDistance) < 0.5;
			if (distance < bestDistance - 0.5 || (tie && mouseX >= x)) {
				best         = i;
				bestDistance = Math.min(distance, bestDistance);
			}
		}
		return best;
	}

	private void moveHandle(int index, double mouseX) {
		float value = (float) ((mouseX - this.getX()) / Math.max(1, this.getWidth() - 1));
		this.palette.setThreshold(index, Math.round(Mth.clamp(value, 0.0F, 1.0F) * 100.0F) / 100.0F);
	}

	@Override
	//? if >=1.21.9 {
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
	//?} else {
	/*public void onClick(double mouseX, double mouseY) {
	*///?}
		this.dragging = this.nearestHandle(mouseX);
		if (this.dragging >= 0) {
			this.moveHandle(this.dragging, mouseX);
		}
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
