package net.lopymine.specificslots.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.client.KeyMapping;

public final class SpecificSlotsKeys {

	//? if >=1.21.9 {
	//? if fabric {
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(SpecificSlots.id("main"));
	//?} else {
	/*public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(SpecificSlots.id("main"));
	*///?}
	//?} else {
	/*public static final String CATEGORY = "key.categories." + SpecificSlots.MOD_ID;
	*///?}

	public static final KeyMapping OPEN_PROFILES = new KeyMapping("key.specific_slots.open_profiles", InputConstants.KEY_K, CATEGORY);
	public static final KeyMapping SORT_INVENTORY = new KeyMapping("key.specific_slots.sort_inventory", InputConstants.UNKNOWN.getValue(), CATEGORY);
	public static final KeyMapping NEXT_PROFILE = new KeyMapping("key.specific_slots.next_profile", InputConstants.UNKNOWN.getValue(), CATEGORY);
	public static final KeyMapping PREVIOUS_PROFILE = new KeyMapping("key.specific_slots.previous_profile", InputConstants.UNKNOWN.getValue(), CATEGORY);

	public static final List<KeyMapping> ALL = List.of(OPEN_PROFILES, SORT_INVENTORY, NEXT_PROFILE, PREVIOUS_PROFILE);

}
