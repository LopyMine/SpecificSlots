package net.lopymine.specificslots.render;

import java.util.List;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

//? if >=1.21.6 {
import net.minecraft.client.renderer.RenderPipelines;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.lopymine.specificslots.utils.Argb;
*///?}

public final class GuiDraw {

	private GuiDraw() {
	}

	public static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
		sprite(graphics, sprite, x, y, width, height, -1);
	}

	public static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int color) {
		//? if >=1.21.6 {
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
		//?} elif >=1.20.2 {
		/*applyColor(color);
		graphics.blitSprite(sprite, x, y, width, height);
		resetColor();
		*///?} else {
		/*Identifier texture = sprite.withPath(path -> "textures/gui/sprites/" + path + ".png");
		texture(graphics, texture, x, y, 0.0F, 0.0F, width, height, width, height, width, height, color);
		*///?}
	}

	public static void texture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
		texture(graphics, texture, x, y, u, v, width, height, width, height, textureWidth, textureHeight, -1);
	}

	public static void texture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
		texture(graphics, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, -1);
	}

	public static void texture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight, int color) {
		//? if >=1.21.6 {
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
		//?} else {
		/*applyColor(color);
		graphics.blit(texture, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
		resetColor();
		*///?}
	}

	public static void itemTooltip(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
		//? if >=1.21.6 {
		graphics.setTooltipForNextFrame(font, stack, x, y);
		//?} else {
		/*Screen screen = ScreenUtils.current();
		if (screen != null) {
			screen.setTooltipForNextRenderPass(Screen.getTooltipFromItem(Minecraft.getInstance(), stack).stream().map(Component::getVisualOrderText).toList());
		}
		*///?}
	}

	public static void tooltip(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y) {
		tooltip(graphics, font, List.of(text), x, y);
	}

	public static void tooltip(GuiGraphicsExtractor graphics, Font font, List<Component> lines, int x, int y) {
		//? if >=1.21.6 {
		graphics.setTooltipForNextFrame(font, lines, java.util.Optional.empty(), x, y);
		//?} else {
		/*Screen screen = ScreenUtils.current();
		if (screen != null) {
			screen.setTooltipForNextRenderPass(lines.stream().flatMap(line -> font.split(line, Integer.MAX_VALUE).stream()).toList());
		}
		*///?}
	}

	public static void checker(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1) {
		int cell = 3;
		for (int y = y0; y < y1; y += cell) {
			for (int x = x0; x < x1; x += cell) {
				boolean light = ((x - x0) / cell + (y - y0) / cell) % 2 == 0;
				graphics.fill(x, y, Math.min(x + cell, x1), Math.min(y + cell, y1), light ? 0xFFA6A6A6 : 0xFF8B8B8B);
			}
		}
	}

	public static void push(GuiGraphicsExtractor graphics) {
		//? if >=1.21.6 {
		graphics.pose().pushMatrix();
		//?} else {
		/*graphics.pose().pushPose();
		*///?}
	}

	public static void pop(GuiGraphicsExtractor graphics) {
		//? if >=1.21.6 {
		graphics.pose().popMatrix();
		//?} else {
		/*graphics.pose().popPose();
		*///?}
	}

	public static void translate(GuiGraphicsExtractor graphics, float x, float y) {
		//? if >=1.21.6 {
		graphics.pose().translate(x, y);
		//?} else {
		/*graphics.pose().translate(x, y, 0.0F);
		*///?}
	}

	public static void scale(GuiGraphicsExtractor graphics, float x, float y) {
		//? if >=1.21.6 {
		graphics.pose().scale(x, y);
		//?} else {
		/*graphics.pose().scale(x, y, 1.0F);
		*///?}
	}

	public static Identifier vanilla(String path) {
		//? if >=1.21 {
		return Identifier.withDefaultNamespace(path);
		//?} else {
		/*return new Identifier(path);
		*///?}
	}

	public static void slot(GuiGraphicsExtractor graphics, int x, int y) {
		//? if >=1.20.2 {
		sprite(graphics, vanilla("container/slot"), x, y, 18, 18);
		//?} else {
		/*texture(graphics, net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.INVENTORY_LOCATION, x, y, 7.0F, 83.0F, 18, 18, 256, 256);
		*///?}
	}

	public static void slotHighlightBack(GuiGraphicsExtractor graphics, int itemX, int itemY) {
		//? if >=1.21.2 {
		sprite(graphics, vanilla("container/slot_highlight_back"), itemX - 4, itemY - 4, 24, 24);
		//?}
	}

	public static void slotHighlightFront(GuiGraphicsExtractor graphics, int itemX, int itemY) {
		//? if >=1.21.2 {
		sprite(graphics, vanilla("container/slot_highlight_front"), itemX - 4, itemY - 4, 24, 24);
		//?} else {
		/*net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.renderSlotHighlight(graphics, itemX, itemY, 0);
		*///?}
	}

	public static void scroller(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int thumbY, int thumbHeight) {
		//? if >=1.20.2 {
		sprite(graphics, vanilla("widget/scroller_background"), x, y, width, height);
		sprite(graphics, vanilla("widget/scroller"), x, thumbY, width, thumbHeight);
		//?} else {
		/*graphics.fill(x, y, x + width, y + height, 0xFF000000);
		graphics.fill(x, thumbY, x + width, thumbY + thumbHeight, 0xFF808080);
		graphics.fill(x, thumbY, x + width - 1, thumbY + thumbHeight - 1, 0xFFC0C0C0);
		*///?}
	}

	public static void recipeButton(GuiGraphicsExtractor graphics, int x, int y) {
		//? if >=1.20.2 {
		sprite(graphics, net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.RECIPE_BUTTON_SPRITES.get(true, false), x, y, 20, 18);
		//?} else {
		/*texture(graphics, vanilla("textures/gui/recipe_button.png"), x, y, 0.0F, 0.0F, 20, 18, 256, 256);
		*///?}
	}

	public static void emptySlotIcon(GuiGraphicsExtractor graphics, Identifier icon, int x, int y) {
		//? if <1.21.6 {
		/*graphics.blit(x, y, 0, 16, 16, Minecraft.getInstance().getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(icon));
		*///?} else {
		sprite(graphics, icon, x, y, 16, 16);
		//?}
	}

	//? if <1.21.6 {
	/*private static void applyColor(int color) {
		RenderSystem.enableBlend();
		RenderSystem.setShaderColor(Argb.red(color) / 255.0F, Argb.green(color) / 255.0F, Argb.blue(color) / 255.0F, Argb.alpha(color) / 255.0F);
	}

	private static void resetColor() {
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
	}
	*///?}
}
