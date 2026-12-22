package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum HighlightStyle implements StringRepresentable, EnumWithText {

	FILL,
	OUTLINE,
	CORNER;

	public static final Codec<HighlightStyle> CODEC = StringRepresentable.fromEnum(HighlightStyle::values);

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		return SpecificSlots.text("modmenu.option.highlight_style." + this.getSerializedName());
	}
}
