package net.lopymine.specificslots.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.lopymine.specificslots.gui.InventoryButtons;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
//?}

@Mixin(AbstractContainerScreen.class)
public class ContainerKeysMixin {

	@Unique
	private boolean specificSlots$keyConsumed;

	//? if >=1.21.9 {
	@ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"), method = "keyPressed")
	//?} else {
	/*@ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(III)Z"), method = "keyPressed")
	*///?}
	private boolean rememberConsumedKey(boolean original) {
		this.specificSlots$keyConsumed = original;
		return original;
	}

	@Inject(at = @At("RETURN"), method = "keyPressed")
	//? if >=1.21.9 {
	private void pressModKeys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (!this.specificSlots$keyConsumed) {
			InventoryButtons.onKeyPressed((Screen) (Object) this, mapping -> mapping.matches(event));
		}
	}
	//?} else {
	/*private void pressModKeys(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
		if (!this.specificSlots$keyConsumed) {
			InventoryButtons.onKeyPressed((Screen) (Object) this, mapping -> mapping.matches(key, scanCode));
		}
	}
	*///?}
}
