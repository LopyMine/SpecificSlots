package net.lopymine.specificslots.yacl;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.gui.YACLScreen;
import java.awt.Color;
import java.util.*;
import java.util.function.*;
import lombok.experimental.ExtensionMethod;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.mossylib.yacl.api.*;
import net.lopymine.mossylib.yacl.extension.SimpleOptionExtension;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.*;
import net.lopymine.specificslots.gui.*;
import net.lopymine.specificslots.profile.ProfileManager;
import net.lopymine.specificslots.shadow.ShadowTextures;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@ExtensionMethod(SimpleOptionExtension.class)
public class YACLConfigurationScreen {

	private static final Function<Float, Component> PERCENT_FORMATTER = value -> Component.literal(Math.round(value * 100.0F) + "%");

	private YACLConfigurationScreen() {
		throw new IllegalStateException("Screen class");
	}

	public static Screen createScreen(Screen parent) {
		SpecificSlotsConfig defConfig = SpecificSlotsConfig.getNewInstance();
		SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();

		Screen screen = SimpleYACLScreen.startBuilder(SpecificSlots.MOD_ID, parent, config::saveAsync)
				.categories(getGeneralCategory(defConfig, config))
				.categories(getShadowsCategory(defConfig.getShadowsConfig(), config.getShadowsConfig()))
				.categories(getHighlightCategory(defConfig.getHighlightConfig(), config.getHighlightConfig()))
				.build();
		if (screen instanceof YACLScreen yaclScreen) {
			trackDependencies(new OptionDependencies(yaclScreen));
		}
		return screen;
	}

	private static void trackDependencies(OptionDependencies options) {
		ProfileManager manager = ProfileManager.getInstance();
		boolean onServer = manager.getServer() != null && !manager.getServer().world();
		options.when(() -> options.isEnabled("mod_enabled"),
						"switch_toasts_enabled", "sort_button_mode", "sort_button_only_when_needed", "reset_sort_button_position", "hotbar_first", "stack_items", "auto_sort_mode", "auto_sort_in_inventory", "auto_sort_on_server",
						"shadow_mode", "show_under_wrong_items", "hotbar_shadows_enabled", "container_shadows_enabled", "reserved_slot_tooltip_enabled",
						"palette_mode", "shadow_color", "shadow_opacity", "split_mode", "smooth_blocks", "shadow_resolution", "tune_shadows", "regenerate_shadows",
						"outline_color", "outline_opacity", "outline_detail", "tune_outlines", "ghost_style", "ghost_opacity",
						"highlight_enabled", "highlight_style", "highlight_color", "highlight_opacity", "expected_item_tooltip_enabled", "expected_item_text")
				.when(() -> !options.is("sort_button_mode", SortButtonMode.DISABLED), "sort_button_only_when_needed", "reset_sort_button_position")
				.when(() -> !options.is("auto_sort_mode", AutoSortMode.DISABLED), "auto_sort_in_inventory", "auto_sort_on_server")
				.when(() -> onServer, "auto_sort_on_server")
				.when(() -> isStyleUsed(options, ShadowMode.GENERATED), "palette_mode", "shadow_color", "split_mode", "smooth_blocks", "tune_shadows")
				.when(() -> isStyleUsed(options, ShadowMode.OUTLINE), "outline_color", "outline_detail", "tune_outlines")
				.when(() -> isStyleUsed(options, ShadowMode.GENERATED) || isStyleUsed(options, ShadowMode.OUTLINE), "shadow_resolution", "regenerate_shadows")
				.when(() -> options.is("palette_mode", PaletteMode.GRADIENT), "shadow_color")
				.when(() -> options.is("shadow_mode", ShadowMode.GENERATED), "shadow_opacity")
				.when(() -> options.is("shadow_mode", ShadowMode.OUTLINE), "outline_opacity")
				.when(() -> options.is("shadow_mode", ShadowMode.GHOST), "ghost_style", "ghost_opacity")
				.when(() -> options.isEnabled("highlight_enabled"), "highlight_style", "highlight_color", "highlight_opacity")
				.when(() -> options.isEnabled("expected_item_tooltip_enabled"), "expected_item_text")
				.track();
	}

