package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum PaletteMode implements StringRepresentable, EnumWithText {

	GRADIENT,
	STATIC;

	public static final Codec<PaletteMode> CODEC = StringRepresentable.fromEnum(PaletteMode::values);

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		return SpecificSlots.text("modmenu.option.palette_mode." + this.getSerializedName());
	}
}
