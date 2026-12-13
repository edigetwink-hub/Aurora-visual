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
            // Время
            String time = timeSetting.getValue();
            if (time.equals("Day")) mc.world.setTimeOfDay(1000);
            else if (time.equals("Noon")) mc.world.setTimeOfDay(6000);
            else if (time.equals("Night")) mc.world.setTimeOfDay(13000);
            else if (time.equals("Midnight")) mc.world.setTimeOfDay(18000);

            // Погода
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
