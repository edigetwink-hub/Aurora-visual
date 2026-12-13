package com.visualclient.ui.hud;

import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Icons;
import com.visualclient.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

/** Плашка-таблетка сверху справа: логотип | ник | пинг | FPS. */
public class Watermark extends HudElement {
    private static final int PAD = 12;
    private static final int SEP = 17;

    private String user = "Player";
    private String ping = "0";
    private String fps = "0";

    public Watermark() { super("Watermark", true); }

    @Override
    protected void measure(MinecraftClient mc, boolean editing) {
        user = mc.player != null ? mc.player.getName().getString() : "Player";
        int p = 0;
        if (mc.player != null && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) p = entry.getLatency();
        }
        ping = String.valueOf(p);
        fps = String.valueOf(mc.getCurrentFps());
        int wUser = Fonts.width(user, true);
        int wPing = Fonts.width(ping, true) + Fonts.width(" ms", false);
        int wFps = Fonts.width(fps, true) + Fonts.width(" FPS", false);
        w = PAD + 11 + SEP + (12 + 5 + wUser) + SEP + wPing + SEP + wFps + PAD;
        h = 24;
    }

    @Override
    protected boolean visible(MinecraftClient mc) { return mc.player != null; }

    @Override
    protected void defaultPosition(int sw, int sh) {
        x = sw - 10;
        y = 10;
    }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int px, int py, boolean editing) {
        Render2D.drawPanel(ctx, px, py, w, h, h / 2, ThemeManager.panel(), ThemeManager.border());
        int ty = Fonts.textY(py, h);
        int cx = px + PAD;
        Icons.wave(ctx, cx + 5, py + h / 2, ThemeManager.accent());
        cx += 11;
        sep(ctx, cx, py);
        cx += SEP;

        Icons.head(ctx, cx, py + (h - 12) / 2, 12);
        cx += 12 + 5;
        Fonts.draw(ctx, user, cx, ty, ThemeManager.text(), true);
        cx += Fonts.width(user, true);
        sep(ctx, cx, py);
        cx += SEP;

        Fonts.draw(ctx, ping, cx, ty, ThemeManager.text(), true);
        cx += Fonts.width(ping, true);
        Fonts.draw(ctx, " ms", cx, ty, ThemeManager.textDim(), false);
        cx += Fonts.width(" ms", false);
        sep(ctx, cx, py);
        cx += SEP;

        Fonts.draw(ctx, fps, cx, ty, ThemeManager.text(), true);
        cx += Fonts.width(fps, true);
        Fonts.draw(ctx, " FPS", cx, ty, ThemeManager.textDim(), false);
    }

    private void sep(DrawContext ctx, int cx, int py) {
        Render2D.vLine(ctx, cx + 8, py + 7, py + h - 7, ThemeManager.border());
    }
}
