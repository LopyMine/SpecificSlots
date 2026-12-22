package net.lopymine.specificslots.gui.widget;

import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public class PercentSlider extends AbstractSliderButton {

	private final String key;
	private final float min;
	private final PercentConsumer onChange;

	public PercentSlider(int x, int y, int width, String key, float min, float value, PercentConsumer onChange) {
		super(x, y, width, 20, Component.empty(), Math.max(0.0F, Math.min(1.0F, (value - min) / (1.0F - min))));
		this.key      = key;
		this.min      = min;
		this.onChange = onChange;
		this.updateMessage();
	}

	private float getPercent() {
		return Math.round((this.min + this.value * (1.0F - this.min)) * 100.0) / 100.0F;
	}

	@Override
	protected void updateMessage() {
		this.setMessage(SpecificSlots.text(this.key, Math.round(this.getPercent() * 100.0F)));
	}

	@Override
	protected void applyValue() {
		this.onChange.accept(this.getPercent());
	}

	@FunctionalInterface
	public interface PercentConsumer {

		void accept(float value);

	}
}
