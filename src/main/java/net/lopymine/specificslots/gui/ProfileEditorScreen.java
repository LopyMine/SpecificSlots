package net.lopymine.specificslots.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.gui.widget.*;
import net.lopymine.specificslots.inventory.PlayerSlots;
import net.lopymine.specificslots.profile.*;
import net.lopymine.specificslots.render.GuiDraw;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.9 {
import net.minecraft.client.input.*;
//?}

public class ProfileEditorScreen extends Screen {

	private static final Component CRAFTING_TITLE = Component.translatable("container.crafting");
	private static final Identifier ANY_ITEM_ICON = SpecificSlots.id("icon/any_item");
	private static final Identifier LOCKED_ICON = SpecificSlots.id("icon/locked");
	private static final int INVENTORY_WIDTH = 176;
	private static final int INVENTORY_HEIGHT = 166;
	private static final int MAX_HISTORY = 64;

	private final ProfileCarouselScreen parent;
	private final Profile profile;
	private final boolean created;
	@Nullable
	private final Profile returnTo;
	private final ProfileManager manager = ProfileManager.getInstance();
	private final Item[] slots;
	private final boolean[] missing;
	private final SlotMode[] modes;
	private final Deque<EditorState> undoHistory = new ArrayDeque<>();
	private final Deque<EditorState> redoHistory = new ArrayDeque<>();
	private final ItemCatalog catalog = new ItemCatalog();
	private final ItemGrid picker = new ItemGrid((graphics, item, x, y) -> graphics.item(ProfilePanel.getStack(item), x, y));
	private final List<SlotView> slotViews;

	private String name;
	private String query = "";
	@Nullable
	private Item carried;
	private int paintButton = -1;
	@Nullable
	private SlotMode paintedMode;
	private int lastPainted = -1;
	private int mouseX;
	private int mouseY;

	private int titleY;
	private int inventoryX;
	private int inventoryY;

	public ProfileEditorScreen(ProfileCarouselScreen parent, Profile profile) {
		this(parent, profile, false, null);
	}

	public ProfileEditorScreen(ProfileCarouselScreen parent, Profile profile, boolean created, @Nullable Profile returnTo) {
		super(SpecificSlots.text("screen.editor.title"));
		this.parent    = parent;
		this.profile   = profile;
		this.created   = created;
		this.returnTo  = returnTo;
		this.slots     = profile.getItems();
		this.missing   = profile.getMissingFlags();
		this.modes     = profile.getModes();
		this.name      = profile.getName();
		this.slotViews = collectSlots();
		this.picker.setItems(this.catalog.search(""));
	}

	private static List<SlotView> collectSlots() {
		List<SlotView> views = new ArrayList<>();
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			Inventory inventory = player.getInventory();
			for (Slot slot : player.inventoryMenu.slots) {
				int index = PlayerSlots.getProfileIndex(slot, inventory);
				//? if >=1.21.6 {
				views.add(new SlotView(slot.x, slot.y, index, slot.getNoItemIcon()));
				//?} else {
				/*views.add(new SlotView(slot.x, slot.y, index, slot.getNoItemIcon() != null ? slot.getNoItemIcon().getSecond() : null));
				*///?}
			}
			return views;
		}
		Identifier[] armor = {InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};
		for (int i = 0; i < armor.length; i++) {
			views.add(new SlotView(8, 8 + i * 18, Profile.HELMET_SLOT - i, armor[i]));
		}
		for (int i = 0; i < Profile.SIZE - Profile.HOTBAR_SIZE; i++) {
			views.add(new SlotView(8 + (i % 9) * 18, 84 + (i / 9) * 18, Profile.HOTBAR_SIZE + i, null));
		}
		for (int i = 0; i < Profile.HOTBAR_SIZE; i++) {
			views.add(new SlotView(8 + i * 18, 142, i, null));
		}
		views.add(new SlotView(77, 62, Profile.OFF_HAND_SLOT, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD));
		return views;
	}

	@Override
	protected void init() {
		int gap = 12;
		int maxColumns = (this.width - INVENTORY_WIDTH - gap - 20 - 22) / 18;
		int columns = Mth.clamp(maxColumns, 5, 9);
		int pickerWidth = ItemGrid.getPanelWidth(columns);
		int left = (this.width - (INVENTORY_WIDTH + gap + pickerWidth)) / 2;
		int contentHeight = 24 + INVENTORY_HEIGHT + 4 + 20;
		int top = Math.max(4, (this.height - contentHeight) / 2 + 6);

		this.titleY     = top - 14;
		this.inventoryX = left;
		this.inventoryY = top + 24;
		int pickerX = left + INVENTORY_WIDTH + gap;
		this.picker.setBounds(pickerX, this.inventoryY, columns, INVENTORY_HEIGHT);

		EditBox nameBox = new EditBox(this.font, left, top, INVENTORY_WIDTH, 20, SpecificSlots.text("screen.editor.name"));
		nameBox.setMaxLength(48);
		nameBox.setValue(this.name);
		nameBox.setHint(SpecificSlots.text("screen.editor.name").withStyle(ChatFormatting.GRAY));
		nameBox.setResponder(value -> this.name = value);
		this.addRenderableWidget(nameBox);

		EditBox searchBox = new EditBox(this.font, pickerX, top, pickerWidth, 20, SpecificSlots.text("screen.editor.search"));
		searchBox.setMaxLength(64);
		searchBox.setValue(this.query);
		searchBox.setHint(SpecificSlots.text("screen.editor.search.hint").withStyle(ChatFormatting.GRAY));
		searchBox.setResponder(value -> {
			this.query = value;
			this.picker.setItems(this.catalog.search(value));
		});
		this.addRenderableWidget(searchBox);

		int buttonsY = this.inventoryY + INVENTORY_HEIGHT + 4;
		int halfInventory = (INVENTORY_WIDTH - 4) / 2;
		Button importButton = this.addRenderableWidget(Button.builder(SpecificSlots.text("screen.editor.import_inventory"), button -> this.importInventory())
				.bounds(left, buttonsY, halfInventory, 20)
				.tooltip(Tooltip.create(SpecificSlots.text("screen.editor.import_inventory.tooltip")))
				.build());
		importButton.active = this.minecraft.player != null;
		this.addRenderableWidget(Button.builder(SpecificSlots.text("screen.editor.clear"), button -> this.clearAll())
				.bounds(left + INVENTORY_WIDTH - halfInventory, buttonsY, halfInventory, 20)
				.build());

		int halfPicker = (pickerWidth - 4) / 2;
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.saveAndClose())
				.bounds(pickerX, buttonsY, halfPicker, 20)
				.build());
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.cancel())
				.bounds(pickerX + pickerWidth - halfPicker, buttonsY, halfPicker, 20)
				.build());
	}

	//? if >=1.21.6 {
	@Override
	public boolean isInGameUi() {
		return this.minecraft.level != null;
	}
	//?} elif >=1.20.5 {
	/*@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		if (this.minecraft.level != null) {
			this.renderTransparentBackground(graphics);
		} else {
			super.extractBackground(graphics, mouseX, mouseY, a);
		}
	}
	*///?}

	@Override
	//? if >=26.4 {
	/*public void extractRenderState(GuiGraphicsExtractor graphics) {
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		float a = graphics.partialTicks();
	*///?} else {
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	//?}
		//? if >=1.20.2 && <1.21.6 {
		/*super.extractRenderState(graphics, mouseX, mouseY, a);
		*///?} elif <1.20.2 {
		/*this.extractBackground(graphics);
		*///?}
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		if (this.titleY >= 2) {
			graphics.centeredText(this.font, this.title, this.width / 2, this.titleY, 0xFFFFFFFF);
		}

		int hoveredSlot = this.getPanelSlot(mouseX, mouseY);
		this.extractInventory(graphics, mouseX, mouseY, hoveredSlot);
		int hoveredCell = this.picker.extract(graphics, this.font, mouseX, mouseY);

		//? if >=1.21.6 || <1.20.2 {
		super.extractRenderState(graphics/*? if <26.4 {*/, mouseX, mouseY, a/*?}*/);
		//?}

		if (this.carried != null) {
			//? if >=1.21.6 {
			graphics.nextStratum();
			graphics.item(ProfilePanel.getStack(this.carried), mouseX - 8, mouseY - 8);
			//?} else {
			/*GuiDraw.push(graphics);
			graphics.pose().translate(0.0F, 0.0F, 232.0F);
			graphics.item(ProfilePanel.getStack(this.carried), mouseX - 8, mouseY - 8);
			GuiDraw.pop(graphics);
			*///?}
		} else if (hoveredSlot >= 0) {
			List<Component> lines = this.getSlotTooltip(hoveredSlot);
			if (!lines.isEmpty()) {
				GuiDraw.tooltip(graphics, this.font, lines, mouseX, mouseY);
			}
		} else if (hoveredCell >= 0) {
			GuiDraw.itemTooltip(graphics, this.font, ProfilePanel.getStack(this.picker.getItems().get(hoveredCell)), mouseX, mouseY);
		}
	}

	private List<Component> getSlotTooltip(int slot) {
		List<Component> lines = new ArrayList<>();
		Item item = this.slots[slot];
		if (item != null) {
			lines.addAll(getTooltipFromItem(this.minecraft, ProfilePanel.getStack(item)));
		}
		SlotMode mode = this.modes[slot];
		if (item == null && !this.hasModeIcon(slot)) {
			return lines;
		}
		if (item != null) {
			lines.add(Component.empty());
		}
		if (mode == SlotMode.ANY_ITEM) {
			lines.add(SpecificSlots.text("screen.editor.any_item").withStyle(ChatFormatting.AQUA));
		} else if (mode == SlotMode.LOCKED) {
			lines.add(SpecificSlots.text("screen.editor.locked").withStyle(ChatFormatting.GOLD));
		}
		lines.add(SpecificSlots.text(mode == SlotMode.ANY_ITEM ? "screen.editor.any_item.disable" : "screen.editor.any_item.enable").withStyle(ChatFormatting.GRAY));
		if (item != null) {
			lines.add(SpecificSlots.text(mode == SlotMode.LOCKED ? "screen.editor.locked.disable" : "screen.editor.locked.enable").withStyle(ChatFormatting.GRAY));
		}
		return lines;
	}

	private boolean hasModeIcon(int slot) {
		return switch (this.modes[slot]) {
			case STRICT -> false;
			case ANY_ITEM -> slot < Profile.SIZE || this.slots[slot] != null;
			case LOCKED -> this.slots[slot] != null;
		};
	}

	private void extractInventory(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int hoveredSlot) {
		int x = this.inventoryX;
		int y = this.inventoryY;
		GuiDraw.texture(graphics, AbstractContainerScreen.INVENTORY_LOCATION, x, y, 0.0F, 0.0F, INVENTORY_WIDTH, INVENTORY_HEIGHT, 256, 256);
		LocalPlayer player = this.minecraft.player;
		if (player != null) {
			//? if >=26.4 {
			/*net.minecraft.client.gui.screens.social.EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, x + 26, y + 8, x + 75, y + 78, 30.0F, 0.0625F, player);
			*///?} else {
			//? if >=1.20.2 {
			InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, x + 26, y + 8, x + 75, y + 78, 30, 0.0625F, mouseX, mouseY, player);
			//?} else {
			/*InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, x + 51, y + 75, 30, x + 51 - mouseX, y + 25 - mouseY, player);
			*///?}
			//?}
		}
		graphics.text(this.font, CRAFTING_TITLE, x + 97, y + 6, 0xFF404040, false);
		GuiDraw.recipeButton(graphics, x + 104, y + 61);

		for (SlotView view : this.slotViews) {
			int slotX = x + view.x();
			int slotY = y + view.y();
			int index = view.profileIndex();
			Item item = index < 0 ? null : this.slots[index];
			if (item == null && view.emptyIcon() != null) {
				GuiDraw.emptySlotIcon(graphics, view.emptyIcon(), slotX, slotY);
			}
			if (index < 0) {
				continue;
			}
			boolean hovered = index == hoveredSlot;
			if (hovered) {
				GuiDraw.slotHighlightBack(graphics, slotX, slotY);
			}
			if (item != null) {
				graphics.item(ProfilePanel.getStack(item), slotX, slotY);
			}
			if (this.hasModeIcon(index)) {
				GuiDraw.push(graphics);
				//? if <1.21.6 {
				/*graphics.pose().translate(0.0F, 0.0F, 200.0F);
				*///?}
				if (this.modes[index] == SlotMode.LOCKED) {
					GuiDraw.sprite(graphics, LOCKED_ICON, slotX, slotY, 7, 8);
				} else {
					GuiDraw.sprite(graphics, ANY_ITEM_ICON, slotX, slotY, 9, 7);
				}
				GuiDraw.pop(graphics);
			}
			if (hovered) {
				GuiDraw.slotHighlightFront(graphics, slotX, slotY);
			}
		}
	}

	private int getPanelSlot(double mouseX, double mouseY) {
		for (SlotView view : this.slotViews) {
			if (view.profileIndex() < 0) {
				continue;
			}
			int x = this.inventoryX + view.x() - 1;
			int y = this.inventoryY + view.y() - 1;
			if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) {
				return view.profileIndex();
			}
		}
		return -1;
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();
		boolean shift = event.hasShiftDown();
		boolean control = event.hasControlDown();
	//?} else {
	/*public boolean mouseClicked(double mouseX, double mouseY, int button) {
		boolean shift = Screen.hasShiftDown();
		boolean control = Screen.hasControlDown();
	*///?}
		int slot = this.getPanelSlot(mouseX, mouseY);
		int cell = this.picker.getCell(mouseX, mouseY);
		if (button == InputConstants.MOUSE_BUTTON_RIGHT && this.carried != null && slot < 0 && cell < 0) {
			this.carried = null;
			return true;
		}

		if (super.mouseClicked(/*? if >=1.21.9 {*/event, doubleClick/*?} else {*//*mouseX, mouseY, button*//*?}*/)) {
			return true;
		}

		if (slot >= 0) {
			this.setFocused(null);
			if (control && button == InputConstants.MOUSE_BUTTON_LEFT) {
				this.toggleMode(slot, SlotMode.ANY_ITEM);
			} else if (control && button == InputConstants.MOUSE_BUTTON_RIGHT) {
				this.toggleMode(slot, SlotMode.LOCKED);
			} else {
				this.clickSlot(slot, button, shift);
			}
			return true;
		}

		if (cell >= 0) {
			this.setFocused(null);
			Item item = this.picker.getItems().get(cell);
			if (button == InputConstants.MOUSE_BUTTON_LEFT && shift) {
				this.putIntoFirstEmpty(item);
			} else if (button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_MIDDLE) {
				this.carried = item == this.carried ? null : item;
			} else if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
				this.carried = null;
			}
			return true;
		}

		if (this.carried != null && !this.isInsidePanels(mouseX, mouseY)) {
			this.setFocused(null);
			this.carried = null;
			return true;
		}

		return this.picker.startScrolling(mouseX, mouseY);
	}

	private boolean isInsidePanels(double mouseX, double mouseY) {
		boolean insideInventory = mouseX >= this.inventoryX && mouseX < this.inventoryX + INVENTORY_WIDTH && mouseY >= this.inventoryY && mouseY < this.inventoryY + INVENTORY_HEIGHT;
		return insideInventory || this.picker.isInside(mouseX, mouseY);
	}

	private void clickSlot(int slot, int button, boolean shift) {
		if (button == InputConstants.MOUSE_BUTTON_LEFT) {
			if (this.carried != null) {
				this.pushHistory();
				this.setSlot(slot, this.carried);
				this.startPainting(button, slot);
			} else if (this.slots[slot] != null) {
				this.pushHistory();
				if (!shift) {
					this.carried = this.slots[slot];
				}
				this.setSlot(slot, null);
			}
		} else if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
			if (this.slots[slot] != null || this.missing[slot]) {
				this.pushHistory();
				this.setSlot(slot, null);
			}
			this.startPainting(button, slot);
		} else if (button == InputConstants.MOUSE_BUTTON_MIDDLE && this.slots[slot] != null) {
			this.carried = this.slots[slot];
		}
	}

	private void setSlot(int slot, @Nullable Item item) {
		this.slots[slot]   = item;
		this.missing[slot] = false;
	}

	private void toggleMode(int slot, SlotMode mode) {
		if (mode == SlotMode.LOCKED && this.slots[slot] == null) {
			return;
		}
		this.pushHistory();
		this.paintedMode = this.modes[slot] == mode ? SlotMode.STRICT : mode;
		this.modes[slot] = this.paintedMode;
	}

	private void startPainting(int button, int slot) {
		this.paintButton = button;
		this.lastPainted = slot;
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();
	//?} else {
	/*public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
	*///?}
		if (this.picker.drag(mouseY)) {
			return true;
		}
		if (this.paintedMode != null) {
			int slot = this.getPanelSlot(mouseX, mouseY);
			if (slot >= 0 && (this.paintedMode != SlotMode.LOCKED || this.slots[slot] != null)) {
				this.modes[slot] = this.paintedMode;
			}
			return true;
		}
		if (this.paintButton >= 0) {
			int slot = this.getPanelSlot(mouseX, mouseY);
			if (slot >= 0 && slot != this.lastPainted) {
				this.lastPainted = slot;
				if (this.paintButton == InputConstants.MOUSE_BUTTON_LEFT && this.carried != null) {
					this.setSlot(slot, this.carried);
				} else if (this.paintButton == InputConstants.MOUSE_BUTTON_RIGHT) {
					this.setSlot(slot, null);
				}
			}
			return true;
		}
		return super.mouseDragged(/*? if >=1.21.9 {*/event, dx, dy/*?} else {*//*mouseX, mouseY, button, dx, dy*//*?}*/);
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseReleased(MouseButtonEvent event) {
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();
	//?} else {
	/*public boolean mouseReleased(double mouseX, double mouseY, int button) {
	*///?}
		this.paintButton = -1;
		this.lastPainted = -1;
		this.paintedMode = null;
		this.picker.stopScrolling();
		return super.mouseReleased(/*? if >=1.21.9 {*/event/*?} else {*//*mouseX, mouseY, button*//*?}*/);
	}

	@Override
	//? if >=1.20.2 {
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
	//?} else {
	/*public boolean mouseScrolled(double x, double y, double scrollY) {
	*///?}
		return this.picker.scroll(x, y, scrollY) || super.mouseScrolled(x, y, /*? if >=1.20.2 {*/scrollX, /*?}*/scrollY);
	}

	@Override
	//? if >=1.21.9 {
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		boolean shift = event.hasShiftDown();
		boolean control = event.hasControlDown();
		boolean escape = event.isEscape();
	//?} else {
	/*public boolean keyPressed(int key, int scanCode, int modifiers) {
		boolean shift = Screen.hasShiftDown();
		boolean control = Screen.hasControlDown();
		boolean escape = key == InputConstants.KEY_ESCAPE;
	*///?}
		boolean typing = this.getFocused() instanceof EditBox;
		if (escape && this.carried != null) {
			this.carried = null;
			return true;
		}
		if (!typing) {
			if (control && key == InputConstants.KEY_Z) {
				if (shift) {
					this.redo();
				} else {
					this.undo();
				}
				return true;
			}
			if (control && key == InputConstants.KEY_Y) {
				this.redo();
				return true;
			}
			if (key == InputConstants.KEY_DELETE || key == InputConstants.KEY_BACKSPACE || key == InputConstants.KEY_Q) {
				int slot = this.getPanelSlot(this.mouseX, this.mouseY);
				if (slot >= 0 && (this.slots[slot] != null || this.missing[slot])) {
					this.pushHistory();
					this.setSlot(slot, null);
					return true;
				}
			}
		}
		return super.keyPressed(/*? if >=1.21.9 {*/event/*?} else {*//*key, scanCode, modifiers*//*?}*/);
	}

	private void putIntoFirstEmpty(Item item) {
		for (int i = 0; i < Profile.SIZE; i++) {
			if (this.slots[i] == null && !this.missing[i]) {
				this.pushHistory();
				this.setSlot(i, item);
				return;
			}
		}
	}

	private void importInventory() {
		LocalPlayer player = this.minecraft.player;
		if (player == null) {
			return;
		}
		this.pushHistory();
		for (int i = 0; i < Profile.TOTAL_SIZE; i++) {
			ItemStack stack = player.getInventory().getItem(i);
			this.setSlot(i, stack.isEmpty() ? null : stack.getItem());
		}
	}

	private void clearAll() {
		this.pushHistory();
		Arrays.fill(this.slots, null);
		Arrays.fill(this.missing, false);
		System.arraycopy(SlotMode.getDefaults(), 0, this.modes, 0, this.modes.length);
	}

	private EditorState captureState() {
		return new EditorState(this.slots.clone(), this.missing.clone(), this.modes.clone());
	}

	private void restoreState(EditorState state) {
		System.arraycopy(state.slots(), 0, this.slots, 0, this.slots.length);
		System.arraycopy(state.missing(), 0, this.missing, 0, this.missing.length);
		System.arraycopy(state.modes(), 0, this.modes, 0, this.modes.length);
	}

	private void pushHistory() {
		this.undoHistory.push(this.captureState());
		while (this.undoHistory.size() > MAX_HISTORY) {
			this.undoHistory.removeLast();
		}
		this.redoHistory.clear();
	}

	private void undo() {
		if (this.undoHistory.isEmpty()) {
			return;
		}
		this.redoHistory.push(this.captureState());
		this.restoreState(this.undoHistory.pop());
	}

	private void redo() {
		if (this.redoHistory.isEmpty()) {
			return;
		}
		this.undoHistory.push(this.captureState());
		this.restoreState(this.redoHistory.pop());
	}

	private void saveAndClose() {
		String trimmed = this.name.trim();
		this.profile.setName(trimmed.isEmpty() ? this.manager.nextProfileName() : trimmed);
		this.profile.setItems(this.slots, this.missing);
		this.profile.setModes(this.getSavedModes());
		this.manager.save(this.profile);
		ScreenUtils.set(this.parent.select(this.profile));
	}

	private SlotMode[] getSavedModes() {
		SlotMode[] saved = this.modes.clone();
		for (int i = 0; i < saved.length; i++) {
			if (saved[i] == SlotMode.LOCKED && this.slots[i] == null && !this.missing[i]) {
				saved[i] = SlotMode.getDefault(i);
			}
		}
		return saved;
	}

	private void cancel() {
		if (!this.created) {
			ScreenUtils.set(this.parent.select(this.profile));
			return;
		}
		this.manager.delete(this.profile);
		ScreenUtils.set(this.returnTo == null ? this.parent : this.parent.select(this.returnTo));
	}

	@Override
	public void onClose() {
		this.saveAndClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private record EditorState(Item[] slots, boolean[] missing, SlotMode[] modes) {

	}

	private record SlotView(int x, int y, int profileIndex, @Nullable Identifier emptyIcon) {

	}
}
