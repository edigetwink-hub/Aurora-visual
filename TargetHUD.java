package com.visualclient.ui.hud;

import com.visualclient.core.ThemeManager;
import com.visualclient.render.Fonts;
import com.visualclient.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

/** Карточка цели (на кого смотришь). */
public class TargetHUD extends HudElement {
    private float animHp = -1f;
    private LivingEntity target;

    public TargetHUD() { super("TargetHUD", false); }

    @Override
    protected void measure(MinecraftClient mc, boolean editing) {
        target = (mc.targetedEntity instanceof LivingEntity le && le != mc.player) ? le : null;
        w = 140;
        h = 42;
    }

    @Override
    protected boolean visible(MinecraftClient mc) {
        if (target == null) animHp = -1f;
        return target != null;
    }

    @Override
    protected void defaultPosition(int sw, int sh) {
        x = sw / 2f + 20;
        y = sh / 2f + 14;
    }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int px, int py, boolean editing) {
        String name = "Target";
        float hp = 14f, max = 20f;
        int shakeX = 0, shakeY = 0;
        if (target != null) {
            name = target.getName().getString();
            hp = target.getHealth();
            max = Math.max(1f, target.getMaxHealth());
            if (target.hurtTime > 0) {
                shakeX = (int) (Math.random() * 4 - 2);
                shakeY = (int) (Math.random() * 4 - 2);
            }
        }
        if (animHp < 0f) animHp = hp;
        animHp = MathHelper.lerp(0.12f, animHp, hp);

        int x = px + shakeX, y = py + shakeY;
        Render2D.drawPanel(ctx, x, y, w, h, 8, ThemeManager.panel(), ThemeManager.border());
        Fonts.draw(ctx, name, x + 10, Fonts.textY(y + 6, 14), ThemeManager.text(), true);
        String hpText = String.format(java.util.Locale.ROOT, "%.1f", hp);
        Fonts.drawRight(ctx, hpText, x + w - 10, Fonts.textY(y + 6, 14), ThemeManager.accent(), true);

        int barX = x + 10, barY = y + 27, barW = w - 20;
        Render2D.drawRoundedRect(ctx, barX, barY, barW, 6, 3, ThemeManager.switchOff());
        int fill = Math.round(barW * Math.max(0f, Math.min(1f, animHp / max)));
        if (fill > 0) Render2D.drawRoundedRect(ctx, barX, barY, Math.max(fill, 4), 6, 3, ThemeManager.accent());
    }
}
