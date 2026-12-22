package net.lopymine.specificslots.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.*;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.client.SpecificSlotsKeys;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.SpecificSlotsSortingConfig;
import net.lopymine.specificslots.gui.widget.*;
import net.lopymine.specificslots.inventory.*;
import net.lopymine.specificslots.mixin.AbstractContainerScreenAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

//? if fabric {
import net.fabricmc.fabric.api.client.screen.v1.*;
//?} elif neoforge {
/*import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
*///?} elif forge {
/*import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
*///?}

public class InventoryButtons {

	@Nullable
	private static AbstractContainerScreen<?> screen;
	@Nullable
	private static SortButton sortButton;

	public static void register() {
		//? if fabric {
		ScreenEvents.AFTER_INIT.register((minecraft, current, width, height) -> {
			onInit(current, widget -> Screens.getWidgets(current).add(widget));
			if (screen != current) {
				return;
			}
			//? if >=26.4 {
			/*ScreenEvents.beforeExtract(current).register((ignored, graphics) -> onBeforeRender(current, graphics.mouseX(), graphics.mouseY()));
			ScreenEvents.afterExtract(current).register((ignored, graphics) -> onAfterRender(current, graphics));
			*///?} else {
			ScreenEvents.beforeExtract(current).register((ignored, graphics, mouseX, mouseY, delta) -> onBeforeRender(current, mouseX, mouseY));
			ScreenEvents.afterExtract(current).register((ignored, graphics, mouseX, mouseY, delta) -> onAfterRender(current, graphics, mouseX, mouseY, delta));
			//?}
			//? if >=1.21.9 {
			ScreenMouseEvents.allowMouseClick(current).register((ignored, event) -> !onMouseClicked(current, event.x(), event.y(), event.button()));
			ScreenMouseEvents.allowMouseDrag(current).register((ignored, event, dx, dy) -> !onMouseDragged(current, event.button()));
			ScreenMouseEvents.allowMouseRelease(current).register((ignored, event) -> !onMouseReleased(current, event.x(), event.y(), event.button()));
			ScreenKeyboardEvents.afterKeyPress(current).register((ignored, event) -> onKeyPressed(current, mapping -> mapping.matches(event)));
			//?} else {
			/*ScreenMouseEvents.allowMouseClick(current).register((ignored, mouseX, mouseY, button) -> !onMouseClicked(current, mouseX, mouseY, button));
			ScreenMouseEvents.allowMouseRelease(current).register((ignored, mouseX, mouseY, button) -> !onMouseReleased(current, mouseX, mouseY, button));
			ScreenKeyboardEvents.afterKeyPress(current).register((ignored, key, scanCode, modifiers) -> onKeyPressed(current, mapping -> mapping.matches(key, scanCode)));
			*///?}
		});
		//?}
		//? if neoforge {
		/*NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, event -> onInit(event.getScreen(), event::addListener));
		//? if >=26.4 {
		/^NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Pre.class, event -> onBeforeRender(event.getScreen(), event.getGuiGraphics().mouseX(), event.getGuiGraphics().mouseY()));
		NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Post.class, event -> onAfterRender(event.getScreen(), event.getGuiGraphics()));
		^///?} else {
		NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Pre.class, event -> onBeforeRender(event.getScreen(), event.getMouseX(), event.getMouseY()));
		NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Post.class, event -> onAfterRender(event.getScreen(), event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick()));
		//?}
		NeoForge.EVENT_BUS.addListener(ScreenEvent.MouseButtonPressed.Pre.class, event -> {
			if (onMouseClicked(event.getScreen(), event.getMouseX(), event.getMouseY(), event.getButton())) {
				event.setCanceled(true);
			}
		});
		NeoForge.EVENT_BUS.addListener(ScreenEvent.MouseDragged.Pre.class, event -> {
			if (onMouseDragged(event.getScreen(), event.getMouseButton())) {
				event.setCanceled(true);
			}
		});
		NeoForge.EVENT_BUS.addListener(ScreenEvent.MouseButtonReleased.Pre.class, event -> {
			if (onMouseReleased(event.getScreen(), event.getMouseX(), event.getMouseY(), event.getButton())) {
				event.setCanceled(true);
			}
		});
		//? if >=1.21.9 {
		NeoForge.EVENT_BUS.addListener(ScreenEvent.KeyPressed.Post.class, event -> onKeyPressed(event.getScreen(), mapping -> mapping.matches(event.getKeyEvent())));
		//?} else {
		/^NeoForge.EVENT_BUS.addListener(ScreenEvent.KeyPressed.Post.class, event -> onKeyPressed(event.getScreen(), mapping -> mapping.matches(event.getKeyCode(), event.getScanCode())));
		^///?}
		*///?} elif forge {
		/*MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> onInit(event.getScreen(), event::addListener));
		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Render.Pre event) -> onBeforeRender(event.getScreen(), event.getMouseX(), event.getMouseY()));
		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Render.Post event) -> onAfterRender(event.getScreen(), event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick()));
		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.MouseButtonPressed.Pre event) -> {
			if (onMouseClicked(event.getScreen(), event.getMouseX(), event.getMouseY(), event.getButton())) {
				event.setCanceled(true);
			}
		});
		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.MouseDragged.Pre event) -> {
			if (onMouseDragged(event.getScreen(), event.getMouseButton())) {
				event.setCanceled(true);
			}
		});
		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.MouseButtonReleased.Pre event) -> {
			if (onMouseReleased(event.getScreen(), event.getMouseX(), event.getMouseY(), event.getButton())) {
				event.setCanceled(true);
			}
		});
		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post event) -> onKeyPressed(event.getScreen(), mapping -> mapping.matches(event.getKeyCode(), event.getScanCode())));
		*///?}
	}

