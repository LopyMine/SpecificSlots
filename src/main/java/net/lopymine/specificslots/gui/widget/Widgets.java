package net.lopymine.specificslots.gui.widget;

import net.minecraft.client.gui.components.AbstractWidget;

public final class Widgets {

	private Widgets() {
	}

	public static boolean isVisible(AbstractWidget widget) {
		//? if >=26.4 {
		/*return widget.isVisible();
		*///?} else {
		return widget.visible;
		//?}
	}

	public static void setVisible(AbstractWidget widget, boolean visible) {
		//? if >=26.4 {
		/*widget.setVisible(visible);
		*///?} else {
		widget.visible = visible;
		//?}
	}
}
