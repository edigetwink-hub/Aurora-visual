package com.visualclient.core;

import com.visualclient.modules.*;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public static final List<Module> modules = new ArrayList<>();

    public static void init() {
        modules.add(new ESP());
        modules.add(new FullBright());
        modules.add(new Ambience());
        modules.add(new Zoom());
        modules.add(new ChinaHat());
        
        // Пустышки для вида
        modules.add(new Module("Tracers", Module.Category.RENDER) {});
        modules.add(new Module("ViewModel", Module.Category.PLAYER) {});
        modules.add(new Module("FreeLook", Module.Category.MISC) {});
    }
}
