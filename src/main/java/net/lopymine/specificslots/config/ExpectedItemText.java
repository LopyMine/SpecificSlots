package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;

public enum ExpectedItemText implements StringRepresentable, EnumWithText {

	ITEM_NAME,
	ITEM_ID;

	public static final Codec<ExpectedItemText> CODEC = StringRepresentable.fromEnum(ExpectedItemText::values);

	public MutableComponent format(Item item) {
		return this == ITEM_NAME ? item.getDefaultInstance().getHoverName().copy() : Component.literal(BuiltInRegistries.ITEM.getKey(item).toString());
	}

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		return SpecificSlots.text("modmenu.option.expected_item_text." + this.getSerializedName());
	}
}
