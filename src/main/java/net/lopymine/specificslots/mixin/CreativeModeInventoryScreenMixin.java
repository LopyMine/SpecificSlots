package net.lopymine.specificslots.mixin;

import net.lopymine.specificslots.inventory.SlotLocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.*;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.4 {
/*import net.minecraft.client.gui.components.inventory.SlotWidget;
*///?}

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {

	@Unique
	@Nullable
	private boolean[] specificSlots$misplaced;

	@Inject(at = @At("HEAD"), method = "slotClicked", cancellable = true)
	//? if >=26.4 {
	/*private void keepLockedSlots(@Nullable SlotWidget widget, int slotId, int button, ContainerInput input, CallbackInfo ci) {
		Slot slot = widget == null ? null : widget.slot();
	*///?} else {
	private void keepLockedSlots(@Nullable Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
	//?}
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		if (SlotLocks.isClickBlocked(player, slot, button, input)) {
			ci.cancel();
			return;
		}
		this.specificSlots$misplaced = input == ContainerInput.QUICK_MOVE ? SlotLocks.findMisplaced(player) : null;
	}

	@Inject(at = @At("RETURN"), method = "slotClicked")
	private void freeLockedSlots(CallbackInfo ci) {
		boolean[] misplaced = this.specificSlots$misplaced;
		this.specificSlots$misplaced = null;
		LocalPlayer player = Minecraft.getInstance().player;
		if (misplaced != null && player != null) {
			SlotLocks.moveMisplacedOut(player, misplaced, true);
		}
	}
}
