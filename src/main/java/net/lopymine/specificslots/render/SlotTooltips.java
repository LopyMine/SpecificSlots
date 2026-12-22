package net.lopymine.specificslots.render;

import java.util.*;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.config.SpecificSlotsConfig;
import net.lopymine.specificslots.inventory.PlayerSlots;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;

public final class SlotTooltips {

	private SlotTooltips() {
	}

	public static List<Component> addExpectedItemLines(List<Component> original, @Nullable Slot slot) {
		SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();
		if (!config.getMainConfig().isModEnabled() || !config.getHighlightConfig().isExpectedItemTooltipEnabled() || slot == null) {
			return original;
		}
		Item expected = getExpected(slot);
		ItemStack stack = slot.getItem();
		if (expected == null || stack.isEmpty() || stack.is(expected) || SlotOverlayRenderer.isAnyItemAllowed(PlayerSlots.getProfileIndex(slot))) {
			return original;
		}
		List<Component> lines = new ArrayList<>(original);
		lines.add(Component.empty());
		lines.add(SpecificSlots.text("tooltip.slot_for").withStyle(ChatFormatting.RED));
		lines.add(Component.literal(BuiltInRegistries.ITEM.getKey(expected).toString()).withStyle(ChatFormatting.RED));
		return lines;
	}

	@Nullable
	public static List<Component> getReservedSlotLines(@Nullable Slot slot, ItemStack carried) {
		SpecificSlotsConfig config = SpecificSlotsConfig.getInstance();
		if (!config.getMainConfig().isModEnabled() || !config.getShadowsConfig().isReservedSlotTooltipEnabled()) {
			return null;
		}
		if (slot == null || slot.hasItem() || !carried.isEmpty()) {
			return null;
		}
		Item expected = getExpected(slot);
		if (expected == null) {
			return null;
		}
		return List.of(
				expected.getDefaultInstance().getHoverName(),
				SpecificSlots.text("tooltip.reserved").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
		);
	}

	@Nullable
	private static Item getExpected(Slot slot) {
		int index = PlayerSlots.getProfileIndex(slot);
		return index < 0 ? null : SlotOverlayRenderer.getExpected(index);
	}
}
