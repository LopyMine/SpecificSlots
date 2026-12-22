package net.lopymine.specificslots.mixin;

import net.lopymine.specificslots.inventory.PickupSorter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

	@Inject(at = @At("HEAD"), method = "handleTakeItemEntity")
	private void rememberPickup(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!minecraft.isSameThread() || minecraft.player == null || minecraft.level == null) {
			return;
		}
		//? if >=26.4 {
		/*int itemId = packet.itemId();
		int playerId = packet.playerId();
		*///?} else {
		int itemId = packet.getItemId();
		int playerId = packet.getPlayerId();
		//?}
		if (playerId == minecraft.player.getId() && minecraft.level.getEntity(itemId) instanceof ItemEntity entity) {
			PickupSorter.getInstance().onPickup(entity.getItem());
		}
	}
}