	private static boolean isStyleUsed(OptionDependencies options, ShadowMode mode) {
		return options.is("shadow_mode", mode) || ProfileManager.getInstance().getProfiles().stream().anyMatch(profile -> profile.getStyle() != null && profile.getStyle().getMode() == mode);
	}

	private static SimpleCategory getGeneralCategory(SpecificSlotsConfig defConfig, SpecificSlotsConfig config) {
		return SimpleCategory.startBuilder("general")
				.groups(getMainGroup(defConfig.getMainConfig(), config.getMainConfig()))
				.groups(getSortingGroup(defConfig.getSortingConfig(), config.getSortingConfig()));
	}

	private static SimpleGroup getMainGroup(SpecificSlotsMainConfig defConfig, SpecificSlotsMainConfig config) {
		return SimpleGroup.startBuilder("main").options(
				SimpleOption.<Boolean>startBuilder("mod_enabled")
						.withBinding(defConfig.isModEnabled(), config::isModEnabled, config::setModEnabled, false)
						.withController()
						.withDescription(SimpleContent.NONE),
				SimpleOption.<Boolean>startBuilder("switch_toasts_enabled")
						.withBinding(defConfig.isSwitchToastsEnabled(), config::isSwitchToastsEnabled, config::setSwitchToastsEnabled, false)
						.withController()
						.withDescription(SimpleContent.NONE)
		).options(
				SimpleOption.startButtonBuilder("open_profiles", (screen, option) -> ScreenUtils.set(new ProfileCarouselScreen(screen)))
						.withDescription(SimpleContent.NONE)
						.build(SpecificSlots.MOD_ID)
		);
	}

	private static SimpleGroup getSortingGroup(SpecificSlotsSortingConfig defConfig, SpecificSlotsSortingConfig config) {
		ProfileManager manager = ProfileManager.getInstance();
		return SimpleGroup.startBuilder("sorting").options(
				SimpleOption.<SortButtonMode>startBuilder("sort_button_mode")
						.withBinding(defConfig.getSortButtonMode(), config::getSortButtonMode, config::setSortButtonMode, false)
						.withController(SortButtonMode.class)
						.withDescription(SimpleContent.NONE),
				SimpleOption.<Boolean>startBuilder("sort_button_only_when_needed")
						.withBinding(defConfig.isSortButtonOnlyWhenNeeded(), config::isSortButtonOnlyWhenNeeded, config::setSortButtonOnlyWhenNeeded, false)
						.withController()
						.withDescription(SimpleContent.NONE),
				SimpleOption.<Boolean>startBuilder("hotbar_first")
						.withBinding(defConfig.isHotbarFirst(), config::isHotbarFirst, config::setHotbarFirst, false)
						.withController()
						.withDescription(SimpleContent.NONE),
				SimpleOption.<Boolean>startBuilder("stack_items")
						.withBinding(defConfig.isStackItems(), config::isStackItems, config::setStackItems, false)
						.withController()
						.withDescription(SimpleContent.NONE),
				SimpleOption.<AutoSortMode>startBuilder("auto_sort_mode")
						.withBinding(defConfig.getAutoSortMode(), config::getAutoSortMode, config::setAutoSortMode, false)
						.withController(AutoSortMode.class)
						.withDescription(SimpleContent.NONE),
				SimpleOption.<Boolean>startBuilder("auto_sort_in_inventory")
						.withBinding(defConfig.isAutoSortInInventory(), config::isAutoSortInInventory, config::setAutoSortInInventory, false)
						.withController()
						.withDescription(SimpleContent.NONE),
				SimpleOption.<Boolean>startBuilder("auto_sort_on_server")
						.withBinding(false, manager::isAutoSortAllowed, manager::setAutoSortAllowed, false)
						.withController()
						.withDescription(SimpleContent.NONE)
		).options(
				SimpleOption.startButtonBuilder("reset_sort_button_position", (screen, option) -> {
					config.setSortButtonPosition(SortButtonPosition.DEFAULT);
					SpecificSlotsConfig.getInstance().saveAsync();
				})
						.withDescription(SimpleContent.NONE)
						.build(SpecificSlots.MOD_ID)
		);
	}

