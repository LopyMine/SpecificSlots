package net.lopymine.specificslots.mixin;

//? if <1.21.6 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.lopymine.specificslots.shadow.ItemSnapshotRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public class ItemStackMixin {

	@ModifyReturnValue(at = @At("RETURN"), method = "hasFoil")
	private boolean disableGlintInSnapshots(boolean original) {
		return original && ItemSnapshotRenderer.getCapturingTarget() == null;
	}
}
*///?}
