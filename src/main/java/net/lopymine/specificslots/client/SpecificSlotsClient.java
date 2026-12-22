package net.lopymine.specificslots.client;

import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.mossylib.loader.MossyLoader;
import net.lopymine.mossylib.logger.MossyLogger;
import net.lopymine.mossylib.toast.MossyToasts;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.config.SpecificSlotsConfig;
import net.lopymine.specificslots.gui.*;
import net.lopymine.specificslots.inventory.*;
import net.lopymine.specificslots.profile.*;
import net.lopymine.specificslots.render.SpecificSlotsPipelines;
import net.lopymine.specificslots.resourcepack.SpecificSlotsReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class SpecificSlotsClient {

	public static final MossyLogger LOGGER = SpecificSlots.LOGGER.extend("Client");

	public static void onInitializeClient() {
		SpecificSlotsConfig.getInstance();
		ProfileManager.getInstance();
		SpecificSlotsPipelines.init();
		MossyLoader.registerReloadListener(new SpecificSlotsReloadListener());
		InventoryButtons.register();
		LOGGER.info("{} Client Initialized", SpecificSlots.MOD_NAME);
	}

	public static void onJoin(Minecraft minecraft) {
		ProfileManager manager = ProfileManager.getInstance();
		manager.setServer(ServerInfo.capture(minecraft));
		resetSorting();
		Profile serverProfile = manager.getServerProfile();
		if (serverProfile != null && SpecificSlotsConfig.getInstance().getMainConfig().isSwitchToastsEnabled()) {
			MossyToasts.show(SpecificSlots.text("toast.%s_profile.title".formatted(ServerInfo.getPlace(manager.getServer()))), Component.literal(serverProfile.getName()));
		}
	}

	public static void onDisconnect() {
		ProfileManager.getInstance().setServer(null);
		resetSorting();
	}

	private static void resetSorting() {
		SortQueue.getInstance().stop();
		PickupSorter.getInstance().onServerChanged();
	}

	public static void tick(Minecraft minecraft) {
		SortQueue.getInstance().tick(minecraft);
		PickupSorter.getInstance().tick(minecraft);
		while (SpecificSlotsKeys.OPEN_PROFILES.consumeClick()) {
			if (ScreenUtils.current() == null && minecraft.player != null) {
				ScreenUtils.set(new ProfileCarouselScreen(null));
			}
		}
		while (SpecificSlotsKeys.SORT_INVENTORY.consumeClick()) {
			if (ScreenUtils.current() == null) {
				InventorySorter.sort();
			}
		}
		while (SpecificSlotsKeys.NEXT_PROFILE.consumeClick()) {
			switchProfile(1);
		}
		while (SpecificSlotsKeys.PREVIOUS_PROFILE.consumeClick()) {
			switchProfile(-1);
		}
	}

	private static void switchProfile(int direction) {
		Profile profile = ProfileManager.getInstance().cycleActive(direction);
		if (profile != null && SpecificSlotsConfig.getInstance().getMainConfig().isSwitchToastsEnabled()) {
			MossyToasts.show(SpecificSlots.text("toast.switched.title"), Component.literal(profile.getName()));
		}
	}
}
