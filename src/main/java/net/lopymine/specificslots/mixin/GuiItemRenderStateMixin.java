package net.lopymine.specificslots.mixin;

//? if >=1.21.6 {
import net.lopymine.specificslots.utils.mixin.GhostItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.*;

@Mixin(GuiItemRenderState.class)
public class GuiItemRenderStateMixin implements GhostItemRenderState {

	@Unique
	private int ghostColor;

	@Override
	public int specificSlots$getGhostColor() {
		return this.ghostColor;
	}

	@Override
	public void specificSlots$setGhostColor(int color) {
		this.ghostColor = color;
	}
}
//?}
