package net.lopymine.specificslots.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.mossylib.toast.MossyToasts;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.SpecificSlotsShadowsConfig;
import net.lopymine.specificslots.gui.widget.*;
import net.lopymine.specificslots.profile.*;
import net.lopymine.specificslots.render.GuiDraw;
import net.lopymine.specificslots.render.ShadowLook;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.*;
import net.minecraft.util.*;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.9 {
import net.minecraft.client.input.*;
//?}

public class ProfileCarouselScreen extends Screen {

	@Nullable
	private final Screen parent;
	private final ProfileManager manager = ProfileManager.getInstance();

	private int selected;
	private float position;
	private long lastFrame = -1L;
	private boolean previewShadows;

	private boolean pressed;
	private boolean dragging;
	private int pressedCard = -1;
	private double pressX;
	private float pressPosition;
	private double lastDragX;
	private long lastDragTime;
	//? if <1.21.9 {
	/*private long lastClickTime;
	*///?}
	private float velocity;

	private final Map<Profile, Float> shifts = new HashMap<>();
	@Nullable
	private Profile lifted;
	private boolean holding;
	private int liftedFrom;
	private float lift;
	private long pressTime;
	private double pressY;
	private double heldX;
	private double heldY;
	private float grabX;
	private float grabY;

	private final List<CardStop> stops = new ArrayList<>();
	private int centerX;
	private int centerY;
	private int sliderY;
	private int dotsY;

	private ActionButton defaultButton;
	private ActionButton serverButton;
	private ActionButton editButton;
	private ActionButton duplicateButton;
	private ActionButton deleteButton;
	private ActionButton exportButton;
	private ActionButton styleButton;
	private ActionButton pinButton;
	private ActionButton previewButton;
	private ActionButton doneButton;
	private OpacitySlider opacitySlider;
	private MarkerButton defaultOpacityMarker;
	private Button previousButton;
	private Button nextButton;

	public ProfileCarouselScreen(@Nullable Screen parent) {
		super(SpecificSlots.text("screen.profiles.title"));
		this.parent   = parent;
		this.selected = Math.max(0, this.manager.indexOf(this.manager.getActiveProfile()));
		this.position = this.selected;
	}

	public ProfileCarouselScreen select(Profile profile) {
		int index = this.manager.indexOf(profile);
		if (index >= 0) {
			this.selected = index;
			this.position = index;
		}
		return this;
	}

	@Override
	protected void init() {
		this.drop();
		this.lifted   = null;
		this.pressed  = false;
		this.dragging = false;

		int count = this.manager.size();
		this.selected = count == 0 ? 0 : Mth.clamp(this.selected, 0, count - 1);
		this.position = count == 0 ? 0.0F : Mth.clamp(this.position, 0.0F, count - 1.0F);

		int gap = 4;
		int margin = 6;
		int height = 20;
		int column = Mth.clamp((this.width - margin * 2 - gap * 3) / 4, 90, 110);
		int left = (this.width - (column * 4 + gap * 3)) / 2;
		int step = column + gap;
		int firstRow = this.height - 74;
		int secondRow = this.height - 50;
		int thirdRow = this.height - 26;

		this.layoutCards(34, firstRow - 4);

		ActionButton newButton = this.addButton(left, firstRow, column, "new", button -> this.createProfile());
		newButton.setMessage(SpecificSlots.text("screen.profiles.new"));
		this.defaultButton = this.addButton(left + step, firstRow, column, "default", button -> this.makeDefault());
		this.editButton    = this.addButton(left + step * 2, firstRow, column, "edit", button -> this.editSelected());
		this.editButton.setMessage(SpecificSlots.text("screen.profiles.edit"));
		ActionButton importButton = this.addButton(left + step * 3, firstRow, column, "import", button -> this.importProfile());
		importButton.setMessage(SpecificSlots.text("screen.profiles.import"));
		importButton.setTooltip(Tooltip.create(SpecificSlots.text("screen.profiles.import.tooltip")));

		this.duplicateButton = this.addButton(left, secondRow, column, "duplicate", button -> this.duplicateSelected());
		this.duplicateButton.setMessage(SpecificSlots.text("screen.profiles.duplicate"));
		this.serverButton = this.addButton(left + step, secondRow, column, "server", button -> this.toggleServer());
		this.deleteButton = this.addButton(left + step * 2, secondRow, column, "delete", button -> this.deleteSelected(((ActionButton) button).isControlDown()));
		this.deleteButton.setMessage(SpecificSlots.text("screen.profiles.delete"));
		this.deleteButton.setTooltip(Tooltip.create(SpecificSlots.text("screen.profiles.delete.tooltip")));
		this.exportButton = this.addButton(left + step * 3, secondRow, column, "export", button -> this.exportSelected());
		this.exportButton.setMessage(SpecificSlots.text("screen.profiles.export"));
		this.exportButton.setTooltip(Tooltip.create(SpecificSlots.text("screen.profiles.export.tooltip")));

		int side = (column * 4 + gap * 3 - height - gap * 2) / 2;
		int doneX = left + side + gap + height + gap;
		this.styleButton = this.addButton(left, thirdRow, side, "style", button -> this.cycleStyle(getDirection(button)));
		this.styleButton.setRightClickable(true);
		this.pinButton = this.addButton(left + side + gap, thirdRow, height, "pin_off", button -> this.togglePin());
		this.doneButton = this.addButton(doneX, thirdRow, left + column * 4 + gap * 3 - doneX, "done", button -> this.selectAndClose());

		this.previewButton = this.addButton(6, 6, height, "items", button -> {
			this.previewShadows = !this.previewShadows;
			this.updateButtons();
		});
		ActionButton tuneButton = this.addButton(this.width - 6 - height, 6, height, "tune", button -> ScreenUtils.set(new ShadowTuningScreen(this, ShadowLook.of(this.getSelectedProfile()).style())));
		tuneButton.setMessage(SpecificSlots.text("screen.profiles.tune"));
		tuneButton.setTooltip(Tooltip.create(tuneButton.getMessage()));

		int sliderWidth = Math.round(ProfilePanel.WIDTH * this.stops.get(0).scale());
		this.opacitySlider = this.addRenderableWidget(new OpacitySlider(this.centerX - sliderWidth / 2, this.sliderY, sliderWidth, this::changeOpacity, this::saveOpacity));
		this.defaultOpacityMarker = this.addRenderableWidget(new MarkerButton(button -> this.resetOpacity()));

		this.previousButton = this.addRenderableWidget(new ArrowButton("previous", SpecificSlots.text("screen.profiles.previous"), button -> this.navigate(-1)));
		this.nextButton     = this.addRenderableWidget(new ArrowButton("next", SpecificSlots.text("screen.profiles.next"), button -> this.navigate(1)));

		this.updateButtons();
	}

	private ActionButton addButton(int x, int y, int width, String icon, Button.OnPress onPress) {
		return this.addRenderableWidget(new ActionButton(x, y, width, 20, Component.empty(), icon, onPress));
	}

	private static int getDirection(Button button) {
		return ((ActionButton) button).getLastButton() == InputConstants.MOUSE_BUTTON_RIGHT ? -1 : 1;
	}

	private void layoutCards(int top, int bottom) {
		int badges = ActionButton.ICON_SIZE + 4;
		int dots = 24 + OpacitySlider.HEIGHT;
		int gap = 14;
		float centerScale = Mth.clamp((bottom - top - badges - dots) / (float) ProfilePanel.HEIGHT, 0.5F, 1.0F);
		float cardHeight = ProfilePanel.HEIGHT * centerScale;
		float free = Math.max(0.0F, bottom - top - badges - cardHeight - dots);

		this.centerX = this.width / 2;
		this.centerY = Math.round(top + free / 2.0F + badges + cardHeight / 2.0F);
		int cardBottom = Math.round(this.centerY + cardHeight / 2.0F);
		this.sliderY = cardBottom + 4;
		this.dotsY   = cardBottom + dots - 9;

		this.stops.clear();
		this.stops.add(new CardStop(0.0F, centerScale, 0.0F));
		float sideScale = centerScale * 0.7F;
		float dim = 0.3F;
		while (true) {
			CardStop previous = this.stops.get(this.stops.size() - 1);
			float x = previous.x() + ProfilePanel.WIDTH * (previous.scale() + sideScale) / 2.0F + gap;
			this.stops.add(new CardStop(x, sideScale, dim));
			if (x - ProfilePanel.WIDTH * sideScale / 2.0F > this.width / 2.0F) {
				break;
			}
			sideScale = Math.max(centerScale * 0.5F, sideScale * 0.86F);
			dim       = Math.min(0.66F, dim + 0.145F);
		}
	}

	private void updateButtons() {
		Profile profile = this.getSelectedProfile();
		boolean present = profile != null;
		ServerInfo server = this.manager.getServer();
		String place = ServerInfo.getPlace(server);
		boolean isDefault = present && this.manager.isDefault(profile);
		boolean bound = present && this.manager.isBoundToServer(profile);
		boolean pinned = present && profile.getStyle() != null;
		ShadowLook look = ShadowLook.of(profile);

		this.defaultButton.active = present && !isDefault;
		this.defaultButton.setMessage(SpecificSlots.text(isDefault ? "screen.profiles.used_by_default" : "screen.profiles.use_by_default"));
		this.defaultButton.setTooltip(Tooltip.create(SpecificSlots.text("screen.profiles.default.tooltip")));

		this.serverButton.setIcon(bound ? "server_unbind" : "server");
		this.serverButton.active = present && server != null;
		this.serverButton.setMessage(SpecificSlots.text((bound ? "screen.profiles.unbind_" : "screen.profiles.bind_") + place));
		this.serverButton.setTooltip(Tooltip.create(server == null
				? SpecificSlots.text("screen.profiles.bind_server.unavailable")
				: SpecificSlots.text((bound ? "screen.profiles.unbind_" : "screen.profiles.bind_") + place + ".tooltip", Component.literal(server.displayName()).withStyle(ChatFormatting.AQUA))));

		this.editButton.active      = present;
		this.duplicateButton.active = present;
		this.deleteButton.active    = present;
		this.exportButton.active    = present;

		this.styleButton.setMessage(SpecificSlots.text("screen.profiles.style", look.style().getText()));
		this.styleButton.setTooltip(Tooltip.create(SpecificSlots.text(pinned ? "screen.profiles.style.pinned" : "screen.profiles.style.global")));
		this.opacitySlider.setOpacity(look.opacity());
		this.opacitySlider.setTooltip(Tooltip.create(SpecificSlots.text(pinned ? "screen.profiles.opacity.pinned" : "screen.profiles.opacity.global")));
		this.opacitySlider.placeMarker(this.defaultOpacityMarker, getDefaultOpacity(look.style()));
		Widgets.setVisible(this.opacitySlider, present);
		Widgets.setVisible(this.defaultOpacityMarker, present);
		this.pinButton.active = present;
		this.pinButton.setIcon(pinned ? "pin" : "pin_off");
		this.pinButton.setMessage(SpecificSlots.text(pinned ? "screen.profiles.unpin" : "screen.profiles.pin"));
		this.pinButton.setTooltip(Tooltip.create(SpecificSlots.text(pinned ? "screen.profiles.unpin.tooltip" : "screen.profiles.pin.tooltip")));

		this.previewButton.setIcon(this.previewShadows ? "shadows" : "items");
		this.previewButton.setMessage(SpecificSlots.text(this.previewShadows ? "screen.profiles.preview.shadows" : "screen.profiles.preview.items"));
		this.previewButton.setTooltip(Tooltip.create(this.previewButton.getMessage()));

		boolean selectable = present && this.minecraft.level != null && !this.manager.isActive(profile);
		this.doneButton.setMessage(selectable ? SpecificSlots.text("screen.profiles.select") : CommonComponents.GUI_DONE);
		this.doneButton.setTooltip(selectable ? Tooltip.create(SpecificSlots.text("screen.profiles.select.tooltip." + place)) : null);

		int count = this.manager.size();
		int dotsWidth = this.getDotsWidth();
		Widgets.setVisible(this.previousButton, count > 1);
		Widgets.setVisible(this.nextButton, count > 1);
		this.previousButton.active  = this.selected > 0;
		this.nextButton.active      = this.selected < count - 1;
		int arrowGap = 4;
		this.previousButton.setPosition(this.centerX - dotsWidth / 2 - arrowGap - ArrowButton.WIDTH, this.dotsY - ArrowButton.HEIGHT / 2);
		this.nextButton.setPosition(this.centerX + dotsWidth / 2 + arrowGap, this.dotsY - ArrowButton.HEIGHT / 2);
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
		this.updateAnimation();

		graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
		ServerInfo server = this.manager.getServer();
		if (server != null) {
			Component subtitle = SpecificSlots.text("screen.profiles." + ServerInfo.getPlace(server), Component.literal(server.displayName()).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY);
			graphics.centeredText(this.font, subtitle, this.width / 2, 19, 0xFFFFFFFF);
		}

		this.extractCarousel(graphics, mouseX, mouseY);
		this.extractDots(graphics);

		//? if >=1.21.6 || <1.20.2 {
		super.extractRenderState(graphics/*? if <26.4 {*/, mouseX, mouseY, a/*?}*/);
		//?}
	}

	private void extractCarousel(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		List<Profile> profiles = this.manager.getProfiles();
		int count = profiles.size();
		if (count == 0) {
			this.extractEmptyCard(graphics);
			return;
		}

		List<CardEntry> entries = this.getVisibleCards();
		entries.sort(Comparator.comparingDouble(entry -> -Math.abs(entry.offset())));

		for (CardEntry entry : entries) {
			Profile profile = profiles.get(entry.index());
			if (profile == this.lifted) {
				this.extractGap(graphics, this.getTransform(entry.offset()));
				continue;
			}
			CardTransform transform = this.getTransform(entry.offset() + this.shifts.getOrDefault(profile, 0.0F));
			this.extractCard(graphics, profile, transform, Math.abs(entry.offset()) < 0.5F && !this.dragging && this.lifted == null, mouseX, mouseY);
		}
		if (this.lifted != null) {
			GuiDraw.push(graphics);
			//? if <1.21.6 {
			/*graphics.pose().translate(0.0F, 0.0F, 200.0F);
			*///?}
			this.extractCard(graphics, this.lifted, this.getLiftedTransform(), false, mouseX, mouseY);
			GuiDraw.pop(graphics);
		}
	}

	private void extractGap(GuiGraphicsExtractor graphics, CardTransform transform) {
		GuiDraw.push(graphics);
		GuiDraw.translate(graphics, transform.x(), transform.y());
		GuiDraw.scale(graphics, transform.scale(), transform.scale());
		GuiDraw.translate(graphics, -ProfilePanel.WIDTH / 2.0F, -ProfilePanel.HEIGHT / 2.0F);
		graphics.fill(0, 0, ProfilePanel.WIDTH, ProfilePanel.HEIGHT, Argb.color(Math.round(this.lift * 80.0F), 0, 0, 0));
		graphics.outline(0, 0, ProfilePanel.WIDTH, ProfilePanel.HEIGHT, Argb.color(Math.round(this.lift * 140.0F), 255, 255, 255));
		GuiDraw.pop(graphics);
	}

	private void extractCard(GuiGraphicsExtractor graphics, Profile profile, CardTransform transform, boolean interactive, int mouseX, int mouseY) {
		int hovered = interactive ? this.getHoveredSlot(transform, mouseX, mouseY) : -1;
		boolean pinned = profile.getStyle() != null;

		GuiDraw.push(graphics);
		GuiDraw.translate(graphics, transform.x(), transform.y());
		GuiDraw.scale(graphics, transform.scale(), transform.scale());
		GuiDraw.translate(graphics, -ProfilePanel.WIDTH / 2.0F, -ProfilePanel.HEIGHT / 2.0F);

		Component name = Component.literal(this.font.plainSubstrByWidth(profile.getName(), ProfilePanel.WIDTH - (pinned ? 32 : 16)));
		ShadowLook shadows = this.previewShadows ? ShadowLook.of(profile) : null;
		ProfilePanel.draw(graphics, this.font, profile.getItems(), name, 0, 0, shadows, hovered);
		if (pinned) {
			int size = ActionButton.ICON_SIZE;
			GuiDraw.sprite(graphics, SpecificSlots.id("icon/pin"), ProfilePanel.WIDTH - 7 - size, (17 - size) / 2 + 1, size, size);
		}
		double cardMouseX = (mouseX - transform.x()) / transform.scale() + ProfilePanel.WIDTH / 2.0;
		double cardMouseY = (mouseY - transform.y()) / transform.scale() + ProfilePanel.HEIGHT / 2.0;
		List<Component> tooltip = this.extractBadges(graphics, profile, transform.fade(), cardMouseX, cardMouseY);
		if (transform.dim() > 0.01F) {
			graphics.fill(1, 1, ProfilePanel.WIDTH - 1, ProfilePanel.HEIGHT - 1, Argb.color(Math.round(transform.dim() * 255.0F), 0, 0, 0));
		}

		GuiDraw.pop(graphics);

		if (interactive && tooltip.isEmpty() && this.manager.size() > 1 && this.isInsideHeader(transform, mouseX, mouseY)) {
			tooltip = List.of(SpecificSlots.text("screen.profiles.move.tooltip").withStyle(ChatFormatting.GRAY));
		}
		if (interactive && !tooltip.isEmpty()) {
			GuiDraw.tooltip(graphics, this.font, tooltip, mouseX, mouseY);
		}
		if (hovered >= 0) {
			Item item = profile.getItem(hovered);
			if (item != null) {
				GuiDraw.itemTooltip(graphics, this.font, ProfilePanel.getStack(item), mouseX, mouseY);
			}
		}
	}

	private CardTransform getLiftedTransform() {
		CardTransform slot = this.getTransform(this.manager.indexOf(this.lifted) - this.position);
		int raise = 6;
		float scale = this.getLiftedScale();
		return new CardTransform(Mth.lerp(this.lift, slot.x(), this.getLiftedX()), Mth.lerp(this.lift, slot.y(), (float) this.heldY - this.grabY * scale - raise), Mth.lerp(this.lift, slot.scale(), scale), Mth.lerp(this.lift, slot.dim(), 0.0F), slot.fade() * (1.0F - this.lift));
	}

	private float getLiftedScale() {
		return this.stops.get(0).scale() * 0.85F;
	}

	private float getLiftedX() {
		return (float) this.heldX - this.grabX * this.getLiftedScale();
	}

	private void tryLift() {
		long holdTime = 300L;
		if (!this.pressed || this.dragging || this.holding || this.manager.size() < 2 || Util.getMillis() - this.pressTime < holdTime) {
			return;
		}
		CardTransform transform = this.getTransform(this.pressedCard - this.position);
		this.lifted     = this.manager.getProfiles().get(this.pressedCard);
		this.liftedFrom = this.pressedCard;
		this.holding    = true;
		this.lift       = 0.0F;
		this.grabX      = (float) (this.pressX - transform.x()) / transform.scale();
		this.grabY      = (float) (this.pressY - transform.y()) / transform.scale();
		this.selected   = this.pressedCard;
		this.shifts.clear();
		this.updateButtons();
	}

	private void updateLifted(float delta) {
		this.shifts.replaceAll((profile, shift) -> shift * (float) Math.exp(-delta * 14.0F));
		if (this.lifted == null) {
			return;
		}
		float target = this.holding ? 1.0F : 0.0F;
		this.lift += (target - this.lift) * (1.0F - (float) Math.exp(-delta * 14.0F));
		if (!this.holding) {
			if (this.lift < 0.01F) {
				this.lifted = null;
			}
			return;
		}

		float x = this.getLiftedX();
		float edge = this.width * 0.15F;
		float cardsPerSecond = 3.0F;
		if (x < edge) {
			this.position -= delta * cardsPerSecond * Math.min(1.0F, (edge - x) / edge);
		} else if (x > this.width - edge) {
			this.position += delta * cardsPerSecond * Math.min(1.0F, (x - this.width + edge) / edge);
		}
		this.position = Mth.clamp(this.position, 0.0F, this.manager.size() - 1.0F);

		while (this.selected < this.manager.size() - 1 && x > this.getBorder(this.selected)) {
			this.moveLifted(1);
		}
		while (this.selected > 0 && x < this.getBorder(this.selected - 1)) {
			this.moveLifted(-1);
		}
	}

	private float getBorder(int index) {
		return (this.getTransform(index - this.position).x() + this.getTransform(index + 1 - this.position).x()) / 2.0F;
	}

	private void moveLifted(int direction) {
		Profile neighbour = this.manager.getProfiles().get(this.selected + direction);
		this.shifts.merge(neighbour, (float) direction, Float::sum);
		this.selected += direction;
		this.manager.move(this.lifted, this.selected);
		this.updateButtons();
	}

	private void drop() {
		if (!this.holding) {
			return;
		}
		this.holding = false;
		this.pressed = false;
		if (this.selected != this.liftedFrom) {
			this.manager.saveState();
		}
	}

	private void cancelMove() {
		while (this.selected != this.liftedFrom) {
			this.moveLifted(this.selected < this.liftedFrom ? 1 : -1);
		}
		this.drop();
	}

	private boolean isInsideHeader(CardTransform transform, double mouseX, double mouseY) {
		int headerHeight = 17;
		return this.isInsideCard(transform, mouseX, mouseY) && (mouseY - transform.y()) / transform.scale() + ProfilePanel.HEIGHT / 2.0 < headerHeight;
	}

	private List<CardEntry> getVisibleCards() {
		List<CardEntry> entries = new ArrayList<>();
		int reach = this.stops.size() - 1;
		int from = Math.max(0, (int) Math.ceil(this.position - reach));
		int to = Math.min(this.manager.size() - 1, (int) Math.floor(this.position + reach));
		for (int index = from; index <= to; index++) {
			entries.add(new CardEntry(index, index - this.position));
		}
		return entries;
	}

	private List<Badge> getBadges(Profile profile) {
		List<Badge> badges = new ArrayList<>();
		if (this.minecraft.level != null && this.manager.isActive(profile)) {
			badges.add(new Badge("done", SpecificSlots.text("screen.profiles.badge.active"), 0xFF8CE67A, List.of()));
		}
		if (this.manager.isDefault(profile)) {
			badges.add(new Badge("default", SpecificSlots.text("screen.profiles.badge.default"), 0xFFFFD75E, List.of()));
		}
		List<ServerInfo> bindings = this.manager.getServerBindings(profile);
		if (this.manager.isBoundToServer(profile)) {
			badges.add(new Badge("server", SpecificSlots.text("screen.profiles.badge." + ServerInfo.getPlace(this.manager.getServer())), 0xFF8FD8EC, getBindingsTooltip(bindings)));
		} else if (!bindings.isEmpty()) {
			badges.add(new Badge("server", SpecificSlots.text("screen.profiles.badge.bindings"), 0xFFB8B8B8, getBindingsTooltip(bindings)));
		}
		return badges;
	}

	private static List<Component> getBindingsTooltip(List<ServerInfo> bindings) {
		int limit = 10;
		List<Component> lines = new ArrayList<>();
		lines.add(SpecificSlots.text("screen.profiles.bindings.title"));
		for (ServerInfo binding : bindings.subList(0, Math.min(limit, bindings.size()))) {
			Component name = Component.literal(binding.displayName()).withStyle(ChatFormatting.AQUA);
			lines.add(SpecificSlots.text("screen.profiles.bindings." + ServerInfo.getPlace(binding), name).withStyle(ChatFormatting.GRAY));
		}
		if (bindings.size() > limit) {
			lines.add(SpecificSlots.text("screen.profiles.bindings.more", bindings.size() - limit).withStyle(ChatFormatting.GRAY));
		}
		return lines;
	}

	private List<Component> extractBadges(GuiGraphicsExtractor graphics, Profile profile, float fade, double mouseX, double mouseY) {
		if (fade <= 0.05F) {
			return List.of();
		}
		List<Badge> badges = this.getBadges(profile);
		if (badges.isEmpty()) {
			return List.of();
		}
		List<Component> tooltip = List.of();
		int alpha = Math.round(fade * 255.0F);
		int size = ActionButton.ICON_SIZE;
		int textHeight = 8;
		int iconGap = 4;
		int spacing = 10;
		int iconY = -3 - size;
		int textY = iconY + (size - textHeight) / 2;
		int total = -spacing;
		for (Badge badge : badges) {
			total += size + iconGap + this.font.width(badge.text()) - 1 + spacing;
		}
		int x = (ProfilePanel.WIDTH - total) / 2;
		for (Badge badge : badges) {
			int width = size + iconGap + this.font.width(badge.text()) - 1;
			if (mouseX >= x && mouseX < x + width && mouseY >= iconY && mouseY < iconY + size) {
				tooltip = badge.tooltip();
			}
			GuiDraw.sprite(graphics, SpecificSlots.id("icon/" + badge.icon()), x, iconY, size, size, Argb.color(alpha, 0xFFFFFF));
			graphics.text(this.font, badge.text(), x + size + iconGap, textY, Argb.color(alpha, badge.color()), true);
			x += width + spacing;
		}
		return tooltip;
	}

	private void extractEmptyCard(GuiGraphicsExtractor graphics) {
		graphics.centeredText(this.font, SpecificSlots.text("screen.profiles.empty"), this.centerX, this.centerY - this.font.lineHeight / 2, 0xFFFFFFFF);
	}

	private void extractDots(GuiGraphicsExtractor graphics) {
		int count = this.manager.size();
		if (count <= 1) {
			return;
		}
		int current = Mth.clamp(Math.round(this.position), 0, count - 1);
		if (count > 12) {
			Component text = Component.literal("%d / %d".formatted(current + 1, count));
			graphics.centeredText(this.font, text, this.centerX, this.dotsY - 4, 0xFFFFFFFF);
			return;
		}
		int size = 4;
		int gap = 4;
		int x = this.centerX - this.getDotsWidth() / 2;
		for (int i = 0; i < count; i++) {
			graphics.fill(x, this.dotsY - size / 2, x + size, this.dotsY + size / 2, i == current ? 0xFFFFFFFF : 0x80FFFFFF);
			x += size + gap;
		}
	}

	private int getDotsWidth() {
		int count = this.manager.size();
		if (count > 12) {
			return 50;
		}
		return Math.max(0, count * 8 - 4);
	}

	private CardTransform getTransform(float offset) {
		float distance = Math.abs(offset);
		int index = Math.min((int) distance, this.stops.size() - 2);
		float t = Math.min(1.0F, distance - index);
		CardStop from = this.stops.get(index);
		CardStop to = this.stops.get(index + 1);
		float eased = index == 0 ? t * t * (3.0F - 2.0F * t) : t;
		float x = this.centerX + Math.signum(offset) * Mth.lerp(t, from.x(), to.x());
		float fade = 1.0F - Math.min(1.0F, distance * 2.0F);
		return new CardTransform(x, this.centerY, Mth.lerp(eased, from.scale(), to.scale()), Mth.lerp(eased, from.dim(), to.dim()), fade);
	}

	private int getHoveredSlot(CardTransform transform, double mouseX, double mouseY) {
		double relativeX = (mouseX - transform.x()) / transform.scale() + ProfilePanel.WIDTH / 2.0;
		double relativeY = (mouseY - transform.y()) / transform.scale() + ProfilePanel.HEIGHT / 2.0;
		return ProfilePanel.indexAt(relativeX, relativeY);
	}

	private boolean isInsideCard(CardTransform transform, double mouseX, double mouseY) {
		double relativeX = (mouseX - transform.x()) / transform.scale() + ProfilePanel.WIDTH / 2.0;
		double relativeY = (mouseY - transform.y()) / transform.scale() + ProfilePanel.HEIGHT / 2.0;
		return relativeX >= 0 && relativeY >= 0 && relativeX < ProfilePanel.WIDTH && relativeY < ProfilePanel.HEIGHT;
	}

	private int getCardAt(double mouseX, double mouseY) {
		int best = -1;
		float bestOffset = Float.MAX_VALUE;
		for (CardEntry entry : this.getVisibleCards()) {
			if (Math.abs(entry.offset()) < bestOffset && this.isInsideCard(this.getTransform(entry.offset()), mouseX, mouseY)) {
				best       = entry.index();
				bestOffset = Math.abs(entry.offset());
			}
		}
		return best;
	}

	private void updateAnimation() {
		long now = Util.getMillis();
		float delta = this.lastFrame < 0L ? 0.0F : Math.min(0.1F, (now - this.lastFrame) / 1000.0F);
		this.lastFrame = now;
		this.tryLift();
		this.updateLifted(delta);
		if (this.dragging || this.holding) {
			return;
		}
		float difference = this.selected - this.position;
		if (Math.abs(difference) < 0.001F) {
			this.position = this.selected;
			return;
		}
		this.position += difference * (1.0F - (float) Math.exp(-delta * 10.0F));
	}

	private void navigate(int direction) {
		this.navigateTo(this.selected + direction);
	}

	private void navigateTo(int index) {
		int count = this.manager.size();
		if (count == 0) {
			return;
		}
		this.selected = Mth.clamp(index, 0, count - 1);
		this.updateButtons();
	}

	@Nullable
	private Profile getSelectedProfile() {
		List<Profile> profiles = this.manager.getProfiles();
		if (profiles.isEmpty()) {
			return null;
		}
		return profiles.get(Mth.clamp(this.selected, 0, profiles.size() - 1));
	}

	private void slideTo(int index) {
		this.selected = index;
		this.position = Math.max(0, index - 1);
		this.updateButtons();
	}

	private void selectAndClose() {
		Profile profile = this.getSelectedProfile();
		if (profile != null && this.minecraft.level != null) {
			this.manager.selectTemporarily(profile);
		}
		this.onClose();
	}

	private void makeDefault() {
		Profile profile = this.getSelectedProfile();
		if (profile != null) {
			this.manager.setDefault(profile);
			this.updateButtons();
		}
	}

	private void toggleServer() {
		Profile profile = this.getSelectedProfile();
		if (profile == null || this.manager.getServer() == null) {
			return;
		}
		this.manager.bindToServer(this.manager.isBoundToServer(profile) ? null : profile);
		this.updateButtons();
	}

	private void cycleStyle(int direction) {
		Profile profile = this.getSelectedProfile();
		if (profile != null && profile.getStyle() != null) {
			ShadowStyle style = profile.getStyle().cycle(direction);
			if (style.getMode() != profile.getStyle().getMode()) {
				profile.setOpacity(null);
			}
			profile.setStyle(style);
			this.manager.save(profile);
		} else {
			SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();
			SpecificSlotsShadowsConfig shadows = config.getShadowsConfig();
			shadows.setShadowStyle(shadows.getShadowStyle().cycle(direction));
			config.saveAsync();
		}
		this.previewShadows = true;
		this.updateButtons();
	}

	private void changeOpacity(float opacity) {
		Profile profile = this.getSelectedProfile();
		if (profile != null && profile.getStyle() != null) {
			profile.setOpacity(opacity);
		} else {
			SpecificSlotsShadowsConfig shadows = SpecificSlotsConfig.getInstance().getShadowsConfig();
			shadows.setOpacity(shadows.getShadowStyle(), opacity);
		}
		this.previewShadows = true;
		this.updateButtons();
	}

	private void resetOpacity() {
		this.changeOpacity(getDefaultOpacity(ShadowLook.of(this.getSelectedProfile()).style()));
		this.saveOpacity();
	}

	private static float getDefaultOpacity(ShadowStyle style) {
		return SpecificSlotsShadowsConfig.getNewInstance().get().getOpacity(style);
	}

	private void saveOpacity() {
		Profile profile = this.getSelectedProfile();
		if (profile != null && profile.getStyle() != null) {
			this.manager.save(profile);
		} else {
			SpecificSlotsConfig.getInstance().saveAsync();
		}
	}

	private void togglePin() {
		Profile profile = this.getSelectedProfile();
		if (profile == null) {
			return;
		}
		ShadowLook look = profile.getStyle() == null ? ShadowLook.of(profile) : null;
		profile.setStyle(look == null ? null : look.style());
		profile.setOpacity(look == null ? null : look.opacity());
		this.manager.save(profile);
		this.previewShadows = true;
		this.updateButtons();
	}

	private void editSelected() {
		Profile profile = this.getSelectedProfile();
		if (profile != null) {
			ScreenUtils.set(new ProfileEditorScreen(this, profile));
		}
	}

	private void createProfile() {
		Profile current = this.getSelectedProfile();
		int index = this.manager.size() == 0 ? 0 : this.selected + 1;
		Profile profile = this.manager.create(this.manager.nextProfileName(), index);
		this.selected = index;
		this.position = index;
		ScreenUtils.set(new ProfileEditorScreen(this, profile, true, current));
	}

	private void duplicateSelected() {
		Profile profile = this.getSelectedProfile();
		if (profile == null) {
			return;
		}
		Profile copy = this.manager.duplicate(profile, SpecificSlots.text("profile.copy_name", profile.getName()).getString());
		this.slideTo(this.manager.indexOf(copy));
	}

	private void deleteSelected(boolean instantly) {
		Profile profile = this.getSelectedProfile();
		if (profile == null) {
			return;
		}
		if (instantly) {
			this.manager.delete(profile);
			this.rebuildWidgets();
			return;
		}
		Component title = SpecificSlots.text("screen.profiles.delete.title");
		Component message = SpecificSlots.text("screen.profiles.delete.message", Component.literal(profile.getName()).withStyle(ChatFormatting.YELLOW));
		ScreenUtils.set(new ConfirmScreen(confirmed -> {
			if (confirmed) {
				this.manager.delete(profile);
			}
			ScreenUtils.set(this);
		}, title, message));
	}

	private void exportSelected() {
		Profile profile = this.getSelectedProfile();
		if (profile == null) {
			return;
		}
		ProfileClipboard.copy(profile);
		MossyToasts.show(SpecificSlots.text("toast.exported.title"), Component.literal(profile.getName()));
	}

	private void importProfile() {
		Profile profile = ProfileClipboard.paste();
		if (profile == null) {
			MossyToasts.show(SpecificSlots.text("toast.import_failed.title"), SpecificSlots.text("toast.import_failed.message"));
			return;
		}
		int index = this.manager.size() == 0 ? 0 : this.selected + 1;
		this.manager.insert(profile, index);
		this.slideTo(index);
		MossyToasts.show(SpecificSlots.text("toast.imported.title"), Component.literal(profile.getName()));
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
	//?} else {
	/*public boolean mouseClicked(double mouseX, double mouseY, int button) {
		long now = Util.getMillis();
		boolean doubleClick = now - this.lastClickTime < 250L;
		this.lastClickTime = now;
		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
	*///?}
		if (this.manager.size() == 0 || button != InputConstants.MOUSE_BUTTON_LEFT) {
			return false;
		}
		int card = this.getCardAt(mouseX, mouseY);
		if (card < 0) {
			return false;
		}
		if (card == this.selected && doubleClick) {
			this.editSelected();
			return true;
		}
		this.pressed       = true;
		this.dragging      = false;
		this.pressedCard   = card;
		this.pressX        = mouseX;
		this.pressY        = mouseY;
		this.pressTime     = Util.getMillis();
		this.heldX         = mouseX;
		this.heldY         = mouseY;
		this.lifted        = null;
		this.pressPosition = this.position;
		this.lastDragX     = mouseX;
		this.lastDragTime  = Util.getMillis();
		this.velocity      = 0.0F;
		return true;
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		double mouseX = event.x();
		double mouseY = event.y();
		if (!this.pressed) {
			return super.mouseDragged(event, dx, dy);
		}
	//?} else {
	/*public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
		if (!this.pressed) {
			return super.mouseDragged(mouseX, mouseY, button, dx, dy);
		}
	*///?}
		this.heldX = mouseX;
		this.heldY = mouseY;
		if (this.holding) {
			return true;
		}
		double moved = mouseX - this.pressX;
		if (!this.dragging && Math.abs(moved) > 3.0) {
			this.dragging = true;
		}
		if (this.dragging) {
			int count = this.manager.size();
			float spacing = this.stops.get(1).x();
			float raw = this.pressPosition - (float) (moved / spacing);
			this.position = rubberBand(raw, count - 1.0F);
			long now = Util.getMillis();
			float seconds = Math.max(1L, now - this.lastDragTime) / 1000.0F;
			float instant = (float) (-(mouseX - this.lastDragX) / spacing / seconds);
			this.velocity     = this.velocity * 0.6F + instant * 0.4F;
			this.lastDragX    = mouseX;
			this.lastDragTime = now;
		}
		return true;
	}

	private static float rubberBand(float value, float max) {
		if (value < 0.0F) {
			return Math.max(-0.35F, value * 0.35F);
		}
		if (value > max) {
			return Math.min(max + 0.35F, max + (value - max) * 0.35F);
		}
		return value;
	}

	@Override
	//? if >=1.21.9 {
	public boolean mouseReleased(MouseButtonEvent event) {
		if (!this.pressed || event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
			return super.mouseReleased(event);
		}
	//?} else {
	/*public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (!this.pressed || button != InputConstants.MOUSE_BUTTON_LEFT) {
			return super.mouseReleased(mouseX, mouseY, button);
		}
	*///?}
		if (this.holding) {
			this.drop();
			return true;
		}
		this.pressed = false;
		if (!this.dragging) {
			if (this.pressedCard != this.selected) {
				this.navigateTo(this.pressedCard);
			}
			return true;
		}
		this.dragging = false;
		if (Util.getMillis() - this.lastDragTime > 90L) {
			this.velocity = 0.0F;
		}
		int start = Math.round(this.pressPosition);
		float delta = this.position - this.pressPosition;
		int target = Math.round(this.position);
		if (target == start) {
			boolean flick = Math.abs(this.velocity) > 2.5F && Math.signum(this.velocity) == Math.signum(delta) && Math.abs(delta) > 0.03F;
			if (Math.abs(delta) > 0.18F || flick) {
				target = start + (int) Math.signum(delta);
			}
		}
		this.navigateTo(target);
		return true;
	}

	@Override
	//? if >=1.20.2 {
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
	//?} else {
	/*public boolean mouseScrolled(double x, double y, double scrollY) {
	*///?}
		if (scrollY != 0.0 && !this.pressed) {
			this.navigate(scrollY > 0 ? -1 : 1);
			return true;
		}
		return super.mouseScrolled(x, y, /*? if >=1.20.2 {*/scrollX, /*?}*/scrollY);
	}

	@Override
	//? if >=1.21.9 {
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		boolean left = event.isLeft();
		boolean right = event.isRight();
		boolean control = event.hasControlDown();
		boolean copy = event.isCopy();
		boolean paste = event.isPaste();
	//?} else {
	/*public boolean keyPressed(int key, int scanCode, int modifiers) {
		boolean left = key == InputConstants.KEY_LEFT;
		boolean right = key == InputConstants.KEY_RIGHT;
		boolean control = Screen.hasControlDown();
		boolean copy = Screen.isCopy(key);
		boolean paste = Screen.isPaste(key);
	*///?}
		if (this.holding) {
			if (key == InputConstants.KEY_ESCAPE) {
				this.cancelMove();
			}
			return true;
		}
		if (left || key == InputConstants.KEY_A) {
			this.navigate(-1);
			return true;
		}
		if (right || key == InputConstants.KEY_D) {
			this.navigate(1);
			return true;
		}
		if (key == InputConstants.KEY_E) {
			this.editSelected();
			return true;
		}
		if (key == InputConstants.KEY_DELETE) {
			this.deleteSelected(control);
			return true;
		}
		if (copy) {
			this.exportSelected();
			return true;
		}
		if (paste) {
			this.importProfile();
			return true;
		}
		return super.keyPressed(/*? if >=1.21.9 {*/event/*?} else {*//*key, scanCode, modifiers*//*?}*/);
	}

	@Override
	public void removed() {
		this.drop();
		super.removed();
	}

	@Override
	public void onClose() {
		ScreenUtils.set(this.parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private record CardStop(float x, float scale, float dim) {

	}

	private record CardEntry(int index, float offset) {

	}

	private record CardTransform(float x, float y, float scale, float dim, float fade) {

	}

	private record Badge(String icon, Component text, int color, List<Component> tooltip) {

	}
}
