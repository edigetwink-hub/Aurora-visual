package com.visualclient.ui.hud;

import com.visualclient.VisualClient;
import com.visualclient.core.ThemeManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TargetHUD {
    private static float animatedHealth = 0;

    public static void init() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, 
            Identifier.of(VisualClient.MOD_ID, "targethud"), (ctx, tick) -> render(ctx));
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.targetedEntity instanceof LivingEntity target && target != mc.player) {
            // Анимация здоровья
            if (animatedHealth == 0) animatedHealth = target.getHealth();
            animatedHealth = MathHelper.lerp(0.1f, animatedHealth, target.getHealth());

            int x = (ctx.getScaledWindowWidth() / 2) + 20;
            int y = (ctx.getScaledWindowHeight() / 2) + 10;
            
            // Эффект "тряски" при ударе
            if (target.hurtTime > 0) {
                x += (int) (Math.random() * 4 - 2);
                y += (int) (Math.random() * 4 - 2);
            }

            int width = 120;
            int height = 40;

            ctx.fill(x, y, x + width, y + height, ThemeManager.getBackgroundColor());
            
            // Полоска ХП
            float maxHp = target.getMaxHealth();
            float currentHp = animatedHealth;
            
            ctx.fill(x + 5, y + 25, x + width - 5, y + 30, 0xFF333333);
            ctx.fill(x + 5, y + 25, x + 5 + (int)((width - 10) * (currentHp / maxHp)), y + 30, 0xFFFF5555);
            
            // Текст (тоже трясется)
            ctx.drawText(mc.textRenderer, target.getName().getString(), x + 5, y + 5, ThemeManager.getTextColor(), true);
            String hpText = String.format("%.1f", target.getHealth());
            ctx.drawText(mc.textRenderer, hpText, x + width - mc.textRenderer.getWidth(hpText) - 5, y + 5, 0xFFFF5555, true);
        } else {
            animatedHealth = 0;
        }
    }
}
