package com.visualclient.core;

import com.visualclient.ui.hud.Notifications;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public enum Category {
        RENDER("Visuals"), PLAYER("Player"), WORLD("World"), MISC("Utilities");

        private final String display;
        Category(String display) { this.display = display; }
        public String display() { return display; }
    }

    private final String name;
    private final Category category;
    private boolean enabled;
    private int keyBind = 0; // 0 = нет бинда
    private boolean holdMode = false; // true = активен, пока зажата клавиша
    private boolean keyDown = false;
    private float anim = 0f; // для анимации переключателя
    private final List<Setting<?>> settings = new ArrayList<>();

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
        if (!holdMode) Notifications.push(name, enabled);
    }

    public void toggle() { setEnabled(!enabled); }
    public int getKeyBind() { return keyBind; }
    public void setKeyBind(int key) { this.keyBind = key; }
    public boolean isHoldMode() { return holdMode; }
    protected void setHoldMode(boolean holdMode) { this.holdMode = holdMode; }
    public boolean isKeyDown() { return keyDown; }
    public void setKeyDown(boolean keyDown) { this.keyDown = keyDown; }
    public float getAnim() { return anim; }
    public void setAnim(float anim) { this.anim = anim; }
    public List<Setting<?>> getSettings() { return settings; }
    protected void addSetting(Setting<?> setting) { settings.add(setting); }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
