package net.lopymine.specificslots.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import lombok.*;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.render.GuiDraw;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.9 {
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects;
import net.minecraft.client.input.*;
//?} else {
/*import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
*///?}

public class ActionButton extends Button {

	public static final int ICON_SIZE = 14;

	@Setter
	@Nullable
	private String icon;
	private final boolean iconOnly;
	@Setter
	private boolean rightClickable;
	@Getter
	private int lastButton = InputConstants.MOUSE_BUTTON_LEFT;
	@Getter
	private boolean controlDown;
	//? if <1.21.9 {
	/*private int pendingButton = -1;
	*///?}

	public ActionButton(int x, int y, int width, int height, Component message, @Nullable String icon, OnPress onPress) {
		super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
		this.icon     = icon;
		this.iconOnly = width == height;
	}

	//? if >=1.21.9 {
	@Override
	protected boolean isValidClickButton(MouseButtonInfo buttonInfo) {
		return super.isValidClickButton(buttonInfo) || (this.rightClickable && buttonInfo.button() == InputConstants.MOUSE_BUTTON_RIGHT);
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		this.lastButton = event.button();
		super.onClick(event, doubleClick);
	}

	@Override
	public void onPress(InputWithModifiers input) {
		this.controlDown = input.hasControlDown();
		if (!(input instanceof MouseButtonEvent)) {
			this.lastButton = InputConstants.MOUSE_BUTTON_LEFT;
		}
		super.onPress(input);
	}

	@Override
	//? if >=26.4 {
	/*protected void extractContents(GuiGraphicsExtractor graphics) {
	*///?} else {
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?}
		this.extractDefaultSprite(graphics);
		if (this.icon == null) {
			this.extractDefaultLabel(graphics.textRendererForWidget(this, HoveredTextEffects.NONE));
			return;
		}
		int textLeft = this.renderIcon(graphics);
		if (!this.iconOnly) {
			graphics.textRendererForWidget(this, HoveredTextEffects.NONE).acceptScrolling(this.getMessage(), this.getX() + this.getWidth() / 2, textLeft, this.getTextRight(), this.getY(), this.getY() + this.getHeight());
		}
	}
	//?} else {
	/*@Override
	protected boolean isValidClickButton(int button) {
		return super.isValidClickButton(button) || (this.rightClickable && button == InputConstants.MOUSE_BUTTON_RIGHT);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		this.pendingButton = button;
		boolean clicked = super.mouseClicked(mouseX, mouseY, button);
		this.pendingButton = -1;
		return clicked;
	}

	@Override
	public void onPress() {
		this.controlDown = Screen.hasControlDown();
		this.lastButton  = this.pendingButton < 0 ? InputConstants.MOUSE_BUTTON_LEFT : this.pendingButton;
		super.onPress();
	}

	@Override
	public void renderString(GuiGraphicsExtractor graphics, Font font, int color) {
		if (this.icon == null) {
			super.renderString(graphics, font, color);
			return;
		}
		int textLeft = this.renderIcon(graphics);
		if (!this.iconOnly) {
			renderScrollingString(graphics, font, this.getMessage(), textLeft, this.getY(), this.getTextRight(), this.getY() + this.getHeight(), color);
		}
	}
	*///?}

	private int renderIcon(GuiGraphicsExtractor graphics) {
		int size = ICON_SIZE;
		int inset = (this.getHeight() - size) / 2;
		int gap = 3;
		int iconX = this.getX() + inset;
		int color = Argb.white(this.active ? this.alpha : this.alpha * 0.4F);
		GuiDraw.sprite(graphics, SpecificSlots.id("icon/" + this.icon), iconX, this.getY() + inset, size, size, color);
		return iconX + size + gap;
	}

	private int getTextRight() {
		int textMargin = 2;
		return this.getX() + this.getWidth() - textMargin;
	}
}
