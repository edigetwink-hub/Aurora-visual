package com.visualclient.modules;

import com.visualclient.core.Module;
import com.visualclient.core.Setting;

public class ChinaHat extends Module {
    public final Setting<String> hatType = Setting.mode("Type", "China", "China", "Halo");

    public ChinaHat() {
        super("ChinaHat", Category.PLAYER);
        addSetting(hatType);
    }
}
