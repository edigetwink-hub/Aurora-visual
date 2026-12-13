package com.visualclient.core;

import com.visualclient.modules.*;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public static final List<Module> modules = new ArrayList<>();

    public static void init() {
        modules.add(new ESP());
        modules.add(new Tracers());
        modules.add(new ChinaHat());
        modules.add(new ViewModel());
        modules.add(new FullBright());
        modules.add(new Ambience());
        modules.add(new Zoom());
        modules.add(new FreeLook());
    }

    @SuppressWarnings("unchecked")
    public static <T extends Module> T get(Class<T> type) {
        for (Module m : modules) {
            if (type.isInstance(m)) return (T) m;
        }
        return null;
    }
}
