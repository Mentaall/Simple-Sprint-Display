package com.sprintdisplay;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Function;

public class OptionSlider extends AbstractSliderButton {
	private final double min;
	private final double max;
	private final double stepSize;
	private final Function<Double, String> label;
	private final Consumer<Double> setter;

	public OptionSlider(int x, int y, int width, double min, double max, double stepSize, double current,
			Function<Double, String> label, Consumer<Double> setter) {
		super(x, y, width, 20, Component.empty(), (current - min) / (max - min));
		this.min = min;
		this.max = max;
		this.stepSize = stepSize;
		this.label = label;
		this.setter = setter;
		updateMessage();
	}

	private double current() {
		return Math.round((min + value * (max - min)) / stepSize) * stepSize;
	}

	@Override
	protected void updateMessage() {
		setMessage(Component.literal(label.apply(current())));
	}

	@Override
	protected void applyValue() {
		setter.accept(current());
	}
}
