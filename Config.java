package com.visualclient.core;

import com.visualclient.VisualClient;
import com.visualclient.ui.hud.HudElement;
import com.visualclient.ui.hud.HudManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Сохранение настроек: config/auroraclient.properties */
public final class Config {
    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("auroraclient.properties");
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("theme", ThemeManager.getTheme().name());
        for (Module m : ModuleManager.modules) {
            p.setProperty("mod." + m.getName() + ".bind", String.valueOf(m.getKeyBind()));
            for (Setting<?> s : m.getSettings()) {
                p.setProperty("mod." + m.getName() + ".set." + s.getName(), String.valueOf(s.getValue()));
            }
        }
        for (HudElement e : HudManager.elements) {
            if (!e.placed) continue;
            p.setProperty("hud." + e.name + ".x", String.valueOf(e.x));
            p.setProperty("hud." + e.name + ".y", String.valueOf(e.y));
        }
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Aurora Visual");
        } catch (IOException ex) {
            VisualClient.LOGGER.warn("Не удалось сохранить конфиг", ex);
        }
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException ex) {
            VisualClient.LOGGER.warn("Не удалось прочитать конфиг", ex);
            return;
        }
        try {
            ThemeManager.setTheme(ThemeManager.Theme.valueOf(p.getProperty("theme", "DARK")));
        } catch (Exception ignored) {
        }
        for (Module m : ModuleManager.modules) {
            String bind = p.getProperty("mod." + m.getName() + ".bind");
            if (bind != null) {
                try { m.setKeyBind(Integer.parseInt(bind)); } catch (NumberFormatException ignored) {}
            }
            for (Setting<?> s : m.getSettings()) {
                String v = p.getProperty("mod." + m.getName() + ".set." + s.getName());
                if (v != null) s.load(v);
            }
        }
        for (HudElement e : HudManager.elements) {
            String x = p.getProperty("hud." + e.name + ".x");
            String y = p.getProperty("hud." + e.name + ".y");
            if (x != null && y != null) {
                try {
                    e.x = Float.parseFloat(x);
                    e.y = Float.parseFloat(y);
                    e.placed = true;
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }
}
