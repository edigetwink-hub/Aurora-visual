package com.visualclient.ui;

import com.visualclient.core.Config;
import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.core.Setting;
import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Icons;
import com.visualclient.render.Render2D;
import com.visualclient.ui.hud.HudManager;
import com.visualclient.util.KeyNames;
import com.visualclient.VisualClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends Screen {
    private static final int HEADER = 36;
    private static final int CARD_H = 26;
    private static final int GAP = 8;
    private static final int POPUP_W = 232;

    private Module.Category tab = Module.Category.RENDER;
    private float scroll = 0f;
    private float scrollTarget = 0f;

    private Module popup = null;
    private float popupAnim = 0f;
    private boolean listening = false;

    private Setting<?> dragging = null;
    private int dragTrackX, dragTrackW;

    private boolean prevHudHidden = false;
    private int wx, wy, ww, wh;

    public ClickGUI() {
        super(Text.literal("Aurora Visual"));
    }

    @Override
    protected void init() {
        prevHudHidden = MinecraftClient.getInstance().options.hudHidden;
    }

    // ================= Геометрия =================

    private void layout() {
        ww = Math.max(300, Math.min(520, (int) (width * 0.62)));
        if (ww > width - 16) ww = width - 16;
        wh = Math.max(200, Math.min(330, height - 90));
        if (wh > height - 50) wh = height - 50;
        wx = (width - ww) / 2;
        wy = Math.max(6, (height - wh - 30) / 2);
    }

    private List<Module> current() {
        List<Module> list = new ArrayList<>();
        for (Module m : ModuleManager.modules) {
            if (m.getCategory() == tab) list.add(m);
        }
        return list;
    }

    private int tabX(int index) {
        int x = wx + 46;
        Module.Category[] cats = Module.Category.values();
        for (int i = 0; i < index; i++) x += Fonts.width(cats[i].display(), true) + 20;
        return x;
    }

    private int contentX() { return wx + 14; }
    private int contentY() { return wy + HEADER + 10; }
    private int contentW() { return ww - 28; }
    private int contentH() { return wh - HEADER - 20; }
    private int cardW() { return (contentW() - GAP) / 2; }

    private int maxScroll(int count) {
        int rows = (count + 1) / 2;
        int total = rows * (CARD_H + GAP) - GAP;
        return Math.max(0, total - contentH());
    }

    // Размеры поп-апа настроек
    private static int rowHeight(Setting<?> s) { return s.isNumber() ? 32 : 24; }

    private int popupH() {
        int h = 42;
        for (Setting<?> s : popup.getSettings()) h += rowHeight(s);
        h += 34;
        return h;
    }

    private int popupX() { return wx + (ww - POPUP_W) / 2; }
    private int popupY() { return Math.max(wy + 4, wy + (wh - popupH()) / 2); }

    // ================= Отрисовка =================

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        MinecraftClient.getInstance().options.hudHidden = true;
        layout();

        ctx.fill(0, 0, width, height, ThemeManager.dim());
        HudManager.renderAll(ctx, false);

        // анимации
        scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll(current().size())));
        scroll += (scrollTarget - scroll) * 0.25f;
        for (Module m : ModuleManager.modules) {
            float target = m.isEnabled() ? 1f : 0f;
            m.setAnim(m.getAnim() + (target - m.getAnim()) * 0.3f);
        }
        popupAnim += ((popup != null ? 1f : 0f) - popupAnim) * 0.35f;

        int accent = ThemeManager.accent();
        boolean free = popup == null;

        // Окно
        Render2D.drawPanel(ctx, wx, wy, ww, wh, 10, ThemeManager.panel(), ThemeManager.border());

        // Шапка
        Icons.wave(ctx, wx + 24, wy + HEADER / 2, accent);
        Module.Category[] cats = Module.Category.values();
        for (int i = 0; i < cats.length; i++) {
            String label = cats[i].display();
            int tx = tabX(i);
            int tw = Fonts.width(label, true);
            boolean active = cats[i] == tab;
            boolean hov = free && mx >= tx - 8 && mx <= tx + tw + 8 && my >= wy && my <= wy + HEADER;
            int color = active ? ThemeManager.text() : (hov ? ThemeManager.textMid() : ThemeManager.textDim());
            Fonts.draw(ctx, label, tx, Fonts.textY(wy, HEADER), color, active);
            if (active) Render2D.drawRoundedRect(ctx, tx, wy + HEADER - 3, tw, 2, 1, accent);
        }
        Fonts.drawRight(ctx, "v" + VisualClient.VERSION, wx + ww - 44, Fonts.textY(wy, HEADER), ThemeManager.textDim(), false);
        Icons.head(ctx, wx + ww - 30, wy + (HEADER - 18) / 2, 18);
        Render2D.drawCircle(ctx, wx + ww - 13, wy + HEADER / 2 + 7, 3, ThemeManager.good());
        Render2D.hLine(ctx, wx + 1, wx + ww - 1, wy + HEADER, ThemeManager.border());

        // Карточки модулей
        List<Module> modules = current();
        int cx = contentX(), cy = contentY(), cw = contentW(), ch = contentH();
        int cardW = cardW();
        ctx.enableScissor(cx - 2, cy, cx + cw + 2, cy + ch);
        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            int col = i % 2, row = i / 2;
            int x = cx + col * (cardW + GAP);
            int y = cy + row * (CARD_H + GAP) - Math.round(scroll);
            if (y + CARD_H < cy || y > cy + ch) continue;

            boolean hov = free && mx >= x && mx <= x + cardW && my >= Math.max(y, cy) && my <= Math.min(y + CARD_H, cy + ch);
            Render2D.drawRoundedRect(ctx, x, y, cardW, CARD_H, 7, hov ? ThemeManager.cardHover() : ThemeManager.card());
            int border = Render2D.lerpColor(ThemeManager.border(), Render2D.withAlpha(accent, 0xAA), m.getAnim());
            Render2D.drawRoundedOutline(ctx, x, y, cardW, CARD_H, 7, border);

            int nameColor = Render2D.lerpColor(ThemeManager.textDim(), ThemeManager.text(), m.getAnim());
            if (hov && !m.isEnabled()) nameColor = ThemeManager.textMid();
            Fonts.draw(ctx, m.getName(), x + 12, Fonts.textY(y, CARD_H), nameColor, m.getAnim() > 0.5f);

            Icons.dots(ctx, x + cardW - 46, y + CARD_H / 2, hov ? ThemeManager.text() : ThemeManager.textDim());
            Render2D.drawSwitch(ctx, x + cardW - 36, y + (CARD_H - 12) / 2, m.getAnim());
        }
        ctx.disableScissor();

        // Полоса прокрутки
        int ms = maxScroll(modules.size());
        if (ms > 0) {
            int trackH = ch;
            int thumbH = Math.max(18, (int) (trackH * (float) ch / (ch + ms)));
            int thumbY = cy + (int) ((trackH - thumbH) * (scroll / ms));
            Render2D.drawRoundedRect(ctx, wx + ww - 7, thumbY, 3, thumbH, 1, ThemeManager.border());
        }

        // Поп-ап настроек
        if (popup != null) renderPopup(ctx, mx, my);

        // Док с темами (под окном)
        renderDock(ctx, mx, my);
    }

    private void renderDock(DrawContext ctx, int mx, int my) {
        ThemeManager.Theme[] themes = {ThemeManager.Theme.DARK, ThemeManager.Theme.GLASS, ThemeManager.Theme.BLUR};
        String[] names = {"Dark", "Glass", "Blur"};
        int bw = 52, bh = 20, pad = 5;
        int dw = bw * 3 + pad * 2 + 4;
        int dh = bh + pad * 2;
        int dx = wx + (ww - dw) / 2;
        int dy = wy + wh + 8;
        Render2D.drawPanel(ctx, dx, dy, dw, dh, 10, ThemeManager.panel(), ThemeManager.border());
        for (int i = 0; i < 3; i++) {
            int bx = dx + pad + 2 + i * bw;
            int by = dy + pad;
            boolean active = ThemeManager.getTheme() == themes[i];
            boolean hov = popup == null && mx >= bx && mx <= bx + bw && my >= by && my <= by + bh;
            if (active) Render2D.drawRoundedRect(ctx, bx, by, bw - 2, bh, 6, ThemeManager.accent());
            else if (hov) Render2D.drawRoundedRect(ctx, bx, by, bw - 2, bh, 6, ThemeManager.card());
            Fonts.drawCentered(ctx, names[i], bx + (bw - 2) / 2, Fonts.textY(by, bh),
                    active ? 0xFFFFFFFF : ThemeManager.textMid(), true);
        }
    }

    private void renderPopup(DrawContext ctx, int mx, int my) {
        float pa = Math.max(0f, Math.min(1f, popupAnim));
        Render2D.drawRoundedRect(ctx, wx + 1, wy + 1, ww - 2, wh - 2, 9, Render2D.mulAlpha(0xCC000000, pa));

        int px = popupX();
        int py = popupY() + Math.round((1f - pa) * 8f);
        int ph = popupH();
        Render2D.drawPanel(ctx, px, py, POPUP_W, ph, 10, ThemeManager.panel() | 0xFF000000, ThemeManager.border());

        // Заголовок
        Fonts.draw(ctx, popup.getName(), px + 14, Fonts.textY(py + 8, 22), ThemeManager.text(), true);
        Fonts.drawRight(ctx, popup.getCategory().display(), px + POPUP_W - 14, Fonts.textY(py + 8, 22), ThemeManager.textDim(), false);
        Render2D.hLine(ctx, px + 1, px + POPUP_W - 1, py + 34, ThemeManager.border());

        int ry = py + 42;
        for (Setting<?> s : popup.getSettings()) {
            int rh = rowHeight(s);
            if (s.isBool()) {
                Fonts.draw(ctx, s.getName(), px + 14, Fonts.textY(ry, rh), ThemeManager.textMid(), true);
                float a = ((Boolean) s.getValue()) ? 1f : 0f;
                Render2D.drawSwitch(ctx, px + POPUP_W - 38, ry + (rh - 12) / 2, a);
            } else if (s.isNumber()) {
                Fonts.draw(ctx, s.getName(), px + 14, ry + 4, ThemeManager.textMid(), true);
                Fonts.drawRight(ctx, s.display(), px + POPUP_W - 14, ry + 4, ThemeManager.text(), true);
                int tx = px + 14, tw = POPUP_W - 28, ty = ry + 21;
                double range = s.maxNumber() - s.minNumber();
                float frac = range <= 0 ? 0f : (float) ((s.number() - s.minNumber()) / range);
                frac = Math.max(0f, Math.min(1f, frac));
                Render2D.drawRoundedRect(ctx, tx, ty, tw, 4, 2, ThemeManager.switchOff());
                int fill = Math.round(tw * frac);
                if (fill > 0) Render2D.drawRoundedRect(ctx, tx, ty, Math.max(fill, 3), 4, 2, ThemeManager.accent());
                Render2D.drawCircle(ctx, tx + fill, ty + 2, 5, 0xFFFFFFFF);
            } else if (s.isMode()) {
                Fonts.draw(ctx, s.getName(), px + 14, Fonts.textY(ry, rh), ThemeManager.textMid(), true);
                String v = String.valueOf(s.getValue());
                int bw = Fonts.width(v, true) + 18;
                int bx = px + POPUP_W - 14 - bw;
                boolean hov = mx >= bx && mx <= bx + bw && my >= ry + 2 && my <= ry + rh - 2;
                Render2D.drawRoundedRect(ctx, bx, ry + 2, bw, rh - 4, 5, hov ? ThemeManager.cardHover() : ThemeManager.card());
                Fonts.draw(ctx, v, bx + 9, Fonts.textY(ry, rh), ThemeManager.text(), true);
            }
            ry += rh;
        }

        // Бинд
        Render2D.hLine(ctx, px + 1, px + POPUP_W - 1, ry + 2, ThemeManager.border());
        int by = ry + 6;
        Fonts.draw(ctx, "Bind", px + 14, Fonts.textY(by, 22), ThemeManager.textMid(), true);
        String keyLabel = listening ? "..." : KeyNames.of(popup.getKeyBind());
        int bw = Math.max(44, Fonts.width(keyLabel, true) + 18);
        int bx = px + POPUP_W - 14 - bw;
        boolean hov = mx >= bx && mx <= bx + bw && my >= by && my <= by + 22;
        int bg = listening ? Render2D.withAlpha(ThemeManager.accent(), 0x99) : (hov ? ThemeManager.cardHover() : ThemeManager.card());
        Render2D.drawRoundedRect(ctx, bx, by, bw, 22, 5, bg);
        Fonts.drawCentered(ctx, keyLabel, bx + bw / 2, Fonts.textY(by, 22), ThemeManager.text(), true);
    }

    // ================= Ввод =================

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        layout();
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (popup != null) {
            popupClick(mx, my, btn);
            return true;
        }

        // Вкладки
        Module.Category[] cats = Module.Category.values();
        if (my >= wy && my <= wy + HEADER) {
            for (int i = 0; i < cats.length; i++) {
                int tx = tabX(i);
                int tw = Fonts.width(cats[i].display(), true);
                if (mx >= tx - 8 && mx <= tx + tw + 8) {
                    if (tab != cats[i]) {
                        tab = cats[i];
                        scroll = 0f;
                        scrollTarget = 0f;
                    }
                    return true;
                }
            }
        }

        // Карточки
        List<Module> modules = current();
        int cx = contentX(), cy = contentY(), ch = contentH();
        int cardW = cardW();
        if (my >= cy && my <= cy + ch) {
            for (int i = 0; i < modules.size(); i++) {
                int col = i % 2, row = i / 2;
                int x = cx + col * (cardW + GAP);
                int y = cy + row * (CARD_H + GAP) - Math.round(scroll);
                if (mx >= x && mx <= x + cardW && my >= y && my <= y + CARD_H) {
                    Module m = modules.get(i);
                    boolean onDots = mx >= x + cardW - 54 && mx <= x + cardW - 38;
                    if (btn == 1 || onDots) {
                        openPopup(m);
                    } else if (btn == 0) {
                        m.toggle();
                    }
                    return true;
                }
            }
        }

        // Док
        ThemeManager.Theme[] themes = {ThemeManager.Theme.DARK, ThemeManager.Theme.GLASS, ThemeManager.Theme.BLUR};
        int bw = 52, bh = 20, pad = 5;
        int dw = bw * 3 + pad * 2 + 4;
        int dx = wx + (ww - dw) / 2;
        int dy = wy + wh + 8;
        for (int i = 0; i < 3; i++) {
            int bx = dx + pad + 2 + i * bw;
            int by = dy + pad;
            if (mx >= bx && mx <= bx + bw && my >= by && my <= by + bh) {
                ThemeManager.setTheme(themes[i]);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private void openPopup(Module m) {
        popup = m;
        popupAnim = 0f;
        listening = false;
        dragging = null;
    }

    private void popupClick(double mx, double my, int btn) {
        int px = popupX();
        int py = popupY();
        int ph = popupH();

        if (listening) {
            listening = false;
            return;
        }
        if (mx < px || mx > px + POPUP_W || my < py || my > py + ph) {
            popup = null;
            Config.save();
            return;
        }

        int ry = py + 42;
        for (Setting<?> s : popup.getSettings()) {
            int rh = rowHeight(s);
            if (my >= ry && my < ry + rh) {
                if (s.isBool() && btn == 0) {
                    s.toggleBool();
                } else if (s.isNumber() && btn == 0) {
                    dragging = s;
                    dragTrackX = px + 14;
                    dragTrackW = POPUP_W - 28;
                    updateSlider(mx);
                } else if (s.isMode()) {
                    if (btn == 0) s.cycle(1);
                    else if (btn == 1) s.cycle(-1);
                }
                return;
            }
            ry += rh;
        }

        int by = ry + 6;
        String keyLabel = KeyNames.of(popup.getKeyBind());
        int bw = Math.max(44, Fonts.width(keyLabel, true) + 18);
        int bx = px + POPUP_W - 14 - bw;
        if (btn == 0 && mx >= bx && mx <= bx + bw && my >= by && my <= by + 22) {
            listening = true;
        }
    }

    private void updateSlider(double mx) {
        if (dragging == null || !dragging.isNumber()) return;
        double frac = (mx - dragTrackX) / (double) dragTrackW;
        frac = Math.max(0.0, Math.min(1.0, frac));
        double range = dragging.maxNumber() - dragging.minNumber();
        double v = dragging.minNumber() + frac * range;
        double step = range > 20 ? 1.0 : (range > 2 ? 0.1 : 0.01);
        v = Math.round(v / step) * step;
        dragging.setNumber(v);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging != null) {
            updateSlider(click.x());
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging != null) {
            dragging = null;
            Config.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (popup == null) {
            scrollTarget -= (float) verticalAmount * 24f;
            scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll(current().size())));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (popup != null && listening) {
            popup.setKeyBind(key == GLFW.GLFW_KEY_ESCAPE ? 0 : key);
            listening = false;
            Config.save();
            return true;
        }
        if (popup != null && key == GLFW.GLFW_KEY_ESCAPE) {
            popup = null;
            Config.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        MinecraftClient.getInstance().options.hudHidden = prevHudHidden;
        Config.save();
        super.removed();
    }

    @Override
    public boolean shouldPause() { return false; }
}
