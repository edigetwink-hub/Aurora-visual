package com.visualclient.render;

import com.visualclient.core.ThemeManager;
import net.minecraft.client.gui.DrawContext;

public final class Render2D {
    private Render2D() {}

    // ===== Цвета =====
    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 255, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int ra = (int) (aa + (ba - aa) * t);
        int rr = (int) (ar + (br - ar) * t);
        int rg = (int) (ag + (bg - ag) * t);
        int rb = (int) (ab + (bb - ab) * t);
        return (ra << 24) | (rr << 16) | (rg << 8) | rb;
    }

    public static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0xFFFFFF);
    }

    public static int mulAlpha(int color, float f) {
        int a = (int) (((color >>> 24) & 255) * Math.max(0f, Math.min(1f, f)));
        return (a << 24) | (color & 0xFFFFFF);
    }

    // ===== Формы =====
    private static int inset(int r, int i) {
        double dy = r - i - 0.5;
        double dx = Math.sqrt(Math.max(0.0, (double) r * r - dy * dy));
        return r - (int) Math.round(dx);
    }

    public static void drawRoundedRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        ctx.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            int in = inset(r, i);
            ctx.fill(x + in, y + i, x + w - in, y + i + 1, color);
            ctx.fill(x + in, y + h - 1 - i, x + w - in, y + h - i, color);
        }
    }

    public static void drawRoundedOutline(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 1 || h <= 1) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r <= 1) {
            ctx.fill(x, y, x + w, y + 1, color);
            ctx.fill(x, y + h - 1, x + w, y + h, color);
            ctx.fill(x, y + 1, x + 1, y + h - 1, color);
            ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
            return;
        }
        int a0 = inset(r, 0);
        ctx.fill(x + a0, y, x + w - a0, y + 1, color);
        ctx.fill(x + a0, y + h - 1, x + w - a0, y + h, color);
        for (int i = 1; i < r; i++) {
            int a = inset(r, i);
            int b = Math.max(a + 1, 1 + inset(r - 1, i - 1));
            ctx.fill(x + a, y + i, x + b, y + i + 1, color);
            ctx.fill(x + w - b, y + i, x + w - a, y + i + 1, color);
            ctx.fill(x + a, y + h - 1 - i, x + b, y + h - i, color);
            ctx.fill(x + w - b, y + h - 1 - i, x + w - a, y + h - i, color);
        }
        ctx.fill(x, y + r, x + 1, y + h - r, color);
        ctx.fill(x + w - 1, y + r, x + w, y + h - r, color);
    }

    /** Скругленная панель с заливкой и тонкой рамкой. */
    public static void drawPanel(DrawContext ctx, int x, int y, int w, int h, int r, int fill, int border) {
        drawRoundedRect(ctx, x, y, w, h, r, fill);
        drawRoundedOutline(ctx, x, y, w, h, r, border);
    }

    public static void drawCircle(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            ctx.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
        }
    }

    /** Мягкое свечение вокруг прямоугольника. */
    public static void drawGlow(DrawContext ctx, int x, int y, int w, int h, int r, int color, int spread) {
        int layerAlpha = Math.max(1, ((color >>> 24) & 255) / Math.max(1, spread));
        for (int k = spread; k >= 1; k--) {
            drawRoundedRect(ctx, x - k, y - k, w + k * 2, h + k * 2, r + k, withAlpha(color, layerAlpha));
        }
    }

    /** Переключатель (как в макете). anim: 0 = выкл, 1 = вкл. Размер 24x12. */
    public static void drawSwitch(DrawContext ctx, int x, int y, float anim) {
        int track = lerpColor(ThemeManager.switchOff(), ThemeManager.accent(), anim);
        drawRoundedRect(ctx, x, y, 24, 12, 6, track);
        int knobX = x + 6 + Math.round(anim * 12f);
        drawCircle(ctx, knobX, y + 6, 4, 0xFFFFFFFF);
    }

    public static void hLine(DrawContext ctx, int x1, int x2, int y, int color) {
        ctx.fill(x1, y, x2, y + 1, color);
    }

    public static void vLine(DrawContext ctx, int x, int y1, int y2, int color) {
        ctx.fill(x, y1, x + 1, y2, color);
    }
}