	public static void onInit(Screen current, Consumer<AbstractWidget> adder) {
		screen     = null;
		sortButton = null;
		SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();
		LocalPlayer player = Minecraft.getInstance().player;
		if (!(current instanceof AbstractContainerScreen<?> containerScreen) || !config.getMainConfig().isModEnabled() || player == null || !PlayerSlots.hasPlayerSlots(containerScreen.getMenu(), player.getInventory())) {
			return;
		}
		screen = containerScreen;

		SortButtonMode mode = config.getSortingConfig().getSortButtonMode();
		if (mode == SortButtonMode.DISABLED) {
			return;
		}
		IconButton button = new IconButton(0, 0, mode.getSize(), SpecificSlots.id("icon/" + mode.getIcon()), mode.getIconSize(), mode.getIconSize(), SpecificSlots.text("button.sort"), ignored -> InventorySorter.sort());
		adder.accept(button);
		sortButton = new SortButton(containerScreen, button, mode == SortButtonMode.LARGE);
		sortButton.update(0, 0);
	}

	public static void onBeforeRender(Screen current, int mouseX, int mouseY) {
		SortButton button = getSortButton(current);
		if (button != null) {
			button.update(mouseX, mouseY);
			Widgets.setVisible(button.widget, false);
		}
	}

	//? if >=26.4 {
	/*public static void onAfterRender(Screen current, GuiGraphicsExtractor graphics) {
		SortButton button = getSortButton(current);
		if (button != null) {
			Widgets.setVisible(button.widget, button.shown);
			if (button.shown) {
				button.widget.extractRenderState(graphics);
			}
		}
	}
	*///?} else {
	public static void onAfterRender(Screen current, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		SortButton button = getSortButton(current);
		if (button != null) {
			Widgets.setVisible(button.widget, button.shown);
			if (button.shown) {
				button.widget.extractRenderState(graphics, mouseX, mouseY, delta);
			}
		}
	}
	//?}

	public static boolean onMouseClicked(Screen current, double mouseX, double mouseY, int mouseButton) {
		SortButton button = getSortButton(current);
		return button != null && button.startDrag(mouseX, mouseY, mouseButton);
	}

	public static boolean onMouseDragged(Screen current, int mouseButton) {
		SortButton button = getSortButton(current);
		return button != null && button.isDragging(mouseButton);
	}

	public static boolean onMouseReleased(Screen current, double mouseX, double mouseY, int mouseButton) {
		SortButton button = getSortButton(current);
		return button != null && button.stopDrag(mouseX, mouseY, mouseButton);
	}

	public static void onKeyPressed(Screen current, Predicate<KeyMapping> matches) {
		if (current != screen || screen == null) {
			return;
		}
		if (matches.test(SpecificSlotsKeys.SORT_INVENTORY)) {
			InventorySorter.sort();
		} else if (matches.test(SpecificSlotsKeys.OPEN_PROFILES)) {
			ScreenUtils.set(new ProfileCarouselScreen(current));
		}
	}

	@Nullable
	private static SortButton getSortButton(Screen current) {
		return current == screen ? sortButton : null;
	}

	private static class SortButton {

		private final AbstractContainerScreen<?> screen;
		private final IconButton widget;
		private final boolean showsCounter;
		private int lastMoves = -1;
		private boolean shown;
		private boolean dragging;
		private int grabX;
		private int grabY;

		private SortButton(AbstractContainerScreen<?> screen, IconButton widget, boolean showsCounter) {
			this.screen       = screen;
			this.widget       = widget;
			this.showsCounter = showsCounter;
		}

