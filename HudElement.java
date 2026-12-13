package com.visualclient.ui.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Базовый перетаскиваемый элемент HUD. */
public abstract class HudElement {
    public final String name;
    /** true = x хранит ПРАВЫЙ край элемента (нужно для элементов, у которых меняется ширина). */
    public final boolean anchorRight;
    public float x, y;
    public boolean placed = false;
    /** Размер и позиция, посчитанные при последней отрисовке. */
    public int w, h, rx, ry;

    protected HudElement(String name, boolean anchorRight) {
        this.name = name;
        this.anchorRight = anchorRight;
    }

    protected abstract void measure(MinecraftClient mc, boolean editing);
    protected abstract boolean visible(MinecraftClient mc);
    protected abstract void defaultPosition(int sw, int sh);
    protected abstract void draw(DrawContext ctx, MinecraftClient mc, int px, int py, boolean editing);

    public final void render(DrawContext ctx, int sw, int sh, boolean editing) {
        MinecraftClient mc = MinecraftClient.getInstance();
        measure(mc, editing);
        if (!placed) {
            defaultPosition(sw, sh);
            placed = true;
        }
        if (!editing && !visible(mc)) return;
        float left = anchorRight ? x - w : x;
        rx = (int) Math.max(0, Math.min(left, sw - w));
        ry = (int) Math.max(0, Math.min(y, sh - h));
        draw(ctx, mc, rx, ry, editing);
    }

    public boolean contains(double mx, double my) {
        return mx >= rx && mx <= rx + w && my >= ry && my <= ry + h;
    }

    public void setPosition(float left, float top) {
        this.x = anchorRight ? left + w : left;
        this.y = top;
        this.placed = true;
    }

    public void reset() {
        this.placed = false;
    }
}
