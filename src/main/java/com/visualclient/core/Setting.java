package com.visualclient.core;

public class Setting<T> {
    private final String name;
    private T value;
    private final T min, max;

    public Setting(String name, T defaultValue) {
        this(name, defaultValue, null, null);
    }

    public Setting(String name, T defaultValue, T min, T max) {
        this.name = name;
        this.value = defaultValue;
        this.min = min;
        this.max = max;
    }

    public String getName() { return name; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }
    public T getMin() { return min; }
    public T getMax() { return max; }
}