	private static SimpleCategory getShadowsCategory(SpecificSlotsShadowsConfig defConfig, SpecificSlotsShadowsConfig config) {
		return SimpleCategory.startBuilder("shadows")
				.groups(SimpleGroup.startBuilder("shadows").options(
						SimpleOption.<ShadowMode>startBuilder("shadow_mode")
								.withBinding(defConfig.getShadowMode(), config::getShadowMode, config::setShadowMode, false)
								.withController(ShadowMode.class)
								.withDescription(SimpleContent.NONE),
						SimpleOption.<Boolean>startBuilder("show_under_wrong_items")
								.withBinding(defConfig.isShowUnderWrongItems(), config::isShowUnderWrongItems, config::setShowUnderWrongItems, false)
								.withController()
								.withDescription(SimpleContent.NONE),
						SimpleOption.<Boolean>startBuilder("hotbar_shadows_enabled")
								.withBinding(defConfig.isHotbarShadowsEnabled(), config::isHotbarShadowsEnabled, config::setHotbarShadowsEnabled, false)
								.withController()
								.withDescription(SimpleContent.NONE),
						SimpleOption.<Boolean>startBuilder("container_shadows_enabled")
								.withBinding(defConfig.isContainerShadowsEnabled(), config::isContainerShadowsEnabled, config::setContainerShadowsEnabled, false)
								.withController()
								.withDescription(SimpleContent.NONE),
						SimpleOption.<Boolean>startBuilder("reserved_slot_tooltip_enabled")
								.withBinding(defConfig.isReservedSlotTooltipEnabled(), config::isReservedSlotTooltipEnabled, config::setReservedSlotTooltipEnabled, false)
								.withController()
								.withDescription(SimpleContent.NONE)
				))
				.groups(SimpleGroup.startBuilder("generated").options(
						SimpleOption.<PaletteMode>startBuilder("palette_mode")
								.withBinding(defConfig.getPaletteConfig().getMode(), config.getPaletteConfig()::getMode, config.getPaletteConfig()::setMode, false)
								.withController(PaletteMode.class)
								.withDescription(SimpleContent.NONE),
						colorOption("shadow_color", defConfig.getPaletteConfig().getColor(), config.getPaletteConfig()::getColor, config.getPaletteConfig()::setColor),
						SimpleOption.<Float>startBuilder("shadow_opacity")
								.withBinding(defConfig.getShadowOpacity(), config::getShadowOpacity, config::setShadowOpacity, false)
								.withController(0.0F, 1.0F, 0.01F, true, PERCENT_FORMATTER)
								.withDescription(SimpleContent.NONE),
						SimpleOption.<ShadowSplitMode>startBuilder("split_mode")
								.withBinding(defConfig.getSplitMode(), config::getSplitMode, config::setSplitMode, false)
								.withController(ShadowSplitMode.class)
								.withDescription(SimpleContent.NONE),
						SimpleOption.<Boolean>startBuilder("smooth_blocks")
								.withBinding(defConfig.isSmoothBlocks(), config::isSmoothBlocks, config::setSmoothBlocks, false)
								.withController()
								.withDescription(SimpleContent.NONE),
						SimpleOption.<ShadowResolution>startBuilder("shadow_resolution")
								.withBinding(defConfig.getShadowResolution(), config::getShadowResolution, config::setShadowResolution, false)
								.withController(ShadowResolution.class)
								.withDescription(SimpleContent.NONE)
				).options(
						SimpleOption.startButtonBuilder("tune_shadows", (screen, option) -> openTuningScreen(screen, ShadowStyle.GENERATED))
								.withDescription(SimpleContent.NONE)
								.build(SpecificSlots.MOD_ID),
						SimpleOption.startButtonBuilder("regenerate_shadows", (screen, option) -> ShadowTextures.getInstance().invalidate())
								.withDescription(SimpleContent.NONE)
								.build(SpecificSlots.MOD_ID)
				))
				.groups(SimpleGroup.startBuilder("outline").options(
						colorOption("outline_color", defConfig.getOutlineConfig().getColor(), config.getOutlineConfig()::getColor, config.getOutlineConfig()::setColor),
						SimpleOption.<Float>startBuilder("outline_opacity")
								.withBinding(defConfig.getOutlineConfig().getOpacity(), config.getOutlineConfig()::getOpacity, config.getOutlineConfig()::setOpacity, false)
								.withController(0.0F, 1.0F, 0.01F, true, PERCENT_FORMATTER)
								.withDescription(SimpleContent.NONE),
						SimpleOption.<Float>startBuilder("outline_detail")
								.withBinding(defConfig.getOutlineConfig().getDetail(), config.getOutlineConfig()::getDetail, config.getOutlineConfig()::setDetail, false)
								.withController(0.0F, 1.0F, 0.05F, true, PERCENT_FORMATTER)
								.withDescription(SimpleContent.NONE)
				).options(
						SimpleOption.startButtonBuilder("tune_outlines", (screen, option) -> openTuningScreen(screen, ShadowStyle.OUTLINE))
								.withDescription(SimpleContent.NONE)
								.build(SpecificSlots.MOD_ID)
				))
				.groups(SimpleGroup.startBuilder("ghost").options(
						SimpleOption.<GhostStyle>startBuilder("ghost_style")
								.withBinding(defConfig.getGhostStyle(), config::getGhostStyle, config::setGhostStyle, false)
								.withController(GhostStyle.class)
								.withDescription(SimpleContent.NONE),
						SimpleOption.<Float>startBuilder("ghost_opacity")
								.withBinding(defConfig.getGhostOpacity(), config::getGhostOpacity, config::setGhostOpacity, false)
								.withController(0.0F, 1.0F, 0.01F, true, PERCENT_FORMATTER)
								.withDescription(SimpleContent.NONE)
				));
	}

