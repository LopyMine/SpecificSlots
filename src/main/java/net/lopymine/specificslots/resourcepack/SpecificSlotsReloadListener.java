package net.lopymine.specificslots.resourcepack;

import java.util.concurrent.Executor;
import net.lopymine.mossylib.reload.AbstractResourceReloadListener;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.render.GhostItemRenderer;
import net.lopymine.specificslots.shadow.ShadowTextures;
import net.minecraft.server.packs.resources.*;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;

public class SpecificSlotsReloadListener extends AbstractResourceReloadListener {

	@Override
	public String getModId() {
		return SpecificSlots.MOD_ID;
	}

	@Override
	protected void reloadStuff(PreparationBarrier synchronizer, ResourceManager manager, Executor prepareExecutor, Executor applyExecutor) {
		ShadowTextures.getInstance().invalidate();
		GhostItemRenderer.clearCache();
	}
}
