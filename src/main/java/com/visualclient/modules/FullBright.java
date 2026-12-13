package com.visualclient.modules;

import com.visualclient.core.Module;
import net.minecraft.client.MinecraftClient;

public class FullBright extends Module {
    private double oldGamma;

    public FullBright() {
        super("FullBright", Category.WORLD);
    }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            oldGamma = mc.options.getGamma().getValue();
            mc.options.getGamma().setValue(10.0);
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            mc.options.getGamma().setValue(oldGamma);
        }
    }
}
