package net.lopymine.specificslots.shadow;

import java.util.Arrays;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.SpecificSlotsShadowsConfig;
import net.minecraft.util.Mth;

public record ShadowSettings(float transparent, float light, float medium, ShadowSplitMode splitMode, boolean smoothBlocks, float outlineDetail) {

	public static ShadowSettings fromConfig() {
		SpecificSlotsShadowsConfig config = SpecificSlotsConfig.getInstance().getShadowsConfig();
		float[] thresholds = {
				Mth.clamp(config.getTransparentThreshold(), 0.0F, 1.0F),
				Mth.clamp(config.getLightThreshold(), 0.0F, 1.0F),
				Mth.clamp(config.getMediumThreshold(), 0.0F, 1.0F)
		};
		Arrays.sort(thresholds);
		return new ShadowSettings(thresholds[0], thresholds[1], thresholds[2], config.getSplitMode(), config.isSmoothBlocks(), Mth.clamp(config.getOutlineConfig().getDetail(), 0.0F, 1.0F));
	}

	public int levelOf(float position) {
		if (position < this.transparent) {
			return 0;
		}
		if (position < this.light) {
			return ShadowGenerator.LIGHT;
		}
		if (position < this.medium) {
			return ShadowGenerator.MEDIUM;
		}
		return ShadowGenerator.DARK;
	}
}
