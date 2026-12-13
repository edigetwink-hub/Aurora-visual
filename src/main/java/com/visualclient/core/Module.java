package com.visualclient.core;

public abstract class Module {
    public enum Category {
        RENDER, PLAYER, WORLD, MISC
    }

    private final String name;
    private final Category category;
    private boolean enabled;
    private int keyBind = 0; // 0 = не назначена

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public int getKeyBind() { return keyBind; }
    public void setKeyBind(int key) { this.keyBind = key; }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    public void onEnable() {}
    public void onDisable() {}
}
