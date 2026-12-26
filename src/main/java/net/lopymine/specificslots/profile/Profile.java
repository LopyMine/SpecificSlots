package net.lopymine.specificslots.profile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;
import java.util.stream.IntStream;
import lombok.Getter;
import lombok.Setter;
import net.lopymine.specificslots.config.ShadowStyle;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;

public class Profile {

	public static final int SIZE = 36;
	public static final int HOTBAR_SIZE = 9;
	public static final int HELMET_SLOT = 39;
	public static final int OFF_HAND_SLOT = 40;
	public static final int TOTAL_SIZE = OFF_HAND_SLOT + 1;

	public static final Codec<Profile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.fieldOf("id").forGetter(Profile::getId),
			Codec.STRING.optionalFieldOf("name", "").forGetter(Profile::getName),
			Codec.STRING.listOf().optionalFieldOf("slots", List.of()).forGetter(Profile::getRawSlots),
			Codec.INT.listOf().optionalFieldOf("any_item_slots", List.of()).forGetter(profile -> profile.getSlots(SlotMode.ANY_ITEM)),
			Codec.INT.listOf().optionalFieldOf("locked_slots").forGetter(profile -> Optional.of(profile.getSlots(SlotMode.LOCKED))),
			ShadowStyle.CODEC.optionalFieldOf("style").forGetter(profile -> Optional.ofNullable(profile.getStyle())),
			Codec.FLOAT.optionalFieldOf("opacity").forGetter(profile -> Optional.ofNullable(profile.getOpacity()))
	).apply(instance, (id, name, slots, anyItemSlots, lockedSlots, style, opacity) -> new Profile(id, name, slots, readModes(anyItemSlots, lockedSlots), style.orElse(null), opacity.orElse(null))));

	@Getter
	private final String id;
	@Getter
	@Setter
	private String name;
	@Getter
	@Setter
	@Nullable
	private ShadowStyle style;
	@Getter
	@Setter
	@Nullable
	private Float opacity;
	private final String[] slots = new String[TOTAL_SIZE];
	private final Item[] resolved = new Item[TOTAL_SIZE];
	private final SlotMode[] modes;
	private boolean dirtyCache = true;

	public Profile(String id, String name, List<String> slots, SlotMode[] modes, @Nullable ShadowStyle style, @Nullable Float opacity) {
		this.id      = id;
		this.name    = name;
		this.modes   = modes.clone();
		this.style   = style;
		this.opacity = opacity;
		for (int i = 0; i < TOTAL_SIZE; i++) {
			this.slots[i] = i < slots.size() ? slots.get(i) : "";
		}
	}

	private static SlotMode[] readModes(List<Integer> anyItemSlots, Optional<List<Integer>> lockedSlots) {
		SlotMode[] modes = SlotMode.getDefaults();
		if (lockedSlots.isPresent()) {
			Arrays.fill(modes, SlotMode.STRICT);
		}
		anyItemSlots.forEach(index -> setMode(modes, index, SlotMode.ANY_ITEM));
		lockedSlots.orElse(List.of()).forEach(index -> setMode(modes, index, SlotMode.LOCKED));
		return modes;
	}

	private static void setMode(SlotMode[] modes, int index, SlotMode mode) {
		if (index >= 0 && index < modes.length) {
			modes[index] = mode;
		}
	}

	public static Profile create(String name) {
		return new Profile(UUID.randomUUID().toString(), name, List.of(), SlotMode.getDefaults(), null, null);
	}

	public Profile copy(String id, String name) {
		return new Profile(id, name, this.getRawSlots(), this.modes, this.style, this.opacity);
	}

	public List<String> getRawSlots() {
		return Arrays.asList(this.slots.clone());
	}

	private List<Integer> getSlots(SlotMode mode) {
		return IntStream.range(0, TOTAL_SIZE).filter(index -> this.modes[index] == mode).boxed().toList();
	}

	public boolean isAnyItemAllowed(int index) {
		return index >= 0 && index < TOTAL_SIZE && this.modes[index] == SlotMode.ANY_ITEM;
	}

	public boolean isLocked(int index) {
		return index >= 0 && index < TOTAL_SIZE && this.modes[index] == SlotMode.LOCKED && this.getItem(index) != null;
	}

	public boolean[] getAnyItemFlags() {
		boolean[] flags = new boolean[TOTAL_SIZE];
		for (int i = 0; i < TOTAL_SIZE; i++) {
			flags[i] = this.isAnyItemAllowed(i);
		}
		return flags;
	}

	public SlotMode[] getModes() {
		return this.modes.clone();
	}

	public void setModes(SlotMode[] modes) {
		System.arraycopy(modes, 0, this.modes, 0, TOTAL_SIZE);
	}

	@Nullable
	public Item getItem(int index) {
		if (index < 0 || index >= TOTAL_SIZE) {
			return null;
		}
		if (this.dirtyCache) {
			this.resolveAll();
		}
		return this.resolved[index];
	}

	public void setItem(int index, @Nullable Item item) {
		if (index < 0 || index >= TOTAL_SIZE) {
			return;
		}
		this.slots[index]    = item == null || item == Items.AIR ? "" : BuiltInRegistries.ITEM.getKey(item).toString();
		this.resolved[index] = item == Items.AIR ? null : item;
	}

	public Item[] getItems() {
		Item[] items = new Item[TOTAL_SIZE];
		for (int i = 0; i < TOTAL_SIZE; i++) {
			items[i] = this.getItem(i);
		}
		return items;
	}

	public void setItems(Item[] items, boolean[] missing) {
		for (int i = 0; i < TOTAL_SIZE; i++) {
			if (items[i] != null || !missing[i]) {
				this.setItem(i, items[i]);
			}
		}
	}

	public boolean[] getMissingFlags() {
		boolean[] flags = new boolean[TOTAL_SIZE];
		for (int i = 0; i < TOTAL_SIZE; i++) {
			flags[i] = !this.slots[i].isEmpty() && this.getItem(i) == null;
		}
		return flags;
	}

	private void resolveAll() {
		for (int i = 0; i < TOTAL_SIZE; i++) {
			this.resolved[i] = resolve(this.slots[i]);
		}
		this.dirtyCache = false;
	}

	@Nullable
	private static Item resolve(String raw) {
		if (raw == null || raw.isEmpty()) {
			return null;
		}
		Identifier identifier = Identifier.tryParse(raw);
		if (identifier == null) {
			return null;
		}
		Item item = BuiltInRegistries.ITEM.getOptional(identifier).orElse(null);
		return item == Items.AIR ? null : item;
	}
}
