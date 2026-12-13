package com.visualclient.modules;

import com.visualclient.core.Module;
import com.visualclient.core.Setting;
import net.minecraft.client.MinecraftClient;

public class Ambience extends Module {
    public final Setting<String> timeSetting = new Setting<>("Time", "Day");
    public final Setting<String> weatherSetting = new Setting<>("Weather", "Clear");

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
            long timeToSet = 1000L;
            if (time.equals("Day")) timeToSet = 1000L;
            else if (time.equals("Noon")) timeToSet = 6000L;
            else if (time.equals("Night")) timeToSet = 13000L;
            else if (time.equals("Midnight")) timeToSet = 18000L;
            
            // Правильный метод для 1.21.11
            mc.world.getLevelProperties().setTimeOfDay(timeToSet);

            String weather = weatherSetting.getValue();
            if (weather.equals("Rain")) {
                mc.world.setRainGradient(1.0f);
                mc.world.setThunderGradient(0.0f);
            } else if (weather.equals("Thunder")) {
                mc.world.setRainGradient(1.0f);
                mc.world.setThunderGradient(1.0f);
            } else if (weather.equals("Clear")) {
                mc.world.setRainGradient(0.0f);
                mc.world.setThunderGradient(0.0f);
            }
        }
    }
}
