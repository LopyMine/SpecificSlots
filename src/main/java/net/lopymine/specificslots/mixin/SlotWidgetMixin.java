package net.lopymine.specificslots.mixin;

//? if >=26.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import java.util.List;
import net.lopymine.mossylib.utils.ScreenUtils;
import net.lopymine.specificslots.render.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {

	@Shadow
	public abstract Slot slot();

	@Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;extractSlotHighlight(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;)V", ordinal = 0, shift = At.Shift.AFTER), method = "extractWidgetRenderState")
	private void renderSlotShadow(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		AbstractWidget widget = (AbstractWidget) (Object) this;
		SlotOverlayRenderer.renderContainerSlot(graphics, ScreenUtils.current(), this.slot(), widget.getX() + 1, widget.getY() + 1);
	}

	@ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;getNoItemIcon()Lnet/minecraft/resources/Identifier;"), method = "extractWidgetRenderState")
	private Identifier replaceEmptyIcon(Identifier original) {
		return SlotOverlayRenderer.replacesEmptyIcon(ScreenUtils.current(), this.slot()) ? null : original;
	}

	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget$TooltipProvider;forSlot(Lnet/minecraft/world/inventory/Slot;)Lnet/minecraft/client/gui/components/Tooltip;"), method = "updateTooltip")
	private Tooltip addReservedSlotTooltip(SlotWidget.TooltipProvider provider, Slot slot, Operation<Tooltip> original) {
		Tooltip tooltip = original.call(provider, slot);
		if (tooltip != null) {
			return tooltip;
		}
		LocalPlayer player = Minecraft.getInstance().player;
		List<Component> lines = SlotTooltips.getReservedSlotLines(slot, player == null ? ItemStack.EMPTY : player.containerMenu.getCarried());
		return lines == null ? null : Tooltip.create(Component.empty().append(lines.get(0)).append("\n").append(lines.get(1)));
	}
}
*///?}
