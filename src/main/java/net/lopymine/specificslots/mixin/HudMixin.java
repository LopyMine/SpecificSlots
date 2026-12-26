package net.lopymine.specificslots.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.gui.*;
import net.lopymine.specificslots.render.SlotOverlayRenderer;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {

	@Unique
	private int hotbarSlotIndex;

	//? if >=26.4 {
	/*@Inject(at = @At("HEAD"), method = "extractItemHotbar")
	private void resetHotbarSlotIndex(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		this.hotbarSlotIndex = 0;
	}

	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", ordinal = 0), method = "extractItemHotbar")
	private void renderHotbarShadow(Hud instance, GuiGraphicsExtractor graphics, int x, int y, Player player, ItemStack itemStack, int seed, Operation<Void> original) {
		SlotOverlayRenderer.renderHotbarSlot(graphics, this.hotbarSlotIndex++, itemStack, x, y);
		original.call(instance, graphics, x, y, player, itemStack, seed);
	}

	@Inject(at = @At("HEAD"), method = "extractCrosshair", cancellable = true)
	private void hideCrosshairUnderProfileScreens(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		this.hideCrosshair(ci);
	}
	*///?} elif >=1.20.5 {
	@Inject(at = @At("HEAD"), method = "extractItemHotbar")
	private void resetHotbarSlotIndex(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		this.hotbarSlotIndex = 0;
	}

	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", ordinal = 0), method = "extractItemHotbar")
	private void renderHotbarShadow(Hud instance, GuiGraphicsExtractor graphics, int x, int y, DeltaTracker deltaTracker, Player player, ItemStack itemStack, int seed, Operation<Void> original) {
		SlotOverlayRenderer.renderHotbarSlot(graphics, this.hotbarSlotIndex++, itemStack, x, y);
		original.call(instance, graphics, x, y, deltaTracker, player, itemStack, seed);
	}

	@Inject(at = @At("HEAD"), method = "extractCrosshair", cancellable = true)
	private void hideCrosshairUnderProfileScreens(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		this.hideCrosshair(ci);
	}
	//?} else {
	/*@Inject(at = @At("HEAD"), method = "renderHotbar")
	private void resetHotbarSlotIndex(float partialTick, GuiGraphicsExtractor graphics, CallbackInfo ci) {
		this.hotbarSlotIndex = 0;
	}

	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIFLnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", ordinal = 0), method = "renderHotbar")
	private void renderHotbarShadow(Hud instance, GuiGraphicsExtractor graphics, int x, int y, float partialTick, Player player, ItemStack itemStack, int seed, Operation<Void> original) {
		SlotOverlayRenderer.renderHotbarSlot(graphics, this.hotbarSlotIndex++, itemStack, x, y);
		original.call(instance, graphics, x, y, partialTick, player, itemStack, seed);
	}

	@Inject(at = @At("HEAD"), method = "extractCrosshair", cancellable = true)
	private void hideCrosshairUnderProfileScreens(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		this.hideCrosshair(ci);
	}
	*///?}

	@Unique
	private void hideCrosshair(CallbackInfo ci) {
		Screen screen = ScreenUtils.current();
		if (screen instanceof ProfileCarouselScreen || screen instanceof ProfileEditorScreen || screen instanceof ShadowTuningScreen || screen instanceof ColorPickerScreen) {
			ci.cancel();
		}
	}
}
