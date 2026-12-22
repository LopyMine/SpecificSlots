package net.lopymine.specificslots.modmenu;

import net.lopymine.mossylib.modmenu.AbstractModMenuIntegration;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.yacl.YACLConfigurationScreen;
import net.minecraft.client.gui.screens.Screen;

public class ModMenuIntegration extends AbstractModMenuIntegration {

	@Override
	protected String getModId() {
		return SpecificSlots.MOD_ID;
	}

	@Override
	protected Screen createConfigScreen(Screen parent) {
		return YACLConfigurationScreen.createScreen(parent);
	}
}
