package net.lopymine.specificslots.mixin;

//? if >=26.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.lopymine.specificslots.render.SlotTooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.components.inventory.SlotWidget$TooltipProvider$WithDefaultFilledSlot")
public class SlotTooltipProviderMixin {

	@ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;getTooltipFromItem(Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"), method = "forFilledSlot")
	private List<Component> addExpectedItemLines(List<Component> original, @Local(argsOnly = true) Slot slot) {
		return SlotTooltips.addExpectedItemLines(original, slot);
	}
}
*///?}
