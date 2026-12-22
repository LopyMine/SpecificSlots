package net.lopymine.specificslots.gui.widget;

import java.util.*;
import net.lopymine.specificslots.profile.Profile;
import net.lopymine.specificslots.render.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;

public class ProfilePanel {

	public static final int WIDTH = 176;
	public static final int HEIGHT = 100;

	private static final Identifier TEXTURE = AbstractContainerScreen.INVENTORY_LOCATION;
	private static final Map<Item, ItemStack> STACKS = new IdentityHashMap<>();

	public static void draw(GuiGraphicsExtractor graphics, Font font, @Nullable Item[] items, Component title, int x, int y, @Nullable ShadowLook shadows, int hoveredIndex) {
		drawBackground(graphics, x, y);
		graphics.text(font, font.plainSubstrByWidth(title.getString(), WIDTH - 16), x + 8, y + 6, 0xFF404040, false);

		if (hoveredIndex >= 0) {
			GuiDraw.slotHighlightBack(graphics, x + itemX(hoveredIndex), y + itemY(hoveredIndex));
		}

		if (items != null) {
			for (int i = 0; i < Profile.SIZE && i < items.length; i++) {
				Item item = items[i];
				if (item == null) {
					continue;
				}
				int itemX = x + itemX(i);
				int itemY = y + itemY(i);
				if (shadows == null) {
					graphics.item(getStack(item), itemX, itemY);
				} else {
					SlotOverlayRenderer.renderShadow(graphics, item, itemX, itemY, shadows);
				}
			}
		}

		if (hoveredIndex >= 0) {
			GuiDraw.slotHighlightFront(graphics, x + itemX(hoveredIndex), y + itemY(hoveredIndex));
		}
	}

	public static void drawBackground(GuiGraphicsExtractor graphics, int x, int y) {
		drawFrame(graphics, x, y, WIDTH, HEIGHT);
		GuiDraw.texture(graphics, TEXTURE, x + 7, y + 17, 7.0F, 83.0F, 162, 76, 256, 256);
	}

	public static void drawFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		int corner = 4;
		int textureWidth = 176;
		int textureHeight = 166;
		int innerWidth = width - corner * 2;
		int innerHeight = height - corner * 2;
		int right = x + width - corner;
		int bottom = y + height - corner;
		float rightU = textureWidth - corner;
		float bottomV = textureHeight - corner;

		patch(graphics, x, y, corner, corner, 0, 0, corner, corner);
		patch(graphics, right, y, corner, corner, rightU, 0, corner, corner);
		patch(graphics, x, bottom, corner, corner, 0, bottomV, corner, corner);
		patch(graphics, right, bottom, corner, corner, rightU, bottomV, corner, corner);

		patch(graphics, x + corner, y, innerWidth, corner, corner, 0, 1, corner);
		patch(graphics, x + corner, bottom, innerWidth, corner, corner, bottomV, 1, corner);
		patch(graphics, x, y + corner, corner, innerHeight, 0, corner, corner, 1);
		patch(graphics, right, y + corner, corner, innerHeight, rightU, corner, corner, 1);

		patch(graphics, x + corner, y + corner, innerWidth, innerHeight, corner, corner, 1, 1);
	}

	public static int itemX(int index) {
		int column = index < Profile.HOTBAR_SIZE ? index : (index - Profile.HOTBAR_SIZE) % 9;
		return 8 + column * 18;
	}

	public static int itemY(int index) {
		return index < Profile.HOTBAR_SIZE ? 76 : 18 + (index - Profile.HOTBAR_SIZE) / 9 * 18;
	}

	public static int indexAt(double relativeX, double relativeY) {
		for (int i = 0; i < Profile.SIZE; i++) {
			int x = itemX(i) - 1;
			int y = itemY(i) - 1;
			if (relativeX >= x && relativeX < x + 18 && relativeY >= y && relativeY < y + 18) {
				return i;
			}
		}
		return -1;
	}

	public static ItemStack getStack(Item item) {
		return STACKS.computeIfAbsent(item, Item::getDefaultInstance);
	}

	private static void patch(GuiGraphicsExtractor graphics, int x, int y, int width, int height, float u, float v, int sourceWidth, int sourceHeight) {
		if (width <= 0 || height <= 0) {
			return;
		}
		GuiDraw.texture(graphics, TEXTURE, x, y, u, v, width, height, sourceWidth, sourceHeight, 256, 256);
	}
}
