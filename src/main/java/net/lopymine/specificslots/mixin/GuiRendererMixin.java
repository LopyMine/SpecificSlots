package net.lopymine.specificslots.mixin;

//? if >=1.21.6 {
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.lopymine.specificslots.render.SpecificSlotsPipelines;
import net.lopymine.specificslots.utils.mixin.GhostItemRenderState;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
public class GuiRendererMixin {

	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/gui/GuiRenderState;addBlitToCurrentLayer(Lnet/minecraft/client/renderer/state/gui/BlitRenderState;)V"), method = "submitBlitFromItemAtlas")
	private void applyGhostEffect(GuiRenderState instance, BlitRenderState blit, Operation<Void> original, @Local(argsOnly = true) GuiItemRenderState itemState) {
		int ghostColor = ((GhostItemRenderState) (Object) itemState).specificSlots$getGhostColor();
		if (ghostColor == 0) {
			original.call(instance, blit);
			return;
		}
		original.call(instance, new BlitRenderState(
				SpecificSlotsPipelines.GHOST_ITEM,
				blit.textureSetup(),
				blit.pose(),
				blit.x0(),
				blit.y0(),
				blit.x1(),
				blit.y1(),
				blit.u0(),
				blit.u1(),
				blit.v0(),
				blit.v1(),
				ghostColor,
				blit.scissorArea(),
				blit.bounds()
		));
	}
}
//?}
