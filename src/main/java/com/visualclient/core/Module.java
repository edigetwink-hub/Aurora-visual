package com.visualclient.core;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public enum Category { RENDER, PLAYER, WORLD, MISC }

    private final String name;
    private final Category category;
    private boolean enabled;
    private int keyBind = 0; // 0 = НЕТ БИНДА
    private boolean expanded = false;
    private final List<Setting<?>> settings = new ArrayList<>();

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; if (enabled) onEnable(); else onDisable(); }
    public void toggle() { setEnabled(!enabled); }
    public int getKeyBind() { return keyBind; }
    public void setKeyBind(int key) { this.keyBind = key; }
    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
    public List<Setting<?>> getSettings() { return settings; }
    protected void addSetting(Setting<?> setting) { settings.add(setting); }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