	private static SimpleCategory getHighlightCategory(SpecificSlotsHighlightConfig defConfig, SpecificSlotsHighlightConfig config) {
		return SimpleCategory.startBuilder("highlight")
				.groups(SimpleGroup.startBuilder("highlight").options(
						SimpleOption.<Boolean>startBuilder("highlight_enabled")
								.withBinding(defConfig.isHighlightEnabled(), config::isHighlightEnabled, config::setHighlightEnabled, false)
								.withController()
								.withDescription(SimpleContent.NONE),
						SimpleOption.<HighlightStyle>startBuilder("highlight_style")
								.withBinding(defConfig.getHighlightStyle(), config::getHighlightStyle, config::setHighlightStyle, false)
								.withController(HighlightStyle.class)
								.withDescription(SimpleContent.NONE),
						colorOption("highlight_color", defConfig.getHighlightColor(), config::getHighlightColor, config::setHighlightColor),
						SimpleOption.<Float>startBuilder("highlight_opacity")
								.withBinding(defConfig.getHighlightOpacity(), config::getHighlightOpacity, config::setHighlightOpacity, false)
								.withController(0.0F, 1.0F, 0.01F, true, PERCENT_FORMATTER)
								.withDescription(SimpleContent.NONE),
						SimpleOption.<Boolean>startBuilder("expected_item_tooltip_enabled")
								.withBinding(defConfig.isExpectedItemTooltipEnabled(), config::isExpectedItemTooltipEnabled, config::setExpectedItemTooltipEnabled, false)
								.withController()
								.withDescription(SimpleContent.NONE),
						SimpleOption.<ExpectedItemText>startBuilder("expected_item_text")
								.withBinding(defConfig.getExpectedItemText(), config::getExpectedItemText, config::setExpectedItemText, false)
								.withController(ExpectedItemText.class)
								.withDescription(SimpleContent.NONE)
				));
	}

	private static void openTuningScreen(Screen screen, ShadowStyle style) {
		List<Option<?>> untouched = new ArrayList<>();
		if (screen instanceof YACLScreen yaclScreen) {
			for (ConfigCategory category : yaclScreen.config.categories()) {
				for (OptionGroup group : category.groups()) {
					for (Option<?> option : group.options()) {
						if (!option.changed()) {
							untouched.add(option);
						}
					}
				}
			}
		}
		ScreenUtils.set(new ShadowTuningScreen(screen, style, () -> untouched.forEach(Option::forgetPendingValue)));
	}

	private static SimpleOption.Builder<Color> colorOption(String id, int def, IntSupplier getter, IntConsumer setter) {
		return SimpleOption.<Color>startBuilder(id)
				.withBinding(new Color(def), () -> new Color(getter.getAsInt()), color -> setter.accept(color.getRGB() & 0xFFFFFF), false)
				.custom(builder -> builder.controller(ColorControllerBuilder::create))
				.withDescription(SimpleContent.NONE);
	}
}
