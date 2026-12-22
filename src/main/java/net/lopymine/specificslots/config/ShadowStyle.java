package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import lombok.Getter;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

@Getter
public enum ShadowStyle implements StringRepresentable {

	GENERATED(ShadowMode.GENERATED, null),
	OUTLINE(ShadowMode.OUTLINE, null),
	GHOST_BLACK_AND_WHITE(ShadowMode.GHOST, GhostStyle.BLACK_AND_WHITE),
	GHOST_GRAY(ShadowMode.GHOST, GhostStyle.GRAY),
	GHOST_FADED(ShadowMode.GHOST, GhostStyle.FADED);

	public static final Codec<ShadowStyle> CODEC = StringRepresentable.fromEnum(ShadowStyle::values);

	private final ShadowMode mode;
	@Nullable
	private final GhostStyle ghostStyle;

	ShadowStyle(ShadowMode mode, @Nullable GhostStyle ghostStyle) {
		this.mode       = mode;
		this.ghostStyle = ghostStyle;
	}

	public static ShadowStyle of(ShadowMode mode, GhostStyle ghostStyle) {
		if (mode == ShadowMode.GENERATED) {
			return GENERATED;
		}
		if (mode == ShadowMode.OUTLINE) {
			return OUTLINE;
		}
		for (ShadowStyle style : values()) {
			if (style.ghostStyle == ghostStyle) {
				return style;
			}
		}
		return GHOST_BLACK_AND_WHITE;
	}

	public ShadowStyle cycle(int direction) {
		ShadowStyle[] values = values();
		return values[Math.floorMod(this.ordinal() + direction, values.length)];
	}

	public Component getText() {
		return SpecificSlots.text("style." + this.getSerializedName());
	}

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}
}
