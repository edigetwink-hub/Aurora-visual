package com.visualclient.modules;

import com.visualclient.core.Module;
import net.minecraft.client.MinecraftClient;

public class FullBright extends Module {
    public FullBright() { super("FullBright", Category.WORLD); }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            mc.options.getGamma().setValue(10.0); // Всегда держит яркость
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) mc.options.getGamma().setValue(1.0);
    }
}
