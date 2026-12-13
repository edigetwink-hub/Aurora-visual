package com.visualclient.ui.hud;

import com.visualclient.VisualClient;
import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.core.ThemeManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Environment(EnvType.CLIENT)
public class ArrayListHud {
    public static void init() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.of(VisualClient.MOD_ID, "arraylist"),
                (ctx, tickCounter) -> render(ctx)
        );
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<Module> activeModules = new ArrayList<>();
        
        for (Module m : ModuleManager.modules) {
            if (m.isEnabled()) activeModules.add(m);
        }
        
        // Сортируем по длине текста (как в топовых читах)
        activeModules.sort(Comparator.comparingInt(m -> -mc.textRenderer.getWidth(m.getName())));

        int y = 30;
        int screenWidth = ctx.getScaledWindowWidth();

        for (Module m : activeModules) {
            String name = m.getName();
            int width = mc.textRenderer.getWidth(name);
            int x = screenWidth - width - 10;

            // Рисуем аккуратную полоску сбоку
            ctx.fill(x - 3, y, screenWidth - 5, y + 12, ThemeManager.getBackgroundColor());
            ctx.fill(screenWidth - 5, y, screenWidth - 3, y + 12, ThemeManager.getAccentColor());
            
            // Текст
            ctx.drawText(mc.textRenderer, name, x, y + 2, ThemeManager.getTextColor(), true);

            y += 12;
        }
    }
}
