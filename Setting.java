package com.visualclient.core;

import java.util.Arrays;
import java.util.List;

public class Setting<T> {
    private final String name;
    private T value;
    private final T min, max;
    private final List<String> modes;

    public Setting(String name, T defaultValue) {
        this(name, defaultValue, null, null, null);
    }

    public Setting(String name, T defaultValue, T min, T max) {
        this(name, defaultValue, min, max, null);
    }

    private Setting(String name, T defaultValue, T min, T max, List<String> modes) {
        this.name = name;
        this.value = defaultValue;
        this.min = min;
        this.max = max;
        this.modes = modes;
    }

    /** Настройка-список: клик переключает по кругу. */
    public static Setting<String> mode(String name, String defaultValue, String... modes) {
        return new Setting<>(name, defaultValue, null, null, Arrays.asList(modes));
    }

    public static Setting<Boolean> bool(String name, boolean defaultValue) {
        return new Setting<>(name, defaultValue);
    }

    public String getName() { return name; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }
    public T getMin() { return min; }
    public T getMax() { return max; }
    public List<String> getModes() { return modes; }

    public boolean isBool() { return value instanceof Boolean; }
    public boolean isMode() { return modes != null && value instanceof String; }
    public boolean isNumber() { return value instanceof Number && min instanceof Number && max instanceof Number; }

    public double number() { return ((Number) value).doubleValue(); }
    public double minNumber() { return ((Number) min).doubleValue(); }
    public double maxNumber() { return ((Number) max).doubleValue(); }

    @SuppressWarnings("unchecked")
    public void setNumber(double v) {
        v = Math.max(minNumber(), Math.min(maxNumber(), v));
        if (value instanceof Integer) value = (T) Integer.valueOf((int) Math.round(v));
        else value = (T) Double.valueOf(v);
    }

    @SuppressWarnings("unchecked")
    public void toggleBool() {
        if (value instanceof Boolean b) value = (T) Boolean.valueOf(!b);
    }

    @SuppressWarnings("unchecked")
    public void cycle(int dir) {
        if (!isMode()) return;
        int idx = modes.indexOf((String) value);
        if (idx < 0) idx = 0;
        idx = Math.floorMod(idx + dir, modes.size());
        value = (T) modes.get(idx);
    }

    /** Значение в виде строки (для UI и конфига). */
    public String display() {
        if (value instanceof Double d) {
            double range = isNumber() ? maxNumber() - minNumber() : 10;
            return range > 20 ? String.valueOf(Math.round(d)) : String.format(java.util.Locale.ROOT, "%.2f", d);
        }
        return String.valueOf(value);
    }

    /** Загрузка значения из строки (из конфига). */
    @SuppressWarnings("unchecked")
    public void load(String s) {
        try {
            if (value instanceof Boolean) value = (T) Boolean.valueOf(Boolean.parseBoolean(s));
            else if (value instanceof Integer) setNumber(Integer.parseInt(s));
            else if (value instanceof Double) setNumber(Double.parseDouble(s));
            else if (value instanceof String) {
                if (modes == null || modes.contains(s)) value = (T) s;
            }
        } catch (Exception ignored) {
        }
    }
}
