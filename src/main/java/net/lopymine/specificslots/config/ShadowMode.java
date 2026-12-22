package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum ShadowMode implements StringRepresentable, EnumWithText {

	GENERATED,
	OUTLINE,
	GHOST;

	public static final Codec<ShadowMode> CODEC = StringRepresentable.fromEnum(ShadowMode::values);

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		return SpecificSlots.text("modmenu.option.shadow_mode." + this.getSerializedName());
	}
}
