package net.lopymine.specificslots.entrypoint;

//? if forge {
/*import net.lopymine.specificslots.client.*;
import net.lopymine.specificslots.modmenu.ModMenuIntegration;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public class ForgeClientEntrypoint {

	public static void onInitializeClient() {
		SpecificSlotsClient.onInitializeClient();
		new ModMenuIntegration().register(ModLoadingContext.get().getActiveContainer());

		FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterKeyMappingsEvent event) -> SpecificSlotsKeys.ALL.forEach(event::register));

		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> SpecificSlotsClient.onJoin(Minecraft.getInstance()));
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> SpecificSlotsClient.onDisconnect());
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
			if (event.phase == TickEvent.Phase.END) {
				SpecificSlotsClient.tick(Minecraft.getInstance());
			}
		});
	}
}
*///?}
