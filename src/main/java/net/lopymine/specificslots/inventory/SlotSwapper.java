package net.lopymine.specificslots.inventory;

import net.lopymine.specificslots.inventory.SortPlanner.Move;
import net.lopymine.specificslots.profile.Profile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;

public class SlotSwapper {

	public static boolean apply(LocalPlayer player, Move move) {
		return move.merge() ? merge(player, move.from(), move.to()) : swap(player, move.from(), move.to());
	}

	private static boolean merge(LocalPlayer player, int from, int to) {
		if (!click(player, from, 0, ContainerInput.PICKUP)) {
			return false;
		}
		boolean merged = click(player, to, 0, ContainerInput.PICKUP);
		if (!player.containerMenu.getCarried().isEmpty()) {
			click(player, from, 0, ContainerInput.PICKUP);
		}
		return merged;
	}

	public static boolean quickMove(LocalPlayer player, int index) {
		return click(player, index, 0, ContainerInput.QUICK_MOVE);
	}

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
		Inventory inventory = player.getInventory();
		if (inventory.getItem(slotIndex).isEmpty() && inventory.getItem(hotbarIndex).isEmpty()) {
			return true;
		}
		return click(player, slotIndex, hotbarIndex, ContainerInput.SWAP);
	}

	private static boolean click(LocalPlayer player, int slotIndex, int button, ContainerInput input) {
		AbstractContainerMenu menu = player.containerMenu;
		MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
		Slot slot = PlayerSlots.findMenuSlot(menu, player.getInventory(), slotIndex);
		if (slot == null || gameMode == null) {
			return false;
		}
		SlotLocks.bypass(() -> gameMode.handleContainerInput(menu.containerId, slot.index, button, input, player));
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

	public static int getSelectedSlot(Inventory inventory) {
		//? if >=1.21.5 {
		return inventory.getSelectedSlot();
		//?} else {
		/*return inventory.selected;
		*///?}
	}
}
