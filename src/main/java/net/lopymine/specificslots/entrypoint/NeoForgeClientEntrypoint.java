package net.lopymine.specificslots.entrypoint;

//? if neoforge {
/*import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.client.*;
import net.lopymine.specificslots.modmenu.ModMenuIntegration;
import net.lopymine.specificslots.render.SpecificSlotsPipelines;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = SpecificSlots.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeClientEntrypoint {

	public NeoForgeClientEntrypoint(IEventBus bus, ModContainer container) {
		SpecificSlotsClient.onInitializeClient();
		new ModMenuIntegration().register(container);

		bus.addListener(RegisterKeyMappingsEvent.class, event -> {
			//? if >=1.21.9 {
			event.registerCategory(SpecificSlotsKeys.CATEGORY);
			//?}
			SpecificSlotsKeys.ALL.forEach(event::register);
		});

		//? if >=1.21.6 && <26.4 {
		/^bus.addListener(RegisterRenderPipelinesEvent.class, SpecificSlotsPipelines::register);
		^///?}

		NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> SpecificSlotsClient.onJoin(Minecraft.getInstance()));
		NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> SpecificSlotsClient.onDisconnect());
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> SpecificSlotsClient.tick(Minecraft.getInstance()));
	}
}
*///?}
