package com.visualclient.ui.hud;

import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Список включенных модулей (справа). */
public class ArrayListHud extends HudElement {
    private static final int ROW = 16;
    private static final int GAP = 2;

    private final List<String> names = new ArrayList<>();

    public ArrayListHud() { super("ArrayList", true); }

    private void collect(boolean editing) {
        names.clear();
        for (Module m : ModuleManager.modules) {
            if (m.isEnabled()) names.add(m.getName());
        }
        if (names.isEmpty() && editing) {
            names.add("FullBright");
            names.add("Zoom");
        }
        names.sort(Comparator.comparingInt((String s) -> -Fonts.width(s, true)));
    }

    @Override
    protected void measure(MinecraftClient mc, boolean editing) {
        collect(editing);
        int max = 40;
        for (String n : names) max = Math.max(max, Fonts.width(n, true) + 20);
        w = max;
        h = Math.max(ROW, names.size() * (ROW + GAP) - GAP);
    }

    @Override
    protected boolean visible(MinecraftClient mc) { return !names.isEmpty(); }

    @Override
    protected void defaultPosition(int sw, int sh) {
        x = sw - 10;
        y = 44;
    }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int px, int py, boolean editing) {
        int y = py;
        for (String n : names) {
            int rw = Fonts.width(n, true) + 20;
            int rx = px + w - rw;
            Render2D.drawRoundedRect(ctx, rx, y, rw, ROW, 5, ThemeManager.panel());
            Render2D.drawRoundedRect(ctx, rx + rw - 4, y + 3, 2, ROW - 6, 1, ThemeManager.accent());
            Fonts.draw(ctx, n, rx + 8, Fonts.textY(y, ROW), ThemeManager.text(), true);
            y += ROW + GAP;
        }
    }
}
