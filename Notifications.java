package com.visualclient.ui.hud;

import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Render2D;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Плашки сверху по центру: "FullBright ON". */
public final class Notifications {
    private static final long LIFE = 2200L;

    private static final class Entry {
        final String text;
        final boolean on;
        final long time;
        Entry(String text, boolean on, long time) { this.text = text; this.on = on; this.time = time; }
    }

    private static final List<Entry> entries = new ArrayList<>();

    private Notifications() {}

    public static void push(String name, boolean on) {
        entries.removeIf(e -> e.text.equals(name));
        entries.add(new Entry(name, on, System.currentTimeMillis()));
        while (entries.size() > 4) entries.remove(0);
    }

    public static void render(DrawContext ctx, int sw) {
        long now = System.currentTimeMillis();
        entries.removeIf(e -> now - e.time > LIFE);
        int i = 0;
        for (Entry e : entries) {
            long age = now - e.time;
            float fade = 1f;
            if (age < 180) fade = age / 180f;
            else if (age > LIFE - 300) fade = (LIFE - age) / 300f;
            fade = Math.max(0f, Math.min(1f, fade));
            if (fade < 0.05f) { i++; continue; }

            String status = e.on ? "ON" : "OFF";
            int nameW = Fonts.width(e.text, true);
            int statusW = Fonts.width(status, true);
            int w = 12 + 8 + 6 + nameW + 8 + statusW + 12;
            int h = 22;
            int x = (sw - w) / 2;
            int y = 8 + i * 26 - (int) ((1f - fade) * 6);

            Render2D.drawPanel(ctx, x, y, w, h, 11,
                    Render2D.mulAlpha(ThemeManager.panel(), fade),
                    Render2D.mulAlpha(ThemeManager.border(), fade));
            int dot = e.on ? ThemeManager.accent() : ThemeManager.textDim();
            Render2D.drawCircle(ctx, x + 14, y + h / 2, 3, Render2D.mulAlpha(dot, fade));
            int ty = Fonts.textY(y, h);
            Fonts.draw(ctx, e.text, x + 26, ty, Render2D.mulAlpha(ThemeManager.text(), fade), true);
            Fonts.draw(ctx, status, x + 26 + nameW + 8, ty, Render2D.mulAlpha(dot, fade), true);
            i++;
        }
    }
}
