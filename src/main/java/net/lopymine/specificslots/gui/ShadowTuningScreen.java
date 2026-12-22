package net.lopymine.specificslots.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.*;
import net.lopymine.specificslots.gui.widget.*;
import net.lopymine.specificslots.render.*;
import net.lopymine.specificslots.shadow.ShadowTextures;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.*;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}

public class ShadowTuningScreen extends Screen {

	@Nullable
	private final Screen parent;
	@Nullable
	private final Runnable onReturn;
	private final SpecificSlotsShadowsConfig config = SpecificSlotsConfig.getInstance().getShadowsConfig();
	private final SpecificSlotsOutlineConfig outline = this.config.getOutlineConfig();
	private final float[] values;
	private final float[] originalValues;
	private final ShadowSplitMode originalSplitMode;
	private final boolean originalSmoothBlocks;
	private final ShadowResolution originalResolution;
	private final int originalOutlineColor;
	private final float originalOutlineOpacity;
	private final float originalOutlineDetail;
	private final ItemCatalog catalog = new ItemCatalog();
	private final List<Item> allItems;
	private final ItemGrid grid = new ItemGrid((graphics, item, x, y) -> SlotOverlayRenderer.renderShadow(graphics, item, x, y, ShadowLook.of(this.style)));

	private ShadowStyle style;
	private String query = "";
	@Nullable
	private Item previewItem;
	private int requestedEpoch = -1;

	private int previewX;
	private int frameTop;
	private int frameHeight;
	private int swatchX;
	private int swatchY;

	public ShadowTuningScreen(@Nullable Screen parent, ShadowStyle style) {
		this(parent, style, null);
	}

	public ShadowTuningScreen(@Nullable Screen parent, ShadowStyle style, @Nullable Runnable onReturn) {
		super(SpecificSlots.text("screen.tuning.title"));
		this.parent                 = parent;
		this.onReturn               = onReturn;
		this.values                 = new float[]{this.config.getTransparentThreshold(), this.config.getLightThreshold(), this.config.getMediumThreshold()};
		this.originalValues         = this.values.clone();
		this.originalSplitMode      = this.config.getSplitMode();
		this.originalSmoothBlocks   = this.config.isSmoothBlocks();
		this.originalResolution     = this.config.getShadowResolution();
		this.originalOutlineColor   = this.outline.getColor();
		this.originalOutlineOpacity = this.outline.getOpacity();
		this.originalOutlineDetail  = this.outline.getDetail();
		this.style                  = style == ShadowStyle.OUTLINE ? ShadowStyle.OUTLINE : ShadowStyle.GENERATED;
		this.allItems               = this.catalog.search("");
		this.previewItem            = this.allItems.isEmpty() ? null : this.allItems.get(0);
		this.grid.setItems(this.allItems);
	}

