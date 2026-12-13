package com.visualclient.modules;

import com.visualclient.core.Module;
import com.visualclient.core.Setting;
import net.minecraft.client.MinecraftClient;

public class Ambience extends Module {
    public final Setting<String> timeSetting = Setting.mode("Time", "Day", "Day", "Noon", "Night", "Midnight");
    public final Setting<String> weatherSetting = Setting.mode("Weather", "Clear", "Clear", "Rain", "Thunder");

    public Ambience() {
        super("Ambience", Category.WORLD);
        addSetting(timeSetting);
        addSetting(weatherSetting);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) {
            String time = timeSetting.getValue();
            long t = time.equals("Day") ? 1000L : time.equals("Noon") ? 6000L : time.equals("Night") ? 13000L : 18000L;
            mc.world.getLevelProperties().setTimeOfDay(t);

            String w = weatherSetting.getValue();
            if (w.equals("Rain")) { mc.world.setRainGradient(1.0f); mc.world.setThunderGradient(0.0f); }
            else if (w.equals("Thunder")) { mc.world.setRainGradient(1.0f); mc.world.setThunderGradient(1.0f); }
            else { mc.world.setRainGradient(0.0f); mc.world.setThunderGradient(0.0f); }
        }
    }
}
