package dev.crystalfps;

/** A numeric setting. Toggles are stored as 0 or 1. */
public final class Setting {
    public final String name;
    public final boolean toggle;
    public final double min, max, step;
    private double value;

    private Setting(String name, boolean toggle, double value, double min, double max, double step) {
        this.name = name;
        this.toggle = toggle;
        this.value = value;
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public static Setting flag(String name, boolean on) {
        return new Setting(name, true, on ? 1 : 0, 0, 1, 1);
    }

    public static Setting range(String name, double value, double min, double max, double step) {
        return new Setting(name, false, value, min, max, step);
    }

    public double get() { return value; }

    public boolean on() { return value >= 0.5; }

    public void set(double v) {
        if (Double.isNaN(v)) return;
        double snapped = min + Math.round((v - min) / step) * step;
        value = Math.max(min, Math.min(max, snapped));
    }
}
