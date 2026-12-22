package net.lopymine.specificslots.gui.widget;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.*;

public class ItemCatalog {

	private final List<Entry> entries = new ArrayList<>();

	public ItemCatalog() {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		Set<Item> ordered = new LinkedHashSet<>();
		FeatureFlagSet features = null;

		if (player != null) {
			features = player.connection.enabledFeatures();
			try {
				CreativeModeTabs.tryRebuildTabContents(features, player.canUseGameMasterBlocks() && minecraft.options.operatorItemsTab().get(), player.level().registryAccess());
				for (ItemStack stack : CreativeModeTabs.searchTab().getDisplayItems()) {
					ordered.add(stack.getItem());
				}
			} catch (Exception ignored) {
			}
		}

		for (Item item : BuiltInRegistries.ITEM) {
			if (features == null || item.isEnabled(features)) {
				ordered.add(item);
			}
		}
		ordered.remove(Items.AIR);

		for (Item item : ordered) {
			Identifier id = BuiltInRegistries.ITEM.getKey(item);
			String name = item.getDefaultInstance().getHoverName().getString().toLowerCase(Locale.ROOT);
			this.entries.add(new Entry(item, name, id.getNamespace(), id.getPath()));
		}
	}

	public List<Item> search(String query) {
		String[] tokens = query.trim().toLowerCase(Locale.ROOT).split("\\s+");
		List<Item> result = new ArrayList<>();
		for (Entry entry : this.entries) {
			if (entry.matches(tokens)) {
				result.add(entry.item());
			}
		}
		return result;
	}

	private record Entry(Item item, String name, String namespace, String path) {

		private boolean matches(String[] tokens) {
			for (String token : tokens) {
				if (token.isEmpty()) {
					continue;
				}
				if (token.startsWith("@")) {
					if (!this.namespace.contains(token.substring(1))) {
						return false;
					}
				} else if (!this.name.contains(token) && !this.path.contains(token)) {
					return false;
				}
			}
			return true;
		}
	}
}
