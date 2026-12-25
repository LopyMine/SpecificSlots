package net.lopymine.specificslots.mixin;

//? if <26.4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import java.util.*;
import net.lopymine.specificslots.render.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.*;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {

	@Shadow
	@Nullable
	protected Slot hoveredSlot;

	@Shadow
	@Final
	protected T menu;

	protected AbstractContainerScreenMixin(Component title) {
		super(title);
	}

	@Inject(at = @At("HEAD"), method = "extractSlot")
	//? if >=1.21.6 {
	private void renderSlotShadow(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
	//?} else {
	/*private void renderSlotShadow(GuiGraphicsExtractor graphics, Slot slot, CallbackInfo ci) {
	*///?}
		SlotOverlayRenderer.renderContainerSlot(graphics, this, slot, slot.x, slot.y);
	}

	//? if >=1.21.6 {
	@ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;getNoItemIcon()Lnet/minecraft/resources/Identifier;"), method = "extractSlot")
	private Identifier replaceEmptyIcon(Identifier original, @Local(argsOnly = true) Slot slot) {
	//?} else {
	/*@ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;getNoItemIcon()Lcom/mojang/datafixers/util/Pair;"), method = "extractSlot")
	private Pair<Identifier, Identifier> replaceEmptyIcon(Pair<Identifier, Identifier> original, @Local(argsOnly = true) Slot slot) {
	*///?}
		return SlotOverlayRenderer.replacesEmptyIcon(this, slot) ? null : original;
	}

	@ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getTooltipFromContainerItem(Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"), method = "extractTooltip")
	private List<Component> addExpectedItemLines(List<Component> original) {
		return SlotTooltips.addExpectedItemLines(original, this.hoveredSlot);
	}

	@Inject(at = @At("RETURN"), method = "extractTooltip")
	private void renderReservedSlotTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
		List<Component> lines = SlotTooltips.getReservedSlotLines(this.hoveredSlot, this.menu.getCarried());
		if (lines != null) {
			//? if >=1.21.6 {
			graphics.setTooltipForNextFrame(this.font, lines, Optional.empty(), mouseX, mouseY);
			//?} else {
			/*graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
			*///?}
		}
	}
}
//?}
