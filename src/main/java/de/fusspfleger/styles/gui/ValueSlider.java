package de.fusspfleger.styles.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;

public class ValueSlider extends AbstractSliderButton {

    private final String label;
    private final String suffix;
    private final double min;
    private final double max;
    private final DoubleConsumer onChange;

    public ValueSlider(int x, int y, int w, int h, String label, double min, double max,
                       double current, String suffix, DoubleConsumer onChange) {
        super(x, y, w, h, Component.empty(), (clamp(current, min, max) - min) / (max - min));
        this.label = label;
        this.suffix = suffix;
        this.min = min;
        this.max = max;
        this.onChange = onChange;
        this.updateMessage();
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private int real() {
        return (int) Math.round(min + this.value * (max - min));
    }

    @Override
    protected void updateMessage() {
        if (this.label == null) {
            return;
        }
        this.setMessage(Component.literal(label + ": " + real() + suffix));
    }

    @Override
    protected void applyValue() {
        this.onChange.accept(real());
    }
}
