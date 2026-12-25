package net.lopymine.specificslots.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.lopymine.specificslots.inventory.SlotLocks;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerScreen.class)
public class SlotDragMixin {

	//? if >=26.1 {
	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"), method = "shouldAddSlotToQuickCraft")
	//?} else {
	/*@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"), method = "mouseDragged")
	*///?}
	private boolean skipLockedSlots(Slot slot, ItemStack stack, Operation<Boolean> original) {
		return original.call(slot, stack) && !SlotLocks.isForbidden(slot, stack);
	}
}