		private void update(int mouseX, int mouseY) {
			int moves = InventorySorter.planActive().size();
			LocalPlayer player = Minecraft.getInstance().player;
			boolean carrying = player != null && !player.containerMenu.getCarried().isEmpty();
			SpecificSlotsSortingConfig config = SpecificSlotsConfig.getInstance().getSortingConfig();
			this.shown = this.dragging || moves > 0 || !config.isSortButtonOnlyWhenNeeded();
			Widgets.setVisible(this.widget, this.shown);
			this.widget.active = moves > 0 && !carrying;
			if (this.dragging) {
				this.moveTo(mouseX - this.grabX, mouseY - this.grabY);
			} else {
				this.place(config.getSortButtonPosition());
			}
			if (moves != this.lastMoves) {
				this.lastMoves = moves;
				if (this.showsCounter) {
					this.widget.setBadge(moves > 0 ? () -> String.valueOf(moves) : null);
				}
				this.widget.setTooltip(Tooltip.create(moves > 0 ? SpecificSlots.text("button.sort.tooltip", moves) : SpecificSlots.text("button.sort.nothing")));
			}
		}

		private void place(SortButtonPosition position) {
			int[] area = position.inventory() ? this.getInventoryArea() : this.getScreenArea();
			int size = this.widget.getWidth();
			int x = position.right() ? area[0] + area[2] - position.x() - size : area[0] + position.x();
			int y = position.bottom() ? area[1] + area[3] - position.y() - size : area[1] + position.y();
			this.moveTo(x, y);
		}

		private void moveTo(int x, int y) {
			int size = this.widget.getWidth();
			this.widget.setPosition(Mth.clamp(x, 0, this.screen.width - size), Mth.clamp(y, 0, this.screen.height - size));
		}

		private boolean startDrag(double mouseX, double mouseY, int mouseButton) {
			if (mouseButton != InputConstants.MOUSE_BUTTON_MIDDLE || !this.shown || !this.isOver(mouseX, mouseY)) {
				return false;
			}
			this.dragging = true;
			this.grabX    = (int) mouseX - this.widget.getX();
			this.grabY    = (int) mouseY - this.widget.getY();
			return true;
		}

		private boolean isOver(double mouseX, double mouseY) {
			int size = this.widget.getWidth();
			return mouseX >= this.widget.getX() && mouseY >= this.widget.getY() && mouseX < this.widget.getX() + size && mouseY < this.widget.getY() + size;
		}

		private boolean isDragging(int mouseButton) {
			return this.dragging && mouseButton == InputConstants.MOUSE_BUTTON_MIDDLE;
		}

		private boolean stopDrag(double mouseX, double mouseY, int mouseButton) {
			if (!this.isDragging(mouseButton)) {
				return false;
			}
			this.dragging = false;
			this.moveTo((int) mouseX - this.grabX, (int) mouseY - this.grabY);
			SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();
			config.getSortingConfig().setSortButtonPosition(this.getAnchoredPosition());
			config.saveAsync();
			return true;
		}

		private SortButtonPosition getAnchoredPosition() {
			int size = this.widget.getWidth();
			int left = this.widget.getX();
			int top = this.widget.getY();
			int[] inventory = this.getInventoryArea();
			int gapX = Math.max(0, Math.max(inventory[0] - (left + size), left - (inventory[0] + inventory[2])));
			int gapY = Math.max(0, Math.max(inventory[1] - (top + size), top - (inventory[1] + inventory[3])));
			int toInventory = Math.max(gapX, gapY);
			int toScreen = Math.min(Math.min(left, top), Math.min(this.screen.width - left - size, this.screen.height - top - size));

			boolean anchorInventory = toInventory < toScreen;
			int[] area = anchorInventory ? inventory : this.getScreenArea();
			boolean right = left + size / 2 > area[0] + area[2] / 2;
			boolean bottom = top + size / 2 > area[1] + area[3] / 2;
			int x = right ? area[0] + area[2] - left - size : left - area[0];
			int y = bottom ? area[1] + area[3] - top - size : top - area[1];
			return new SortButtonPosition(anchorInventory, right, bottom, x, y);
		}

		private int[] getInventoryArea() {
			AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) this.screen;
			return new int[]{accessor.specificSlots$getLeftPos(), accessor.specificSlots$getTopPos(), accessor.specificSlots$getImageWidth(), accessor.specificSlots$getImageHeight()};
		}

		private int[] getScreenArea() {
			return new int[]{0, 0, this.screen.width, this.screen.height};
		}
	}
}
