package net.lopymine.specificslots.mixin;

import net.lopymine.specificslots.inventory.SlotLocks;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {

	@Unique
	@Nullable
	private boolean[] specificSlots$misplaced;

	@Inject(at = @At("HEAD"), method = "handleContainerInput(IIILnet/minecraft/world/inventory/ContainerInput;Lnet/minecraft/world/entity/player/Player;)V", cancellable = true)
	private void keepLockedSlots(int containerId, int slotId, int button, ContainerInput input, Player player, CallbackInfo ci) {
		if (SlotLocks.isClickBlocked(player, slotId, button, input)) {
			ci.cancel();
			return;
		}
		this.specificSlots$misplaced = input == ContainerInput.QUICK_MOVE ? SlotLocks.findMisplaced(player) : null;
	}

	@Inject(at = @At("RETURN"), method = "handleContainerInput(IIILnet/minecraft/world/inventory/ContainerInput;Lnet/minecraft/world/entity/player/Player;)V")
	private void freeLockedSlots(int containerId, int slotId, int button, ContainerInput input, Player player, CallbackInfo ci) {
		boolean[] misplaced = this.specificSlots$misplaced;
		this.specificSlots$misplaced = null;
		if (misplaced != null && player instanceof LocalPlayer localPlayer) {
			SlotLocks.moveMisplacedOut(localPlayer, misplaced, false);
		}
	}

	@Inject(at = @At("HEAD"), method = "useItem", cancellable = true)
	private void keepLockedArmorSlots(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		if (SlotLocks.isArmorSwapBlocked(player, player.getItemInHand(hand))) {
			cir.setReturnValue(InteractionResult.PASS);
		}
	}
}
