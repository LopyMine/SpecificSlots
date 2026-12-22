package net.lopymine.specificslots.mixin;

import net.lopymine.specificslots.shadow.ShadowTextures;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <1.21.6 {
/*import com.mojang.blaze3d.pipeline.RenderTarget;
import net.lopymine.specificslots.shadow.ItemSnapshotRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Mixin(Minecraft.class)
public class MinecraftMixin {

	@Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;runAllTasks()V"), method = "runTick")
	private void generateShadows(CallbackInfo ci) {
		ShadowTextures.getInstance().tick();
	}

	//? if <1.21.6 {
	/*@Inject(at = @At("RETURN"), method = "getMainRenderTarget", cancellable = true)
	private void redirectToSnapshotTarget(CallbackInfoReturnable<RenderTarget> cir) {
		RenderTarget target = ItemSnapshotRenderer.getCapturingTarget();
		if (target != null) {
			cir.setReturnValue(target);
		}
	}
	*///?}
}
