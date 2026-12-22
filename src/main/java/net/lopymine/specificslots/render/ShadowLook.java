package net.lopymine.specificslots.render;

import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.SpecificSlotsShadowsConfig;
import net.lopymine.specificslots.profile.Profile;
import org.jetbrains.annotations.Nullable;

public record ShadowLook(ShadowStyle style, float opacity) {

	public static ShadowLook of(@Nullable Profile profile) {
		SpecificSlotsShadowsConfig config = SpecificSlotsConfig.getInstance().getShadowsConfig();
		if (profile == null || profile.getStyle() == null) {
			return of(config.getShadowStyle());
		}
		ShadowStyle style = profile.getStyle();
		return profile.getOpacity() == null ? of(style) : new ShadowLook(style, profile.getOpacity());
	}

	public static ShadowLook of(ShadowStyle style) {
		return new ShadowLook(style, SpecificSlotsConfig.getInstance().getShadowsConfig().getOpacity(style));
	}
}
