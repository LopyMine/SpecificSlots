package net.lopymine.specificslots.inventory;

import net.lopymine.specificslots.profile.Profile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;

public class SlotSwapper {

	public static boolean swap(LocalPlayer player, int first, int second) {
		if (second < Profile.HOTBAR_SIZE) {
			return swapWithHotbar(player, first, second);
		}
		if (first < Profile.HOTBAR_SIZE) {
			return swapWithHotbar(player, second, first);
		}

		int buffer = findBuffer(player.getInventory());
		return swapWithHotbar(player, first, buffer) && swapWithHotbar(player, second, buffer) && swapWithHotbar(player, first, buffer);
	}

	private static boolean swapWithHotbar(LocalPlayer player, int slotIndex, int hotbarIndex) {
		AbstractContainerMenu menu = player.containerMenu;
		Inventory inventory = player.getInventory();
		if (inventory.getItem(slotIndex).isEmpty() && inventory.getItem(hotbarIndex).isEmpty()) {
			return true;
		}
		Slot slot = PlayerSlots.findMenuSlot(menu, inventory, slotIndex);
		if (slot == null || Minecraft.getInstance().gameMode == null) {
			return false;
		}
		Minecraft.getInstance().gameMode.handleContainerInput(menu.containerId, slot.index, hotbarIndex, ContainerInput.SWAP, player);
		return true;
	}

	private static int findBuffer(Inventory inventory) {
		int selected = getSelectedSlot(inventory);
		int buffer = -1;
		for (int i = 0; i < Profile.HOTBAR_SIZE; i++) {
			if (i == selected) {
				continue;
			}
			if (inventory.getItem(i).isEmpty()) {
				return i;
			}
			buffer = i;
		}
		return buffer;
	}

	private static int getSelectedSlot(Inventory inventory) {
		//? if >=1.21.5 {
		return inventory.getSelectedSlot();
		//?} else {
		/*return inventory.selected;
		*///?}
	}
}
