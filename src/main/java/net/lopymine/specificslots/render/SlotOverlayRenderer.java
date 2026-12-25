package net.lopymine.specificslots.render;

import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.*;
import net.lopymine.specificslots.inventory.PlayerSlots;
import net.lopymine.specificslots.profile.*;
import net.lopymine.specificslots.shadow.*;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.util.*;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;

public class SlotOverlayRenderer {

	public static void renderContainerSlot(GuiGraphicsExtractor graphics, @Nullable Screen screen, Slot slot, int x, int y) {
		int index = PlayerSlots.getProfileIndex(slot);
		if (index < 0 || !isShownOn(screen)) {
			return;
		}
		Item expected = getExpected(index);
		if (expected == null) {
			return;
		}
		drawSlot(graphics, index, expected, slot.getItem(), x, y, true);
	}

	public static boolean replacesEmptyIcon(@Nullable Screen screen, Slot slot) {
		int index = PlayerSlots.getProfileIndex(slot);
		return index >= 0 && isShownOn(screen) && getExpected(index) != null;
	}

	private static boolean isShownOn(@Nullable Screen screen) {
		SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();
		return config.getMainConfig().isModEnabled() && (config.getShadowsConfig().isContainerShadowsEnabled() || isInventoryScreen(screen));
	}

	public static void renderHotbarSlot(GuiGraphicsExtractor graphics, int index, ItemStack stack, int x, int y) {
		SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();
		if (!config.getMainConfig().isModEnabled() || !config.getShadowsConfig().isHotbarShadowsEnabled()) {
			return;
		}
		Item expected = getExpected(index);
		if (expected == null) {
			return;
		}
		drawSlot(graphics, index, expected, stack, x, y, false);
	}

	public static void renderShadow(GuiGraphicsExtractor graphics, Item item, int x, int y) {
		renderShadow(graphics, item, x, y, ShadowLook.of(ProfileManager.getInstance().getActiveProfile()));
	}

	public static void renderShadow(GuiGraphicsExtractor graphics, Item item, int x, int y, ShadowLook look) {
		if (look.opacity() <= 0.0F) {
			return;
		}
		GhostStyle ghostStyle = look.style().getGhostStyle();
		if (ghostStyle != null && GhostItemRenderer.draw(graphics, item, x, y, ghostStyle, look.opacity())) {
			return;
		}
		boolean outline = look.style().getMode() == ShadowMode.OUTLINE;
		ShadowSprite sprite = outline ? ShadowTextures.getInstance().getOutline(item) : ShadowTextures.getInstance().get(item);
		if (sprite == null) {
			return;
		}
		int shadowColor = outline ? SpecificSlotsConfig.getInstance().getShadowsConfig().getOutlineConfig().getColor() : ShadowTextures.getInstance().getTint(item);
		int color = Argb.color(Mth.clamp(Math.round(look.opacity() * 255.0F), 0, 255), shadowColor);
		GuiDraw.texture(graphics, sprite.atlas(), x, y, sprite.u(), sprite.v(), 16, 16, sprite.size(), sprite.size(), sprite.textureSize(), sprite.textureSize(), color);
	}

	public static void renderHighlight(GuiGraphicsExtractor graphics, int x, int y) {
		SpecificSlotsHighlightConfig config = SpecificSlotsConfig.getInstance().getHighlightConfig();
		int color = Argb.color(Mth.clamp(Math.round(config.getHighlightOpacity() * 255.0F), 0, 255), config.getHighlightColor());
		switch (config.getHighlightStyle()) {
			case FILL -> graphics.fill(x, y, x + 16, y + 16, color);
			case OUTLINE -> graphics.outline(x, y, 16, 16, color);
			case CORNER -> {
				int size = 5;
				for (int i = 0; i < size; i++) {
					graphics.fill(x, y + i, x + size - i, y + i + 1, color);
				}
			}
		}
	}

	private static void drawSlot(GuiGraphicsExtractor graphics, int index, Item expected, ItemStack stack, int x, int y, boolean highlight) {
		if (stack.isEmpty()) {
			renderShadow(graphics, expected, x, y);
			return;
		}
		if (stack.is(expected) || isAnyItemAllowed(index)) {
			return;
		}
		SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();
		if (highlight && config.getHighlightConfig().isHighlightEnabled()) {
			renderHighlight(graphics, x, y);
		}
		if (config.getShadowsConfig().isShowUnderWrongItems()) {
			renderShadow(graphics, expected, x, y);
		}
	}

	@Nullable
	public static Item getExpected(int index) {
		Profile profile = ProfileManager.getInstance().getActiveProfile();
		return profile == null ? null : profile.getItem(index);
	}

	public static boolean isAnyItemAllowed(int index) {
		Profile profile = ProfileManager.getInstance().getActiveProfile();
		return profile != null && profile.isAnyItemAllowed(index);
	}

	private static boolean isInventoryScreen(Screen screen) {
		return screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen;
	}
}
