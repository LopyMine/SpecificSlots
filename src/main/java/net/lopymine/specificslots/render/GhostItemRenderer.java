package net.lopymine.specificslots.render;

//? if >=1.21.6 {
import java.util.*;
import net.lopymine.specificslots.config.GhostStyle;
import net.lopymine.specificslots.utils.mixin.GhostItemRenderState;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.*;
import net.minecraft.world.item.*;
import org.joml.Matrix3x2f;

public class GhostItemRenderer {

	private static final Map<Item, ItemStack> STACKS = new IdentityHashMap<>();

	public static boolean draw(GuiGraphicsExtractor graphics, Item item, int x, int y, GhostStyle style, float opacity) {
		Minecraft minecraft = Minecraft.getInstance();
		ItemStack stack = STACKS.computeIfAbsent(item, GhostItemRenderer::createStack);

		TrackingItemStackRenderState state = new TrackingItemStackRenderState();
		minecraft.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, minecraft.level, minecraft.player, 0);
		if (state.isEmpty()) {
			return true;
		}

		//? if >=26.1 {
		GuiItemRenderState itemState = new GuiItemRenderState(new Matrix3x2f(graphics.pose()), state, x, y, graphics.scissorStack.peek());
		//?} else {
		/*GuiItemRenderState itemState = new GuiItemRenderState(item.getName().toString(), new Matrix3x2f(graphics.pose()), state, x, y, graphics.scissorStack.peek());
		*///?}
		if (itemState.oversizedItemBounds() != null) {
			return false;
		}

		int color = Argb.color(
				Mth.clamp(Math.round(opacity * 255.0F), 1, 255),
				Math.round(style.getSaturation() * 255.0F),
				Math.round(style.getContrast() * 255.0F),
				Math.round(style.getBrightness() * 255.0F)
		);
		((GhostItemRenderState) (Object) itemState).specificSlots$setGhostColor(color);
		//? if >=26.1 {
		graphics.guiRenderState.addItem(itemState);
		//?} else {
		/*graphics.guiRenderState.submitItem(itemState);
		*///?}
		return true;
	}

	private static ItemStack createStack(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
		return stack;
	}

	public static void clearCache() {
		STACKS.clear();
	}
}
//?} else {
/*import net.lopymine.specificslots.config.GhostStyle;
import net.lopymine.specificslots.shadow.*;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Item;

public class GhostItemRenderer {

	public static boolean draw(GuiGraphicsExtractor graphics, Item item, int x, int y, GhostStyle style, float opacity) {
		ShadowSprite sprite = ShadowTextures.getInstance().getGhost(item, style);
		if (sprite != null) {
			GuiDraw.texture(graphics, sprite.atlas(), x, y, sprite.u(), sprite.v(), 16, 16, sprite.size(), sprite.size(), sprite.textureSize(), sprite.textureSize(), Argb.white(opacity));
		}
		return true;
	}

	public static void clearCache() {
	}
}
*///?}
