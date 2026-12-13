package com.visualclient.ui.hud;

import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Icons;
import com.visualclient.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

/** Карточка игрока: голова, ник, полоска HP и броня. */
public class PlayerHud extends HudElement {
    private static final int CARD_W = 132;
    private static final int CARD_H = 40;
    private static final int ARMOR_H = 24;

    private float animHp = -1f;

    public PlayerHud() { super("Player", false); }

    @Override
    protected void measure(MinecraftClient mc, boolean editing) {
        w = CARD_W;
        h = CARD_H + 4 + ARMOR_H;
    }

    @Override
    protected boolean visible(MinecraftClient mc) { return mc.player != null; }

    @Override
    protected void defaultPosition(int sw, int sh) {
        x = 10;
        y = sh - h - 40;
    }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int px, int py, boolean editing) {
        float hp = 20f, max = 20f;
        String name = "Player";
        if (mc.player != null) {
            hp = mc.player.getHealth();
            max = Math.max(1f, mc.player.getMaxHealth());
            name = mc.player.getName().getString();
        }
        if (animHp < 0f) animHp = hp;
        animHp = MathHelper.lerp(0.15f, animHp, hp);

        Render2D.drawPanel(ctx, px, py, CARD_W, CARD_H, 8, ThemeManager.panel(), ThemeManager.border());
        Icons.head(ctx, px + 8, py + 7, 16);
        Fonts.draw(ctx, name, px + 30, Fonts.textY(py + 7, 16), ThemeManager.text(), true);

        int hpTextW = Fonts.width(Math.round(hp) + "hp", true);
        int barX = px + 8;
        int barY = py + 29;
        int barW = CARD_W - 16 - hpTextW - 8;
        Render2D.drawRoundedRect(ctx, barX, barY, barW, 6, 3, ThemeManager.switchOff());
        int fill = Math.round(barW * Math.max(0f, Math.min(1f, animHp / max)));
        if (fill > 0) Render2D.drawRoundedRect(ctx, barX, barY, Math.max(fill, 4), 6, 3, ThemeManager.accent());
        Fonts.drawRight(ctx, Math.round(hp) + "hp", px + CARD_W - 8, Fonts.textY(barY - 3, 12), ThemeManager.accent(), true);

        // Броня
        int ay = py + CARD_H + 4;
        Render2D.drawPanel(ctx, px, ay, 4 * 20 + 8, ARMOR_H, 8, ThemeManager.panel(), ThemeManager.border());
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < slots.length; i++) {
            if (mc.player == null) break;
            ItemStack stack = mc.player.getEquippedStack(slots[i]);
            if (!stack.isEmpty()) ctx.drawItem(stack, px + 6 + i * 20, ay + 4);
        }
    }
}
