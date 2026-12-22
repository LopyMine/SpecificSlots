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
			Codec.INT.listOf().optionalFieldOf("any_item_slots", List.of()).forGetter(Profile::getAnyItemSlots),
			ShadowStyle.CODEC.optionalFieldOf("style").forGetter(profile -> Optional.ofNullable(profile.getStyle())),
			Codec.FLOAT.optionalFieldOf("opacity").forGetter(profile -> Optional.ofNullable(profile.getOpacity()))
	).apply(instance, (id, name, slots, anyItemSlots, style, opacity) -> new Profile(id, name, slots, anyItemSlots, style.orElse(null), opacity.orElse(null))));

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
	private final boolean[] anyItem = new boolean[SIZE];
	private boolean dirtyCache = true;

	public Profile(String id, String name, List<String> slots, List<Integer> anyItemSlots, @Nullable ShadowStyle style, @Nullable Float opacity) {
		this.id      = id;
		this.name    = name;
		this.style   = style;
		this.opacity = opacity;
		for (int i = 0; i < TOTAL_SIZE; i++) {
			this.slots[i] = i < slots.size() ? slots.get(i) : "";
		}
		for (int index : anyItemSlots) {
			if (index >= 0 && index < SIZE) {
				this.anyItem[index] = true;
			}
		}
	}

	public static Profile create(String name) {
		return new Profile(UUID.randomUUID().toString(), name, List.of(), List.of(), null, null);
	}

	public Profile copy(String id, String name) {
		return new Profile(id, name, this.getRawSlots(), this.getAnyItemSlots(), this.style, this.opacity);
	}

	public List<String> getRawSlots() {
		return Arrays.asList(this.slots.clone());
	}

	public List<Integer> getAnyItemSlots() {
		return IntStream.range(0, SIZE).filter(index -> this.anyItem[index]).boxed().toList();
	}

	public boolean isAnyItemAllowed(int index) {
		return index >= SIZE || index >= 0 && this.anyItem[index];
	}

	public boolean[] getAnyItemFlags() {
		return this.anyItem.clone();
	}

	public void setAnyItemFlags(boolean[] flags) {
		System.arraycopy(flags, 0, this.anyItem, 0, SIZE);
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

	public void setItems(Item[] items) {
		for (int i = 0; i < TOTAL_SIZE; i++) {
			this.setItem(i, i < items.length ? items[i] : null);
		}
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
