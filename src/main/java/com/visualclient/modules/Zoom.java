package com.visualclient.modules;

import com.visualclient.core.Module;
import com.visualclient.core.Setting;
import net.minecraft.client.MinecraftClient;

public class Zoom extends Module {
    private double oldFov;
    public final Setting<Double> zoomFov = new Setting<>("FOV", 30.0, 10.0, 70.0);

    public Zoom() {
        super("Zoom", Category.MISC);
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
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            mc.options.getFov().setValue((int) oldFov);
        }
    }
}
