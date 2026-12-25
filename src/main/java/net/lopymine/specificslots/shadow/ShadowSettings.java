package net.lopymine.specificslots.shadow;

import java.util.List;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.*;
import net.minecraft.util.Mth;

public record ShadowSettings(List<Float> thresholds, List<Integer> shades, ShadowSplitMode splitMode, boolean smoothBlocks, float outlineDetail) {

	public static ShadowSettings fromConfig() {
		SpecificSlotsShadowsConfig config = SpecificSlotsConfig.getInstance().getShadowsConfig();
		SpecificSlotsPaletteConfig palette = config.getPaletteConfig();
		return new ShadowSettings(palette.getThresholds(), palette.getTextureShades(), config.getSplitMode(), config.isSmoothBlocks(), Mth.clamp(config.getOutlineConfig().getDetail(), 0.0F, 1.0F));
	}

	public int shadeOf(float position) {
		int index = 0;
		while (index < this.thresholds.size() && position >= this.thresholds.get(index)) {
			index++;
		}
		return this.shades.get(index);
	}
}
