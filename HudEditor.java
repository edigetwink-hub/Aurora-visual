package com.visualclient.ui;

import com.visualclient.core.Config;
import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Render2D;
import com.visualclient.ui.hud.HudElement;
import com.visualclient.ui.hud.HudManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Редактор HUD: перетаскивай элементы мышкой, они примагничиваются к сетке, краям и друг к другу. */
public class HudEditor extends Screen {
    private static final float SNAP = 5.5f;
    private static final int GRID = 20;

    private HudElement dragging = null;
    private float dragDX, dragDY;
    private float guideX = -1f, guideY = -1f;

    public HudEditor() {
        super(Text.literal("HUD Editor"));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);

        // Сетка
        int grid = 0x0DFFFFFF;
        for (int gx = GRID; gx < width; gx += GRID) Render2D.vLine(ctx, gx, 0, height, grid);
        for (int gy = GRID; gy < height; gy += GRID) Render2D.hLine(ctx, 0, width, gy, grid);
        Render2D.vLine(ctx, width / 2, 0, height, 0x22FFFFFF);
        Render2D.hLine(ctx, 0, width, height / 2, 0x22FFFFFF);

        HudManager.renderAll(ctx, true);

        // Рамки вокруг элементов
        for (HudElement e : HudManager.elements) {
            boolean active = e == dragging;
            boolean hov = dragging == null && e.contains(mx, my);
            int color = active ? ThemeManager.accent() : (hov ? 0xAAFFFFFF : 0x44FFFFFF);
            Render2D.drawRoundedOutline(ctx, e.rx - 2, e.ry - 2, e.w + 4, e.h + 4, 7, color);
            if (active || hov) {
                Fonts.draw(ctx, e.name, e.rx, Math.max(2, e.ry - 14), ThemeManager.text(), true);
            }
        }

        // Направляющие
        if (dragging != null) {
            if (guideX >= 0) Render2D.vLine(ctx, (int) guideX, 0, height, ThemeManager.accent());
            if (guideY >= 0) Render2D.hLine(ctx, 0, width, (int) guideY, ThemeManager.accent());
        }

        String hint = "Drag elements  |  R - reset  |  Esc - save & exit";
        int hw = Fonts.width(hint, true) + 24;
        int hx = (width - hw) / 2;
        int hy = height - 34;
        Render2D.drawPanel(ctx, hx, hy, hw, 22, 11, ThemeManager.panel(), ThemeManager.border());
        Fonts.drawCentered(ctx, hint, width / 2, Fonts.textY(hy, 22), ThemeManager.textMid(), true);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            List<HudElement> list = HudManager.elements;
            for (int i = list.size() - 1; i >= 0; i--) {
                HudElement e = list.get(i);
                if (e.contains(click.x(), click.y())) {
                    dragging = e;
                    dragDX = (float) click.x() - e.rx;
                    dragDY = (float) click.y() - e.ry;
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging != null) {
            float left = (float) click.x() - dragDX;
            float top = (float) click.y() - dragDY;
            guideX = -1f;
            guideY = -1f;
            left = snapAxis(left, dragging.w, width, true);
            top = snapAxis(top, dragging.h, height, false);
            left = Math.max(0f, Math.min(left, width - dragging.w));
            top = Math.max(0f, Math.min(top, height - dragging.h));
            dragging.setPosition(left, top);
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging != null) {
            dragging = null;
            guideX = -1f;
            guideY = -1f;
            Config.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    /** Магнит: края экрана, центр, края других элементов, потом сетка. */
    private float snapAxis(float pos, float size, float screen, boolean horizontal) {
        List<float[]> cands = new ArrayList<>(); // {позиция элемента, координата линии}
        cands.add(new float[]{6f, 6f});
        cands.add(new float[]{screen - size - 6f, screen - 6f});
        cands.add(new float[]{screen / 2f - size / 2f, screen / 2f});
        for (HudElement o : HudManager.elements) {
            if (o == dragging) continue;
            float ol = horizontal ? o.rx : o.ry;
            float os = horizontal ? o.w : o.h;
            cands.add(new float[]{ol, ol});
            cands.add(new float[]{ol + os - size, ol + os});
            cands.add(new float[]{ol + os + 4f, ol + os + 4f});
            cands.add(new float[]{ol - size - 4f, ol - 4f});
            cands.add(new float[]{ol + os / 2f - size / 2f, ol + os / 2f});
        }
        float best = pos;
        float bestD = SNAP;
        float guide = -1f;
        for (float[] c : cands) {
            float d = Math.abs(pos - c[0]);
            if (d < bestD) {
                bestD = d;
                best = c[0];
                guide = c[1];
            }
        }
        if (guide < 0f) {
            float g = Math.round(pos / 10f) * 10f;
            if (Math.abs(pos - g) < 3f) best = g;
        }
        if (horizontal) guideX = guide; else guideY = guide;
        return best;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_R) {
            HudManager.resetAll();
            Config.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        Config.save();
        super.removed();
    }

    @Override
    public boolean shouldPause() { return false; }
}
