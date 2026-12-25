package net.lopymine.specificslots.config.sub;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import lombok.*;
import net.lopymine.mossylib.utils.CodecUtils;
import net.lopymine.specificslots.config.*;

import static net.lopymine.mossylib.utils.CodecUtils.option;

@Getter
@Setter
@AllArgsConstructor
public class SpecificSlotsShadowsConfig {

	public static final Codec<SpecificSlotsShadowsConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("shadow_mode", ShadowMode.GHOST, ShadowMode.CODEC, SpecificSlotsShadowsConfig::getShadowMode),
			option("shadow_opacity", 1.0F, Codec.FLOAT, SpecificSlotsShadowsConfig::getShadowOpacity),
			option("palette", SpecificSlotsPaletteConfig.getNewInstance(), SpecificSlotsPaletteConfig.CODEC, SpecificSlotsShadowsConfig::getPaletteConfig),
			option("split_mode", ShadowSplitMode.PIXELS, ShadowSplitMode.CODEC, SpecificSlotsShadowsConfig::getSplitMode),
			option("smooth_blocks", false, Codec.BOOL, SpecificSlotsShadowsConfig::isSmoothBlocks),
			option("shadow_resolution", ShadowResolution.SCREEN, ShadowResolution.CODEC, SpecificSlotsShadowsConfig::getShadowResolution),
			option("ghost_style", GhostStyle.BLACK_AND_WHITE, GhostStyle.CODEC, SpecificSlotsShadowsConfig::getGhostStyle),
			option("ghost_opacity", 0.5F, Codec.FLOAT, SpecificSlotsShadowsConfig::getGhostOpacity),
			option("show_under_wrong_items", false, Codec.BOOL, SpecificSlotsShadowsConfig::isShowUnderWrongItems),
			option("hotbar_shadows_enabled", true, Codec.BOOL, SpecificSlotsShadowsConfig::isHotbarShadowsEnabled),
			option("container_shadows_enabled", true, Codec.BOOL, SpecificSlotsShadowsConfig::isContainerShadowsEnabled),
			option("reserved_slot_tooltip_enabled", false, Codec.BOOL, SpecificSlotsShadowsConfig::isReservedSlotTooltipEnabled),
			option("outline", SpecificSlotsOutlineConfig.getNewInstance(), SpecificSlotsOutlineConfig.CODEC, SpecificSlotsShadowsConfig::getOutlineConfig)
	).apply(instance, SpecificSlotsShadowsConfig::new));

	private ShadowMode shadowMode;
	private float shadowOpacity;
	private SpecificSlotsPaletteConfig paletteConfig;
	private ShadowSplitMode splitMode;
	private boolean smoothBlocks;
	private ShadowResolution shadowResolution;
	private GhostStyle ghostStyle;
	private float ghostOpacity;
	private boolean showUnderWrongItems;
	private boolean hotbarShadowsEnabled;
	private boolean containerShadowsEnabled;
	private boolean reservedSlotTooltipEnabled;
	private SpecificSlotsOutlineConfig outlineConfig;

	public static Supplier<SpecificSlotsShadowsConfig> getNewInstance() {
		return () -> CodecUtils.parseNewInstanceHacky(CODEC);
	}

	public float getOpacity(ShadowStyle style) {
		return switch (style.getMode()) {
			case GENERATED -> this.shadowOpacity;
			case OUTLINE -> this.outlineConfig.getOpacity();
			case GHOST -> this.ghostOpacity;
		};
	}

	public void setOpacity(ShadowStyle style, float opacity) {
		switch (style.getMode()) {
			case GENERATED -> this.shadowOpacity = opacity;
			case OUTLINE -> this.outlineConfig.setOpacity(opacity);
			case GHOST -> this.ghostOpacity = opacity;
		}
	}

	public ShadowStyle getShadowStyle() {
		return ShadowStyle.of(this.shadowMode, this.ghostStyle);
	}

	public void setShadowStyle(ShadowStyle style) {
		this.shadowMode = style.getMode();
		if (style.getGhostStyle() != null) {
			this.ghostStyle = style.getGhostStyle();
		}
	}
}
