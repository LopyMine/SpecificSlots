package net.lopymine.specificslots.inventory;

import net.lopymine.specificslots.profile.Profile;
import net.lopymine.specificslots.mixin.CreativeSlotWrapperAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import org.jetbrains.annotations.Nullable;

public class PlayerSlots {

	public static int getProfileIndex(Slot slot) {
		Player player = Minecraft.getInstance().player;
		if (player == null) {
			return -1;
		}
		return getProfileIndex(slot, player.getInventory());
	}

	public static int getProfileIndex(Slot slot, Inventory inventory) {
		Slot target = unwrap(slot);
		if (target.container != inventory) {
			return -1;
		}
		int index = target.getContainerSlot();
		return index >= 0 && index < Profile.TOTAL_SIZE ? index : -1;
	}

	public static Slot unwrap(Slot slot) {
		return slot instanceof CreativeSlotWrapperAccessor accessor ? accessor.specificSlots$getTarget() : slot;
	}

	@Nullable
	public static Slot findMenuSlot(AbstractContainerMenu menu, Inventory inventory, int profileIndex) {
		for (Slot slot : menu.slots) {
			if (getProfileIndex(slot, inventory) == profileIndex) {
				return slot;
			}
		}
		return null;
	}

	public static boolean hasPlayerSlots(AbstractContainerMenu menu, Inventory inventory) {
		for (Slot slot : menu.slots) {
			if (getProfileIndex(slot, inventory) >= 0) {
				return true;
			}
		}
		return false;
	}

	public static int toInventoryMenuSlot(int profileIndex) {
		return profileIndex < Profile.HOTBAR_SIZE ? InventoryMenu.USE_ROW_SLOT_START + profileIndex : profileIndex;
	}
}
