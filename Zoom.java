package com.visualclient.modules;

import com.visualclient.core.Module;
import com.visualclient.core.Setting;
import net.minecraft.client.MinecraftClient;

public class Zoom extends Module {
    private int oldFov = 70;
    // Ванильный FOV допускает значения только 30..110
    public final Setting<Double> zoomFov = new Setting<>("FOV", 30.0, 30.0, 110.0);

    public Zoom() {
        super("Zoom", Category.MISC);
        setHoldMode(true);
        addSetting(zoomFov);
    }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            oldFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(zoomFov.getValue().intValue());
        }
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            mc.options.getFov().setValue(zoomFov.getValue().intValue());
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            mc.options.getFov().setValue(oldFov);
        }
    }
}
