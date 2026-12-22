package net.lopymine.specificslots.entrypoint;

//? if fabric {

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.lopymine.specificslots.client.*;

//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}

public class FabricClientEntrypoint implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		SpecificSlotsClient.onInitializeClient();

		//? if >=26.1 {
		SpecificSlotsKeys.ALL.forEach(KeyMappingHelper::registerKeyMapping);
		//?} else {
		/*SpecificSlotsKeys.ALL.forEach(KeyBindingHelper::registerKeyBinding);
		*///?}

		ClientPlayConnectionEvents.JOIN.register((listener, sender, minecraft) -> SpecificSlotsClient.onJoin(minecraft));
		ClientPlayConnectionEvents.DISCONNECT.register((listener, minecraft) -> SpecificSlotsClient.onDisconnect());
		ClientTickEvents.END_CLIENT_TICK.register(SpecificSlotsClient::tick);
	}
}

//?}
