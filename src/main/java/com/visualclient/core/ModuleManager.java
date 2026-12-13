package com.visualclient.core;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public static final List<Module> modules = new ArrayList<>();

    public static void init() {
        // Render
        modules.add(new Module("ESP", Module.Category.RENDER) {});
        modules.add(new Module("Chams", Module.Category.RENDER) {});
        modules.add(new Module("Tracers", Module.Category.RENDER) {});
        modules.add(new Module("Skeleton", Module.Category.RENDER) {});
        
        // Player
        modules.add(new Module("ViewModel", Module.Category.PLAYER) {});
        modules.add(new Module("ChinaHat", Module.Category.PLAYER) {});
        modules.add(new Module("SwingAnim", Module.Category.PLAYER) {});
        
        // World
        modules.add(new Module("FullBright", Module.Category.WORLD) {});
        modules.add(new Module("CustomFog", Module.Category.WORLD) {});
        modules.add(new Module("Ambience", Module.Category.WORLD) {});
        
        // Misc
        modules.add(new Module("FreeLook", Module.Category.MISC) {});
        modules.add(new Module("Zoom", Module.Category.MISC) {});
        modules.add(new Module("AspectRatio", Module.Category.MISC) {});
    }
}
