package net.lopymine.specificslots.entrypoint;

//? if forge {
/*import net.lopymine.specificslots.SpecificSlots;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

@Mod(SpecificSlots.MOD_ID)
public class ForgeEntrypoint {

	public ForgeEntrypoint() {
		SpecificSlots.onInitialize();
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ForgeClientEntrypoint::onInitializeClient);
	}
}
*///?}
