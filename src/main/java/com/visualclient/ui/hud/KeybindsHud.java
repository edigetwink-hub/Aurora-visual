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

@Environment(EnvType.CLIENT)
public class KeybindsHud {
    public static void init() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.of(VisualClient.MOD_ID, "keybinds"),
                (ctx, tickCounter) -> render(ctx)
        );
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int x = 10;
        int y = 80; // Чуть ниже Watermark
        int width = 100;

        // Заголовок
        ctx.fill(x, y, x + width, y + 15, ThemeManager.getAccentColor());
        ctx.drawText(mc.textRenderer, "Keybinds", x + 5, y + 4, 0xFFFFFFFF, true);
        y += 15;

        // Модули
        for (Module m : ModuleManager.modules) {
            if (m.isEnabled()) {
                ctx.fill(x, y, x + width, y + 12, ThemeManager.getBackgroundColor());
                ctx.drawText(mc.textRenderer, m.getName(), x + 5, y + 2, ThemeManager.getTextColor(), true);
                // Заглушка для клавиши (потом сделаем настройку)
                ctx.drawText(mc.textRenderer, "R", x + width - 10, y + 2, ThemeManager.getAccentColor(), true);
                y += 12;
            }
        }
    }
}
