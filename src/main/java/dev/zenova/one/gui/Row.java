package dev.zenova.one.gui;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.DoubleFunction;
import java.util.function.Supplier;

/** One line in a settings card. */
public final class Row {
    public enum Type { TOGGLE, SLIDER, BUTTON, INFO }

    public final Type type;
    public final String label;
    // toggle
    public BooleanSupplier getBool;
    public Consumer<Boolean> setBool;
    // slider
    public double min, max, step;
    public DoubleSupplier getNum;
    public DoubleConsumer setNum;
    public DoubleFunction<String> fmt = v -> String.format("%.2f", v);
    // button / info
    public Runnable action;
    public Supplier<String> text = () -> "";
    // animation state
    float knob = -1f;

    private Row(Type t, String label) { this.type = t; this.label = label; }

    public static Row toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        Row r = new Row(Type.TOGGLE, label); r.getBool = get; r.setBool = set; return r;
    }

    public static Row slider(String label, double min, double max, double step, DoubleSupplier get,
                             DoubleConsumer set, DoubleFunction<String> fmt) {
        Row r = new Row(Type.SLIDER, label);
        r.min = min; r.max = max; r.step = step; r.getNum = get; r.setNum = set; r.fmt = fmt;
        return r;
    }

    public static Row button(String label, Supplier<String> buttonText, Runnable action) {
        Row r = new Row(Type.BUTTON, label); r.text = buttonText; r.action = action; return r;
    }

    public static Row info(String label, Supplier<String> value) {
        Row r = new Row(Type.INFO, label); r.text = value; return r;
    }
}