	@Override
	protected void init() {
		int margin = 10;
		int previewWidth = 84;
		int gap = 6;

		int controlsY = 22;
		int controlGap = 4;
		int controlWidth = Math.min(130, (this.width - margin * 2 - controlGap * 3) / 4);
		int controlStep = controlWidth + controlGap;
		int controlsLeft = (this.width - (controlWidth * 4 + controlGap * 3)) / 2;
		boolean generated = this.style == ShadowStyle.GENERATED;
		this.addRenderableWidget(Button.builder(SpecificSlots.text("screen.tuning.style", this.style.getText()), button -> this.switchStyle())
				.bounds(controlsLeft, controlsY, controlWidth, 20)
				.tooltip(Tooltip.create(SpecificSlots.text("screen.tuning.style.tooltip")))
				.build());
		if (generated) {
			this.addGeneratedControls(controlsLeft + controlStep, controlsY, controlWidth, controlStep);
			int sliderWidth = Math.min(this.width - margin * 2, 360);
			this.addRenderableWidget(new SpectrumSlider((this.width - sliderWidth) / 2, controlsY + 27, sliderWidth, this.values, this::applyValues));
		} else {
			this.addOutlineControls(controlsLeft + controlStep, controlsY, controlWidth, controlStep);
		}

		this.frameTop    = controlsY + (generated ? 62 : 26);
		this.frameHeight = Math.max(50, this.height - 32 - this.frameTop);
		int columns = Mth.clamp((this.width - margin * 2 - previewWidth - gap - 22) / 18, 5, 20);
		int gridWidth = ItemGrid.getPanelWidth(columns);
		int left = (this.width - (gridWidth + gap + previewWidth)) / 2;
		this.previewX = left + gridWidth + gap;
		this.grid.setBounds(left, this.frameTop, columns, this.frameHeight);

		int bottomY = this.height - 26;
		int right = this.previewX + previewWidth;
		int buttonGap = 4;
		int minSearchWidth = 60;
		int buttonWidth = Math.min(70, (right - left - minSearchWidth) / 4 - buttonGap);
		int buttonStep = buttonWidth + buttonGap;
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.cancel())
				.bounds(right - buttonWidth, bottomY, buttonWidth, 20)
				.build());
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(right - buttonWidth - buttonStep, bottomY, buttonWidth, 20)
				.build());
		this.addRenderableWidget(Button.builder(SpecificSlots.text("screen.tuning.reset"), button -> this.reset(false))
				.bounds(right - buttonWidth - buttonStep * 2, bottomY, buttonWidth, 20)
				.tooltip(Tooltip.create(SpecificSlots.text("screen.tuning.reset.tooltip", this.style.getText())))
				.build());
		this.addRenderableWidget(Button.builder(SpecificSlots.text("screen.tuning.reset_all"), button -> this.reset(true))
				.bounds(right - buttonWidth - buttonStep * 3, bottomY, buttonWidth, 20)
				.tooltip(Tooltip.create(SpecificSlots.text("screen.tuning.reset_all.tooltip")))
				.build());

		EditBox searchBox = new EditBox(this.font, left, bottomY, right - buttonStep * 4 - left, 20, SpecificSlots.text("screen.editor.search"));
		searchBox.setMaxLength(64);
		searchBox.setValue(this.query);
		searchBox.setHint(SpecificSlots.text("screen.editor.search.hint").withStyle(ChatFormatting.GRAY));
		searchBox.setResponder(value -> {
			this.query = value;
			this.grid.setItems(this.catalog.search(value));
		});
		this.addRenderableWidget(searchBox);
	}

	private void switchStyle() {
		this.style = this.style == ShadowStyle.GENERATED ? ShadowStyle.OUTLINE : ShadowStyle.GENERATED;
		this.rebuildWidgets();
	}

	private void addGeneratedControls(int x, int y, int width, int step) {
		this.addRenderableWidget(Button.builder(this.getSplitText(), button -> {
			this.config.setSplitMode(this.config.getSplitMode() == ShadowSplitMode.PIXELS ? ShadowSplitMode.RANGE : ShadowSplitMode.PIXELS);
			button.setMessage(this.getSplitText());
		}).bounds(x, y, width, 20).tooltip(Tooltip.create(SpecificSlots.text("screen.tuning.split.tooltip"))).build());
		this.addRenderableWidget(Button.builder(this.getSmoothText(), button -> {
			this.config.setSmoothBlocks(!this.config.isSmoothBlocks());
			button.setMessage(this.getSmoothText());
		}).bounds(x + step, y, width, 20).tooltip(Tooltip.create(SpecificSlots.text("screen.tuning.smooth.tooltip"))).build());
		ActionButton resolution = new ActionButton(x + step * 2, y, width, 20, this.getResolutionText(), null, button -> {
			int direction = ((ActionButton) button).getLastButton() == InputConstants.MOUSE_BUTTON_RIGHT ? -1 : 1;
			this.config.setShadowResolution(this.config.getShadowResolution().cycle(direction));
			button.setMessage(this.getResolutionText());
		});
		resolution.setRightClickable(true);
		resolution.setTooltip(Tooltip.create(SpecificSlots.text("screen.tuning.resolution.tooltip")));
		this.addRenderableWidget(resolution);
	}

	private Component getSplitText() {
		return SpecificSlots.text("screen.tuning.split", this.config.getSplitMode().getText());
	}

	private Component getSmoothText() {
		return SpecificSlots.text("screen.tuning.smooth", this.config.isSmoothBlocks() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
	}

	private Component getResolutionText() {
		return SpecificSlots.text("screen.tuning.resolution", this.config.getShadowResolution().getText());
	}

	private void addOutlineControls(int x, int y, int width, int step) {
		PercentSlider detail = new PercentSlider(x, y, width, "screen.tuning.detail", 0.0F, this.outline.getDetail(), this.outline::setDetail);
		detail.setTooltip(Tooltip.create(SpecificSlots.text("modmenu.option.outline_detail.description")));
		this.addRenderableWidget(detail);
		this.addRenderableWidget(new PercentSlider(x + step, y, width, "screen.tuning.opacity", 0.05F, this.outline.getOpacity(), this.outline::setOpacity));

		int swatch = 20;
		int gap = 2;
		this.swatchX = x + step * 2;
		this.swatchY = y;
		EditBox colorBox = new EditBox(this.font, this.swatchX + swatch + gap, y, width - swatch - gap, 20, SpecificSlots.text("modmenu.option.outline_color.name"));
		colorBox.setMaxLength(7);
		colorBox.setValue("#%06X".formatted(this.outline.getColor() & 0xFFFFFF));
		colorBox.setTooltip(Tooltip.create(SpecificSlots.text("screen.tuning.color.tooltip")));
		colorBox.setResponder(value -> {
			boolean valid = value.matches("#?[0-9a-fA-F]{6}");
			colorBox.setTextColor(valid ? 0xFFE0E0E0 : 0xFFFF5555);
			if (valid) {
				this.outline.setColor(Integer.parseInt(value.replace("#", ""), 16));
			}
		});
		this.addRenderableWidget(colorBox);
	}

	private void applyValues() {
		this.config.setTransparentThreshold(this.values[0]);
		this.config.setLightThreshold(this.values[1]);
		this.config.setMediumThreshold(this.values[2]);
	}

	private void reset(boolean all) {
		SpecificSlotsShadowsConfig defaults = SpecificSlotsShadowsConfig.getNewInstance().get();
		if (all || this.style == ShadowStyle.OUTLINE) {
			this.outline.setColor(defaults.getOutlineConfig().getColor());
			this.outline.setOpacity(defaults.getOutlineConfig().getOpacity());
			this.outline.setDetail(defaults.getOutlineConfig().getDetail());
		}
		if (all || this.style == ShadowStyle.GENERATED) {
			this.values[0] = defaults.getTransparentThreshold();
			this.values[1] = defaults.getLightThreshold();
			this.values[2] = defaults.getMediumThreshold();
			this.applyValues();
			this.config.setSplitMode(defaults.getSplitMode());
			this.config.setSmoothBlocks(defaults.isSmoothBlocks());
			this.config.setShadowResolution(defaults.getShadowResolution());
		}
		this.rebuildWidgets();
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
		ShadowTextures textures = ShadowTextures.getInstance();
		if (textures.getEpoch() != this.requestedEpoch) {
			this.requestedEpoch = textures.getEpoch();
			textures.request(this.allItems);
		}
		graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
		int pending = ShadowTextures.getInstance().getPendingCount();
		if (pending > 0) {
			Component progress = SpecificSlots.text("screen.tuning.progress", pending).withStyle(ChatFormatting.GRAY);
			graphics.text(this.font, progress, this.width - 6 - this.font.width(progress), 8, 0xFFFFFFFF, true);
		}

		int hovered = this.grid.extract(graphics, this.font, mouseX, mouseY);
		if (hovered >= 0) {
			this.previewItem = this.grid.getItems().get(hovered);
		}
		this.extractPreview(graphics);
		if (this.style == ShadowStyle.OUTLINE) {
			graphics.fill(this.swatchX, this.swatchY, this.swatchX + 20, this.swatchY + 20, 0xFF000000);
			graphics.fill(this.swatchX + 1, this.swatchY + 1, this.swatchX + 19, this.swatchY + 19, 0xFF000000 | this.outline.getColor());
		}

		//? if >=1.21.6 || <1.20.2 {
		super.extractRenderState(graphics/*? if <26.4 {*/, mouseX, mouseY, a/*?}*/);
		//?}

		if (hovered >= 0) {
			GuiDraw.itemTooltip(graphics, this.font, ProfilePanel.getStack(this.grid.getItems().get(hovered)), mouseX, mouseY);
		}
	}

	private void extractPreview(GuiGraphicsExtractor graphics) {
		int width = 84;
		ProfilePanel.drawFrame(graphics, this.previewX, this.frameTop, width, this.frameHeight);
		if (this.previewItem == null) {
			return;
		}
		int scale = Mth.clamp((this.frameHeight - 36) / 32, 1, 4);
		int size = 16 * scale;
		int x = this.previewX + (width - size) / 2;
		int itemY = this.frameTop + (this.frameHeight - 24 - size * 2 - 6) / 2;
		int shadowY = itemY + size + 6;

		graphics.fill(x - 1, itemY - 1, x + size + 1, itemY + size + 1, 0xFF373737);
		graphics.fill(x, itemY, x + size, itemY + size, 0xFF8B8B8B);
		graphics.fill(x - 1, shadowY - 1, x + size + 1, shadowY + size + 1, 0xFF373737);
		graphics.fill(x, shadowY, x + size, shadowY + size, 0xFF8B8B8B);

		GuiDraw.push(graphics);
		GuiDraw.translate(graphics, x, itemY);
		GuiDraw.scale(graphics, scale, scale);
		graphics.item(ProfilePanel.getStack(this.previewItem), 0, 0);
		GuiDraw.pop(graphics);

		GuiDraw.push(graphics);
		GuiDraw.translate(graphics, x, shadowY);
		GuiDraw.scale(graphics, scale, scale);
		SlotOverlayRenderer.renderShadow(graphics, this.previewItem, 0, 0, ShadowLook.of(this.style));
		GuiDraw.pop(graphics);

		String id = BuiltInRegistries.ITEM.getKey(this.previewItem).getPath();
		String trimmed = this.font.plainSubstrByWidth(id, width - 10);
		graphics.text(this.font, trimmed, this.previewX + (width - this.font.width(trimmed)) / 2, this.frameTop + this.frameHeight - 16, 0xFF404040, false);
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();
	//?} else {
	/*public boolean mouseClicked(double mouseX, double mouseY, int button) {
	*///?}
		if (super.mouseClicked(/*? if >=1.21.9 {*/event, doubleClick/*?} else {*//*mouseX, mouseY, button*//*?}*/)) {
			return true;
		}
		return button == InputConstants.MOUSE_BUTTON_LEFT && this.grid.startScrolling(mouseX, mouseY);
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
		return this.grid.drag(mouseY) || super.mouseDragged(/*? if >=1.21.9 {*/event, dx, dy/*?} else {*//*mouseX, mouseY, button, dx, dy*//*?}*/);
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
		this.grid.stopScrolling();
		return super.mouseReleased(/*? if >=1.21.9 {*/event/*?} else {*//*mouseX, mouseY, button*//*?}*/);
	}

	@Override
	//? if >=1.20.2 {
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
	//?} else {
	/*public boolean mouseScrolled(double x, double y, double scrollY) {
	*///?}
		return this.grid.scroll(x, y, scrollY) || super.mouseScrolled(x, y, /*? if >=1.20.2 {*/scrollX, /*?}*/scrollY);
	}

	private void cancel() {
		this.config.setTransparentThreshold(this.originalValues[0]);
		this.config.setLightThreshold(this.originalValues[1]);
		this.config.setMediumThreshold(this.originalValues[2]);
		this.config.setSplitMode(this.originalSplitMode);
		this.config.setSmoothBlocks(this.originalSmoothBlocks);
		this.config.setShadowResolution(this.originalResolution);
		this.outline.setColor(this.originalOutlineColor);
		this.outline.setOpacity(this.originalOutlineOpacity);
		this.outline.setDetail(this.originalOutlineDetail);
		this.close();
	}

	@Override
	public void onClose() {
		SpecificSlotsConfig.getInstance().saveAsync();
		this.close();
	}

	private void close() {
		if (this.onReturn != null) {
			this.onReturn.run();
		}
		ScreenUtils.set(this.parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
