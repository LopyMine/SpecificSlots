package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum AutoSortMode implements StringRepresentable, EnumWithText {

	DISABLED,
	STANDING,
	ALWAYS;

	public static final Codec<AutoSortMode> CODEC = StringRepresentable.fromEnum(AutoSortMode::values);

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		return SpecificSlots.text("modmenu.option.auto_sort_mode." + this.getSerializedName());
	}
}
