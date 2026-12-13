package com.visualclient.modules;

import com.visualclient.core.Module;
import com.visualclient.core.Setting;

public class ViewModel extends Module {
    public final Setting<Double> x = new Setting<>("X", 0.0, -1.0, 1.0);
    public final Setting<Double> y = new Setting<>("Y", 0.0, -1.0, 1.0);
    public final Setting<Double> z = new Setting<>("Z", 0.0, -1.0, 1.0);

    public ViewModel() {
        super("ViewModel", Category.PLAYER);
        addSetting(x);
        addSetting(y);
        addSetting(z);
    }
}
