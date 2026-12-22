package net.lopymine.specificslots.entrypoint;

//? if fabric {

import net.fabricmc.api.ModInitializer;
import net.lopymine.specificslots.SpecificSlots;

public class FabricEntrypoint implements ModInitializer {

	@Override
	public void onInitialize() {
		SpecificSlots.onInitialize();
	}
}

//?}
