package net.lopymine.specificslots.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.lopymine.specificslots.inventory.SlotLocks;
import net.lopymine.specificslots.shadow.ShadowTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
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

	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"), method = "handleKeybinds")
	private void keepLockedSlots(ClientPacketListener listener, Packet<?> packet, Operation<Void> original) {
		LocalPlayer player = Minecraft.getInstance().player;
		boolean swap = packet instanceof ServerboundPlayerActionPacket action && action.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND;
		if (!swap || player == null || !SlotLocks.isOffHandSwapBlocked(player)) {
			original.call(listener, packet);
		}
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
