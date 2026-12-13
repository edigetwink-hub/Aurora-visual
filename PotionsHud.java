package com.visualclient.ui.hud;

import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Icons;
import com.visualclient.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.List;

/** Панель "Potions": активные эффекты и время. */
public class PotionsHud extends HudElement {
    private static final int ROW = 20;
    private static final int HEADER = 28;

    private static final class Row {
        final String name; final String time; final int color;
        Row(String name, String time, int color) { this.name = name; this.time = time; this.color = color; }
    }

    private final List<Row> rows = new ArrayList<>();

    public PotionsHud() { super("Potions", true); }

    private static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }

    private static String time(int ticks) {
        int s = ticks / 20;
        if (s >= 3600) return (s / 3600) + "h" + ((s % 3600) / 60) + "m";
        if (s >= 60) return (s / 60) + "m" + (s % 60) + "s";
        return s + "s";
    }

    private void collect(MinecraftClient mc, boolean editing) {
        rows.clear();
        if (mc.player != null) {
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                String name = e.getEffectType().value().getName().getString();
                if (e.getAmplifier() > 0) name += " " + roman(e.getAmplifier() + 1);
                String t = e.isInfinite() ? "inf" : time(e.getDuration());
                rows.add(new Row(name, t, 0xFF000000 | e.getEffectType().value().getColor()));
            }
        }
        if (rows.isEmpty() && editing) {
            rows.add(new Row("Speed II", "1m4s", 0xFF7CAFC6));
            rows.add(new Row("Strength", "3s", 0xFF932423));
        }
    }

    @Override
    protected void measure(MinecraftClient mc, boolean editing) {
        collect(mc, editing);
        int max = Fonts.width("Potions", true) + 30;
        for (Row r : rows) max = Math.max(max, 14 + Fonts.width(r.name, true) + 14 + Fonts.width(r.time, true) + 10 + 8);
        w = Math.max(120, max);
        h = HEADER + rows.size() * ROW + (rows.isEmpty() ? 0 : 6);
    }

    @Override
    protected boolean visible(MinecraftClient mc) { return !rows.isEmpty(); }

    @Override
    protected void defaultPosition(int sw, int sh) {
        x = sw - 10;
        y = sh - h - 40;
    }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int px, int py, boolean editing) {
        Render2D.drawPanel(ctx, px, py, w, h, 8, ThemeManager.panel(), ThemeManager.border());
        Icons.wave(ctx, px + 18, py + 14, ThemeManager.accent());
        Fonts.draw(ctx, "Potions", px + 30, Fonts.textY(py, 28), ThemeManager.text(), true);

        int y = py + HEADER;
        for (Row r : rows) {
            Render2D.drawRoundedRect(ctx, px + 8, y + 3, 2, ROW - 6, 1, r.color);
            Fonts.draw(ctx, r.name, px + 16, Fonts.textY(y, ROW), ThemeManager.textMid(), true);
            int tw = Fonts.width(r.time, true) + 10;
            int tx = px + w - 8 - tw;
            Render2D.drawRoundedRect(ctx, tx, y + 3, tw, ROW - 6, 4, ThemeManager.card());
            Fonts.draw(ctx, r.time, tx + 5, Fonts.textY(y, ROW), ThemeManager.text(), true);
            y += ROW;
        }
    }
}
