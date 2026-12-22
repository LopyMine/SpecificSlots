package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import lombok.*;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

@Getter
@RequiredArgsConstructor
public enum SortButtonMode implements StringRepresentable, EnumWithText {

	LARGE(20, 14, "sort"),
	SMALL_12(12, 10, "sort_10"),
	SMALL_10(10, 8, "sort_8"),
	SMALL_8(8, 6, "sort_6"),
	DISABLED(0, 0, "sort");

	public static final Codec<SortButtonMode> CODEC = StringRepresentable.fromEnum(SortButtonMode::values);

	private final int size;
	private final int iconSize;
	private final String icon;

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		return SpecificSlots.text("modmenu.option.sort_button_mode." + this.getSerializedName());
	}
}
