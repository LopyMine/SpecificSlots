package net.lopymine.specificslots.inventory;

import java.util.*;
import net.lopymine.mossylib.toast.MossyToasts;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.inventory.SortPlanner.Move;
import net.lopymine.specificslots.profile.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class PickupSorter {

	private static final int MOVE_INTERVAL = 4;
	private static final int STANDING_TICKS = 5;
	private static final int PICKUP_LIFETIME = 20;
	private static final int CHECK_TICKS = 40;
	private static final int MAX_FAILURES = 3;
	private static final PickupSorter INSTANCE = new PickupSorter();

	private final Map<Item, Integer> pickups = new IdentityHashMap<>();
	private final Item[] fresh = new Item[Profile.SIZE];
	private final ItemStack[] previous = new ItemStack[Profile.SIZE];
	private ItemStack previousCarried = ItemStack.EMPTY;

	@Nullable
	private LocalPlayer player;
	@Nullable
	private Vec3 position;
	@Nullable
	private AppliedMove lastMove;
	private int ticks;
	private int stillTicks;
	private int cooldown;
	private int failures;

	public static PickupSorter getInstance() {
		return INSTANCE;
	}

	public void onPickup(ItemStack stack) {
		if (this.isEnabled() && !stack.isEmpty()) {
			this.pickups.put(stack.getItem(), this.ticks + PICKUP_LIFETIME);
		}
	}

	public void onServerChanged() {
		this.failures = 0;
		this.reset(null);
	}

	public void tick(Minecraft minecraft) {
		this.ticks++;
		LocalPlayer current = minecraft.player;
		if (current != this.player) {
			this.reset(current);
		}
		if (current == null || !this.isEnabled()) {
			this.reset(current);
			return;
		}

		Inventory inventory = current.getInventory();
		this.updateMovement(current);
		this.dropOutdatedMarks(inventory);
		if (canWorkOn(ScreenUtils.current())) {
			this.markPickups(current);
			this.checkLastMove(current);
			if (this.cooldown > 0) {
				this.cooldown--;
			} else if (this.canMove(minecraft, current)) {
				this.moveNext(current, inventory);
			}
		} else {
			this.lastMove = null;
		}
		this.remember(current);
	}

	private static boolean canWorkOn(@Nullable Screen screen) {
		return screen == null || screen instanceof InventoryScreen && SpecificSlotsConfig.getInstance().getSortingConfig().isAutoSortInInventory();
	}

	private boolean isEnabled() {
		if (!SpecificSlotsConfig.getInstance().getMainConfig().isModEnabled() || getMode() == AutoSortMode.DISABLED || this.failures >= MAX_FAILURES) {
			return false;
		}
		ServerInfo server = ProfileManager.getInstance().getServer();
		return server != null && (server.world() || ProfileManager.getInstance().isAutoSortAllowed());
	}

	private static AutoSortMode getMode() {
		return SpecificSlotsConfig.getInstance().getSortingConfig().getAutoSortMode();
	}

	private void updateMovement(LocalPlayer current) {
		double tolerance = 0.0001;
		Vec3 now = current.position();
		boolean still = this.position != null && this.position.distanceToSqr(now) < tolerance;
		this.stillTicks = still ? this.stillTicks + 1 : 0;
		this.position   = now;
	}

	private void dropOutdatedMarks(Inventory inventory) {
		for (int i = 0; i < Profile.SIZE; i++) {
			if (this.fresh[i] != null && !inventory.getItem(i).is(this.fresh[i])) {
				this.fresh[i] = null;
			}
		}
		this.pickups.values().removeIf(expiresAt -> expiresAt < this.ticks);
	}

	private void markPickups(LocalPlayer current) {
		Inventory inventory = current.getInventory();
		if (this.pickups.isEmpty()) {
			return;
		}
		for (int i = 0; i < Profile.SIZE; i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || this.previous[i] == null || !this.previous[i].isEmpty()) {
				continue;
			}
			Item item = stack.getItem();
			if (this.pickups.containsKey(item) && this.countNow(current, item) > this.countBefore(item)) {
				this.fresh[i] = item;
				this.cooldown = Math.max(this.cooldown, MOVE_INTERVAL);
			}
		}
	}

	private int countNow(LocalPlayer current, Item item) {
		Inventory inventory = current.getInventory();
		ItemStack carried = current.containerMenu.getCarried();
		int count = carried.is(item) ? carried.getCount() : 0;
		for (int i = 0; i < Profile.SIZE; i++) {
			ItemStack stack = inventory.getItem(i);
			count += stack.is(item) ? stack.getCount() : 0;
		}
		return count;
	}

	private int countBefore(Item item) {
		int count = this.previousCarried.is(item) ? this.previousCarried.getCount() : 0;
		for (ItemStack stack : this.previous) {
			count += stack.is(item) ? stack.getCount() : 0;
		}
		return count;
	}

	private boolean canMove(Minecraft minecraft, LocalPlayer current) {
		if (current.isSpectator() || !current.isAlive() || current.isUsingItem() || SortQueue.getInstance().isRunning()) {
			return false;
		}
		if (minecraft.gameMode == null || minecraft.gameMode.isDestroying()) {
			return false;
		}
		if (current.containerMenu != current.inventoryMenu || !current.containerMenu.getCarried().isEmpty()) {
			return false;
		}
		return getMode() == AutoSortMode.ALWAYS || this.stillTicks >= STANDING_TICKS;
	}

	private void moveNext(LocalPlayer current, Inventory inventory) {
		Profile profile = ProfileManager.getInstance().getActiveProfile();
		if (profile == null) {
			return;
		}
		for (int source = 0; source < Profile.SIZE; source++) {
			Item item = this.fresh[source];
			if (item == null) {
				continue;
			}
			if (profile.getItem(source) == item) {
				this.fresh[source] = null;
				continue;
			}
			int target = this.findTarget(profile, inventory, item);
			if (target < 0 || !SlotSwapper.swap(current, source, target)) {
				continue;
			}
			Item displaced = this.fresh[target];
			this.fresh[target] = null;
			this.fresh[source] = displaced;
			this.lastMove      = new AppliedMove(new Move(source, target), item, this.ticks + CHECK_TICKS);
			this.cooldown      = MOVE_INTERVAL - 1;
			return;
		}
	}

	private int findTarget(Profile profile, Inventory inventory, Item item) {
		int occupied = -1;
		boolean hotbarFirst = SpecificSlotsConfig.getInstance().getSortingConfig().isHotbarFirst();
		for (int slot : SortPlanner.order(hotbarFirst)) {
			if (profile.getItem(slot) != item || profile.isAnyItemAllowed(slot)) {
				continue;
			}
			ItemStack stack = inventory.getItem(slot);
			if (stack.isEmpty()) {
				return slot;
			}
			if (occupied < 0 && this.fresh[slot] != null && !stack.is(item)) {
				occupied = slot;
			}
		}
		return occupied;
	}

	private void checkLastMove(LocalPlayer current) {
		Inventory inventory = current.getInventory();
		if (this.lastMove == null) {
			return;
		}
		if (!current.containerMenu.getCarried().isEmpty()) {
			this.lastMove = null;
			return;
		}
		Move move = this.lastMove.move();
		Item item = this.lastMove.item();
		if (this.ticks > this.lastMove.checkUntil()) {
			if (inventory.getItem(move.to()).is(item)) {
				this.failures = 0;
			}
			this.lastMove = null;
			return;
		}
		if (!inventory.getItem(move.from()).is(item) || inventory.getItem(move.to()).is(item)) {
			return;
		}
		this.lastMove = null;
		if (++this.failures >= MAX_FAILURES) {
			MossyToasts.show(SpecificSlots.text("toast.auto_sort_stopped.title"), SpecificSlots.text("toast.auto_sort_stopped.message"));
		}
	}

	private void remember(LocalPlayer current) {
		Inventory inventory = current.getInventory();
		this.previousCarried = current.containerMenu.getCarried().copy();
		for (int i = 0; i < Profile.SIZE; i++) {
			this.previous[i] = inventory.getItem(i).copy();
		}
	}

	private void reset(@Nullable LocalPlayer current) {
		this.player     = current;
		this.position   = null;
		this.lastMove   = null;
		this.stillTicks = 0;
		this.cooldown   = 0;
		this.previousCarried = ItemStack.EMPTY;
		this.pickups.clear();
		Arrays.fill(this.fresh, null);
		Arrays.fill(this.previous, null);
	}

	private record AppliedMove(Move move, Item item, int checkUntil) {

	}
}
