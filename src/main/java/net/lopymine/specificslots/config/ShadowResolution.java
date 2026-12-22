package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.lopymine.mossylib.yacl.utils.EnumWithText;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;

public enum ShadowResolution implements StringRepresentable, EnumWithText {

	SIZE_16(16),
	SIZE_32(32),
	SIZE_48(48),
	SIZE_64(64),
	SCREEN(0);

	public static final Codec<ShadowResolution> CODEC = StringRepresentable.fromEnum(ShadowResolution::values);

	private final int size;

	ShadowResolution(int size) {
		this.size = size;
	}

	public int getSize() {
		if (this.size > 0) {
			return this.size;
		}
		return Mth.clamp((int) Minecraft.getInstance().getWindow().getGuiScale(), 1, 4) * 16;
	}

	public ShadowResolution cycle(int direction) {
		ShadowResolution[] values = values();
		return values[Math.floorMod(this.ordinal() + direction, values.length)];
	}

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	@Override
	public Component getText() {
		if (this.size > 0) {
			return Component.literal(this.size + "×" + this.size);
		}
		int size = this.getSize();
		return SpecificSlots.text("modmenu.option.shadow_resolution.screen", size + "×" + size);
	}
}
