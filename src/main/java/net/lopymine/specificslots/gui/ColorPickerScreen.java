package net.lopymine.specificslots.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.awt.Color;
import java.util.function.IntConsumer;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.gui.widget.ProfilePanel;
import net.lopymine.specificslots.render.GuiDraw;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.9 {
import net.minecraft.client.input.*;
//?}

public class ColorPickerScreen extends Screen {

	private static final int PADDING = 7;
	private static final int FIELD_SIZE = 86;
	private static final int BAR_WIDTH = 10;
	private static final int GAP = 6;
	private static final int FOOTER_HEIGHT = 16;

	private final Screen parent;
	private final int anchorX;
	private final int anchorY;
	private final int initialColor;
	private final boolean translucent;
	private final IntConsumer onChange;

	private int left;
	private int top;
	private float hue;
	private float saturation;
	private float brightness;
	private int alpha;
	@Nullable
	private Part dragging;
	@Nullable
	private EditBox codeBox;
	private boolean updatingCode;

	public ColorPickerScreen(Screen parent, int anchorX, int anchorY, int color, boolean translucent, IntConsumer onChange) {
		super(SpecificSlots.text("screen.color.title"));
		this.parent       = parent;
		this.anchorX      = anchorX;
		this.anchorY      = anchorY;
		this.translucent  = translucent;
		this.initialColor = translucent ? color : Argb.color(255, color);
		this.onChange     = onChange;
		this.setColor(this.initialColor);
	}

	private int getPanelWidth() {
		return PADDING * 2 + FIELD_SIZE + (GAP + BAR_WIDTH) * (this.translucent ? 2 : 1);
	}

	private int getPanelHeight() {
		return PADDING * 2 + FIELD_SIZE + GAP + FOOTER_HEIGHT;
	}

	@Override
	protected void init() {
		int margin = 4;
		int panelWidth = this.getPanelWidth();
		this.left = Mth.clamp(this.anchorX - panelWidth / 2, margin, Math.max(margin, this.width - panelWidth - margin));
		this.top  = Mth.clamp(this.anchorY, margin, Math.max(margin, this.height - this.getPanelHeight() - margin));

		int boxX = this.left + PADDING + FOOTER_HEIGHT * 2 + 4;
		this.codeBox = new EditBox(this.font, boxX, this.getFooterY(), this.left + panelWidth - PADDING - boxX, FOOTER_HEIGHT, SpecificSlots.text("screen.color.code"));
		this.codeBox.setMaxLength(9);
		this.codeBox.setResponder(this::onCodeChanged);
		this.addRenderableWidget(this.codeBox);
		this.updateCode();
	}

	private int getFieldX() {
		return this.left + PADDING;
	}

	private int getFieldY() {
		return this.top + PADDING;
	}

	private int getHueX() {
		return this.getFieldX() + FIELD_SIZE + GAP;
	}

	private int getAlphaX() {
		return this.getHueX() + BAR_WIDTH + GAP;
	}

	private int getFooterY() {
		return this.getFieldY() + FIELD_SIZE + GAP;
	}

	private int getColor() {
		return Argb.color(this.alpha, Color.HSBtoRGB(this.hue, this.saturation, this.brightness));
	}

	private void setColor(int color) {
		float[] hsb = Color.RGBtoHSB(Argb.red(color), Argb.green(color), Argb.blue(color), null);
		this.alpha      = Argb.alpha(color);
		this.hue        = hsb[0];
		this.saturation = hsb[1];
		this.brightness = hsb[2];
	}

	private void onCodeChanged(String code) {
		if (this.codeBox == null || this.updatingCode) {
			return;
		}
		boolean valid = code.matches(this.translucent ? "#?([0-9a-fA-F]{2})?[0-9a-fA-F]{6}" : "#?[0-9a-fA-F]{6}");
		this.codeBox.setTextColor(valid ? 0xFFE0E0E0 : 0xFFFF5555);
		if (!valid) {
			return;
		}
		String digits = code.replace("#", "");
		int parsed = Integer.parseUnsignedInt(digits, 16);
		this.setColor(digits.length() == 8 ? parsed : Argb.color(255, parsed));
		this.onChange.accept(this.getColor());
	}

	private void updateCode() {
		if (this.codeBox == null) {
			return;
		}
		this.updatingCode = true;
		this.codeBox.setTextColor(0xFFE0E0E0);
		this.codeBox.setValue(this.alpha == 255 ? "#%06X".formatted(this.getColor() & 0xFFFFFF) : "#%08X".formatted(this.getColor()));
		this.updatingCode = false;
	}

	private void onPicked(Part part) {
		if (part != Part.ALPHA && this.alpha == 0) {
			this.alpha = 255;
		}
		this.updateCode();
		this.onChange.accept(this.getColor());
	}

	//? if >=26.4 {
	/*@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		extractBackgroundScreen(graphics, this.parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		graphics.nextStratum();
		this.extractPanel(graphics);
		super.extractRenderState(graphics);
	}
	*///?} elif >=1.21.6 {
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		this.parent.extractBackground(graphics, -1, -1, a);
		graphics.nextStratum();
		this.parent.extractRenderState(graphics, -1, -1, a);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		graphics.nextStratum();
		this.extractPanel(graphics);
		super.extractRenderState(graphics, mouseX, mouseY, a);
	}
	//?} else {
	/*//? if >=1.20.2 {
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	}
	//?}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		this.parent.extractRenderState(graphics, -1, -1, a);
		GuiDraw.push(graphics);
		graphics.pose().translate(0.0F, 0.0F, 400.0F);
		this.extractPanel(graphics);
		super.extractRenderState(graphics, mouseX, mouseY, a);
		GuiDraw.pop(graphics);
	}
	*///?}

	private void extractPanel(GuiGraphicsExtractor graphics) {
		ProfilePanel.drawFrame(graphics, this.left, this.top, this.getPanelWidth(), this.getPanelHeight());
		this.extractField(graphics, this.getFieldX(), this.getFieldY());
		this.extractHue(graphics, this.getHueX(), this.getFieldY());
		if (this.translucent) {
			this.extractAlpha(graphics, this.getAlphaX(), this.getFieldY());
		}

		int swatch = FOOTER_HEIGHT;
		int x = this.getFieldX();
		int y = this.getFooterY();
		GuiDraw.checker(graphics, x, y, x + swatch * 2, y + swatch);
		graphics.fill(x, y, x + swatch, y + swatch, this.initialColor);
		graphics.fill(x + swatch, y, x + swatch * 2, y + swatch, this.getColor());
		graphics.outline(x, y, swatch * 2, swatch, 0xFF000000);
	}

	private void extractField(GuiGraphicsExtractor graphics, int x, int y) {
		for (int i = 0; i < FIELD_SIZE; i++) {
			int color = Color.HSBtoRGB(this.hue, i / (float) (FIELD_SIZE - 1), 1.0F);
			graphics.fillGradient(x + i, y, x + i + 1, y + FIELD_SIZE, color, 0xFF000000);
		}
		graphics.outline(x - 1, y - 1, FIELD_SIZE + 2, FIELD_SIZE + 2, 0xFF000000);

		int cursorX = x + Math.round(this.saturation * (FIELD_SIZE - 1));
		int cursorY = y + Math.round((1.0F - this.brightness) * (FIELD_SIZE - 1));
		graphics.outline(cursorX - 3, cursorY - 3, 7, 7, 0xFF000000);
		graphics.outline(cursorX - 2, cursorY - 2, 5, 5, 0xFFFFFFFF);
	}

	private void extractHue(GuiGraphicsExtractor graphics, int x, int y) {
		int segments = 6;
		for (int i = 0; i < segments; i++) {
			int from = y + FIELD_SIZE * i / segments;
			int to = y + FIELD_SIZE * (i + 1) / segments;
			graphics.fillGradient(x, from, x + BAR_WIDTH, to, Color.HSBtoRGB(i / (float) segments, 1.0F, 1.0F), Color.HSBtoRGB((i + 1) / (float) segments, 1.0F, 1.0F));
		}
		extractBarFrame(graphics, x, y, this.hue);
	}

	private void extractAlpha(GuiGraphicsExtractor graphics, int x, int y) {
		int color = this.getColor();
		GuiDraw.checker(graphics, x, y, x + BAR_WIDTH, y + FIELD_SIZE);
		graphics.fillGradient(x, y, x + BAR_WIDTH, y + FIELD_SIZE, Argb.color(255, color), Argb.color(0, color));
		extractBarFrame(graphics, x, y, 1.0F - this.alpha / 255.0F);
	}

	private static void extractBarFrame(GuiGraphicsExtractor graphics, int x, int y, float progress) {
		int cursorY = y + Math.round(progress * (FIELD_SIZE - 1));
		graphics.outline(x - 1, y - 1, BAR_WIDTH + 2, FIELD_SIZE + 2, 0xFF000000);
		graphics.outline(x - 2, cursorY - 2, BAR_WIDTH + 4, 5, 0xFF000000);
		graphics.outline(x - 1, cursorY - 1, BAR_WIDTH + 2, 3, 0xFFFFFFFF);
	}

	@Nullable
	private Part getPart(double mouseX, double mouseY) {
		if (mouseY < this.getFieldY() || mouseY >= this.getFieldY() + FIELD_SIZE) {
			return null;
		}
		if (mouseX >= this.getFieldX() && mouseX < this.getFieldX() + FIELD_SIZE) {
			return Part.FIELD;
		}
		if (mouseX >= this.getHueX() && mouseX < this.getHueX() + BAR_WIDTH) {
			return Part.HUE;
		}
		if (this.translucent && mouseX >= this.getAlphaX() && mouseX < this.getAlphaX() + BAR_WIDTH) {
			return Part.ALPHA;
		}
		return null;
	}

	private void pick(Part part, double mouseX, double mouseY) {
		float horizontal = Mth.clamp((float) (mouseX - this.getFieldX()) / (FIELD_SIZE - 1), 0.0F, 1.0F);
		float vertical = Mth.clamp((float) (mouseY - this.getFieldY()) / (FIELD_SIZE - 1), 0.0F, 1.0F);
		switch (part) {
			case FIELD -> {
				this.saturation = horizontal;
				this.brightness = 1.0F - vertical;
			}
			case HUE -> this.hue = Math.min(vertical, 0.9999F);
			case ALPHA -> this.alpha = Math.round((1.0F - vertical) * 255.0F);
		}
		this.onPicked(part);
	}

	private boolean isInsidePanel(double mouseX, double mouseY) {
		return mouseX >= this.left && mouseX < this.left + this.getPanelWidth() && mouseY >= this.top && mouseY < this.top + this.getPanelHeight();
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
		double mouseY = event.y();
	//?} else {
	/*public boolean mouseClicked(double mouseX, double mouseY, int button) {
	*///?}
		if (!this.isInsidePanel(mouseX, mouseY)) {
			this.onClose();
			return true;
		}
		this.dragging = this.getPart(mouseX, mouseY);
		if (this.dragging != null) {
			this.setFocused(null);
			this.pick(this.dragging, mouseX, mouseY);
			return true;
		}
		return super.mouseClicked(/*? if >=1.21.9 {*/event, doubleClick/*?} else {*//*mouseX, mouseY, button*//*?}*/);
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		double mouseX = event.x();
		double mouseY = event.y();
	//?} else {
	/*public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
	*///?}
		if (this.dragging != null) {
			this.pick(this.dragging, mouseX, mouseY);
			return true;
		}
		return super.mouseDragged(/*? if >=1.21.9 {*/event, dx, dy/*?} else {*//*mouseX, mouseY, button, dx, dy*//*?}*/);
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseReleased(MouseButtonEvent event) {
	//?} else {
	/*public boolean mouseReleased(double mouseX, double mouseY, int button) {
	*///?}
		this.dragging = null;
		return super.mouseReleased(/*? if >=1.21.9 {*/event/*?} else {*//*mouseX, mouseY, button*//*?}*/);
	}

	@Override
	//? if >=1.20.2 {
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
	//?} else {
	/*public boolean mouseScrolled(double x, double y, double scrollY) {
	*///?}
		Part part = this.getPart(x, y);
		if (part == null) {
			return false;
		}
		float step = (float) scrollY * 0.02F;
		switch (part) {
			case FIELD -> this.brightness = Mth.clamp(this.brightness + step, 0.0F, 1.0F);
			case HUE -> this.hue = (this.hue - step + 1.0F) % 1.0F;
			case ALPHA -> this.alpha = Mth.clamp(Math.round(this.alpha + step * 255.0F), 0, 255);
		}
		this.onPicked(part);
		return true;
	}

	@Override
	//? if >=1.21.9 {
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
	//?} else {
	/*public boolean keyPressed(int key, int scanCode, int modifiers) {
	*///?}
		if (key == InputConstants.KEY_RETURN) {
			this.onClose();
			return true;
		}
		return super.keyPressed(/*? if >=1.21.9 {*/event/*?} else {*//*key, scanCode, modifiers*//*?}*/);
	}

	@Override
	//? if >=1.21.11 {
	public void resize(int width, int height) {
		this.parent.resize(width, height);
		super.resize(width, height);
	//?} else {
	/*public void resize(Minecraft minecraft, int width, int height) {
		this.parent.resize(minecraft, width, height);
		super.resize(minecraft, width, height);
	*///?}
	}

	//? if >=1.21.6 {
	@Override
	public boolean isInGameUi() {
		return this.parent.isInGameUi();
	}
	//?}

	@Override
	public void onClose() {
		ScreenUtils.set(this.parent);
	}

	@Override
	public boolean isPauseScreen() {
		return this.parent.isPauseScreen();
	}

	private enum Part {
		FIELD,
		HUE,
		ALPHA
	}
}
