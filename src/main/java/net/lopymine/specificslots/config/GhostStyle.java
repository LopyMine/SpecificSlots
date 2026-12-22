package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import lombok.Getter;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

@Getter
public enum GhostStyle implements StringRepresentable, EnumWithText {

	BLACK_AND_WHITE(0.0F, 1.0F, 0.5F),
	GRAY(0.0F, 0.3F, 0.42F),
	FADED(0.35F, 0.75F, 0.5F);

	public static final Codec<GhostStyle> CODEC = StringRepresentable.fromEnum(GhostStyle::values);

	private final float saturation;
	private final float contrast;
	private final float brightness;

	GhostStyle(float saturation, float contrast, float brightness) {
		this.saturation = saturation;
		this.contrast   = contrast;
		this.brightness = brightness;
	}

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		return SpecificSlots.text("modmenu.option.ghost_style." + this.getSerializedName());
	}
}
