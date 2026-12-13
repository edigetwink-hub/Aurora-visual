package com.visualclient.ui.hud;

import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Icons;
import com.visualclient.render.Render2D;
import com.visualclient.util.KeyNames;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Панель "Keybinds": модули, у которых назначена клавиша. */
public class KeybindsHud extends HudElement {
    private static final int ROW = 18;
    private static final int HEADER = 28;

    private final List<String[]> rows = new ArrayList<>(); // {name, key, enabled(1/0)}

    public KeybindsHud() { super("Keybinds", false); }

    private void collect(boolean editing) {
        rows.clear();
        for (Module m : ModuleManager.modules) {
            if (m.getKeyBind() != 0) {
                rows.add(new String[]{m.getName(), KeyNames.of(m.getKeyBind()), m.isEnabled() ? "1" : "0"});
            }
        }
        if (rows.isEmpty() && editing) {
            rows.add(new String[]{"Example", "V", "1"});
            rows.add(new String[]{"Module", "K", "0"});
        }
    }

    @Override
    protected void measure(MinecraftClient mc, boolean editing) {
        collect(editing);
        int maxName = Fonts.width("Keybinds", true) + 18;
        int maxKey = 18;
        for (String[] r : rows) {
            maxName = Math.max(maxName, Fonts.width(r[0], true) + 18);
            maxKey = Math.max(maxKey, Fonts.width(r[1], true) + 10);
        }
        w = Math.max(120, 12 + maxName + 14 + maxKey + 8);
        h = HEADER + rows.size() * ROW + (rows.isEmpty() ? 0 : 6);
    }

    @Override
    protected boolean visible(MinecraftClient mc) { return !rows.isEmpty(); }

    @Override
    protected void defaultPosition(int sw, int sh) {
        x = 10;
        y = 10;
    }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int px, int py, boolean editing) {
        Render2D.drawPanel(ctx, px, py, w, h, 8, ThemeManager.panel(), ThemeManager.border());
        Icons.wave(ctx, px + 18, py + 14, ThemeManager.accent());
        Fonts.draw(ctx, "Keybinds", px + 30, Fonts.textY(py, 28), ThemeManager.text(), true);

        int y = py + HEADER;
        for (String[] r : rows) {
            boolean on = r[2].equals("1");
            Fonts.draw(ctx, r[0], px + 12, Fonts.textY(y, ROW), on ? ThemeManager.text() : ThemeManager.textDim(), on);
            int kw = Fonts.width(r[1], true) + 10;
            int kx = px + w - 8 - kw;
            int chipBg = on ? Render2D.withAlpha(ThemeManager.accent(), 0x55) : ThemeManager.card();
            Render2D.drawRoundedRect(ctx, kx, y + 1, kw, ROW - 2, 4, chipBg);
            Fonts.draw(ctx, r[1], kx + 5, Fonts.textY(y, ROW), on ? ThemeManager.text() : ThemeManager.textMid(), true);
            y += ROW;
        }
    }
}
