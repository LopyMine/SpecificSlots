package net.lopymine.specificslots.inventory;

import net.lopymine.specificslots.config.SpecificSlotsConfig;
import net.lopymine.specificslots.mixin.CreativeSlotWrapperAccessor;
import net.lopymine.specificslots.profile.*;
import net.lopymine.specificslots.render.SlotOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;

public class SlotLocks {

	private static boolean bypassed;

	public static void bypass(Runnable action) {
		boolean previous = bypassed;
		bypassed = true;
		try {
			action.run();
		} finally {
			bypassed = previous;
		}
	}

	public static boolean isForbidden(int index, ItemStack stack) {
		if (bypassed || stack.isEmpty() || !SpecificSlotsConfig.getInstance().getMainConfig().isModEnabled()) {
			return false;
		}
		Profile profile = ProfileManager.getInstance().getActiveProfile();
		return profile != null && profile.isLocked(index) && !stack.is(profile.getItem(index));
	}

	public static boolean isForbidden(Slot slot, ItemStack stack) {
		return isForbidden(PlayerSlots.getProfileIndex(slot), stack);
	}

	public static boolean isClickBlocked(Player player, int slotId, int button, ContainerInput input) {
		AbstractContainerMenu menu = player.containerMenu;
		return slotId >= 0 && slotId < menu.slots.size() && isClickBlocked(player, menu.getSlot(slotId), button, input);
	}

	public static boolean isClickBlocked(Player player, @Nullable Slot slot, int button, ContainerInput input) {
		if (slot == null) {
			return false;
		}
		Inventory inventory = player.getInventory();
		ItemStack carried = player.containerMenu.getCarried();
		int index = PlayerSlots.getProfileIndex(slot, inventory);
		return switch (input) {
			case PICKUP -> isForbidden(index, carried);
			case QUICK_CRAFT -> AbstractContainerMenu.getQuickcraftHeader(button) == 1 && isForbidden(index, carried);
			case SWAP -> button >= 0 && button < Profile.TOTAL_SIZE && (isForbidden(index, inventory.getItem(button)) || isForbidden(button, slot.getItem()));
			case QUICK_MOVE -> index >= 0 && index < Profile.SIZE && (player.containerMenu instanceof InventoryMenu || slot instanceof CreativeSlotWrapperAccessor) && isEquippingBlocked(player, slot.getItem());
			default -> false;
		};
	}

	public static boolean isEquippingBlocked(Player player, ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		EquipmentSlot slot = player.getEquipmentSlotForItem(stack);
		int index = slot == EquipmentSlot.OFFHAND ? Profile.OFF_HAND_SLOT : getArmorIndex(slot);
		return index >= 0 && player.getInventory().getItem(index).isEmpty() && isForbidden(index, stack);
	}

	public static boolean isArmorSwapBlocked(Player player, ItemStack stack) {
		return !stack.isEmpty() && isForbidden(getArmorIndex(player.getEquipmentSlotForItem(stack)), stack);
	}

	public static boolean isOffHandSwapBlocked(Player player) {
		Inventory inventory = player.getInventory();
		int selected = SlotSwapper.getSelectedSlot(inventory);
		return isForbidden(Profile.OFF_HAND_SLOT, inventory.getItem(selected)) || isForbidden(selected, inventory.getItem(Profile.OFF_HAND_SLOT));
	}

	public static boolean[] findMisplaced(Player player) {
		Inventory inventory = player.getInventory();
		boolean[] misplaced = new boolean[Profile.SIZE];
		for (int i = 0; i < Profile.SIZE; i++) {
			misplaced[i] = isForbidden(i, inventory.getItem(i));
		}
		return misplaced;
	}

	public static void moveMisplacedOut(LocalPlayer player, boolean[] ignored, boolean creative) {
		boolean[] misplaced = findMisplaced(player);
		for (int i = 0; i < Profile.SIZE; i++) {
			if (!misplaced[i] || ignored[i]) {
				continue;
			}
			int target = findFreeSlot(player.getInventory(), i);
			if (creative) {
				moveCreative(player, i, target);
			} else if (target >= 0) {
				SlotSwapper.swap(player, i, target);
			} else {
				SlotSwapper.quickMove(player, i);
			}
		}
	}

	private static void moveCreative(LocalPlayer player, int source, int target) {
		MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
		if (target < 0 || gameMode == null) {
			return;
		}
		Inventory inventory = player.getInventory();
		ItemStack stack = inventory.getItem(source);
		inventory.setItem(source, ItemStack.EMPTY);
		inventory.setItem(target, stack);
		gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, PlayerSlots.toInventoryMenuSlot(source));
		gameMode.handleCreativeModeItemAdd(stack, PlayerSlots.toInventoryMenuSlot(target));
		player.inventoryMenu.broadcastChanges();
	}

	private static int findFreeSlot(Inventory inventory, int source) {
		ItemStack stack = inventory.getItem(source);
		int reserved = -1;
		for (int index : SortPlanner.order(source < Profile.HOTBAR_SIZE)) {
			if (!inventory.getItem(index).isEmpty() || isForbidden(index, stack)) {
				continue;
			}
			Item expected = SlotOverlayRenderer.getExpected(index);
			if (expected == null || stack.is(expected)) {
				return index;
			}
			reserved = reserved < 0 ? index : reserved;
		}
		return reserved;
	}

	private static int getArmorIndex(EquipmentSlot slot) {
		return switch (slot) {
			case HEAD -> Profile.HELMET_SLOT;
			case CHEST -> Profile.HELMET_SLOT - 1;
			case LEGS -> Profile.HELMET_SLOT - 2;
			case FEET -> Profile.HELMET_SLOT - 3;
			default -> -1;
		};
	}
}
