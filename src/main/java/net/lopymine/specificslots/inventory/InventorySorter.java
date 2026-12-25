package net.lopymine.specificslots.inventory;

import java.util.List;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.config.SpecificSlotsConfig;
import net.lopymine.specificslots.config.sub.SpecificSlotsSortingConfig;
import net.lopymine.specificslots.inventory.SortPlanner.Move;
import net.lopymine.specificslots.profile.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class InventorySorter {

	public static List<Move> planActive() {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		Profile profile = ProfileManager.getInstance().getActiveProfile();
		if (player == null || profile == null || !SpecificSlotsConfig.getInstance().getMainConfig().isModEnabled()) {
			return List.of();
		}
		SpecificSlotsSortingConfig config = SpecificSlotsConfig.getInstance().getSortingConfig();
		return SortPlanner.plan(profile, player.getInventory(), config.isHotbarFirst(), config.isStackItems());
	}

	public static int sort() {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		MultiPlayerGameMode gameMode = minecraft.gameMode;
		if (player == null || gameMode == null || player.isSpectator()) {
			return 0;
		}

		AbstractContainerMenu menu = player.containerMenu;
		if (!menu.getCarried().isEmpty()) {
			return 0;
		}

		List<Move> moves = planActive();
		if (moves.isEmpty()) {
			return 0;
		}

		int applied;
		if (ScreenUtils.current() instanceof CreativeModeInventoryScreen) {
			applied = sortCreative(player, gameMode, moves);
		} else {
			applied = moves.size();
			SortQueue.getInstance().start(applied);
		}

		if (applied > 0) {
			//? if >=26.4 {
			/*minecraft.getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BUNDLE_INSERT), 1.0F, 0.8F));
			*///?} else {
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BUNDLE_INSERT, 1.0F, 0.8F));
			//?}
		}
		return applied;
	}

	private static int sortCreative(LocalPlayer player, MultiPlayerGameMode gameMode, List<Move> moves) {
		Inventory inventory = player.getInventory();
		ItemStack[] stacks = new ItemStack[Profile.SIZE];
		for (int i = 0; i < Profile.SIZE; i++) {
			stacks[i] = inventory.getItem(i);
		}

		ItemStack[] sorted = SortPlanner.apply(stacks, moves);
		for (int i = 0; i < Profile.SIZE; i++) {
			if (sorted[i] == stacks[i]) {
				continue;
			}
			inventory.setItem(i, sorted[i]);
			gameMode.handleCreativeModeItemAdd(sorted[i], PlayerSlots.toInventoryMenuSlot(i));
		}
		player.inventoryMenu.broadcastChanges();
		return moves.size();
	}
}
