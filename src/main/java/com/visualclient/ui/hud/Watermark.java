package com.visualclient.ui.hud;

import com.visualclient.VisualClient;
import com.visualclient.core.ThemeManager;
import com.visualclient.render.Render2D;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class Watermark {
    public static void init() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.of(VisualClient.MOD_ID, "watermark"),
                (ctx, tickCounter) -> render(ctx)
        );
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        int x = 10;
        int y = 10;
        int width = 170;
        int height = 32;

        // Отрисовка фона Watermark со скруглением
        Render2D.drawRoundedRect(ctx, x, y, width, height, 6, ThemeManager.getBackgroundColor());
        
        // Акцентная полоска слева
        ctx.fill(x, y + 6, x + 3, y + height - 6, ThemeManager.getAccentColor()); 

        // Текст
        ctx.drawText(mc.textRenderer, "Aurora Visual", x + 10, y + 6, ThemeManager.getTextColor(), true);
        ctx.drawText(mc.textRenderer, "Premium Client", x + 10, y + 16, ThemeManager.getAccentColor(), true);

        // FPS и Пинг
        String fps = mc.getCurrentFps() + " FPS";
        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null) {
            ping = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency();
        }
        String pingStr = ping + " ms";
        
        ctx.drawText(mc.textRenderer, fps, x + 85, y + 6, 0xFFAAAAAA, true);
        ctx.drawText(mc.textRenderer, pingStr, x + 130, y + 6, 0xFFAAAAAA, true);

        // Координаты
        String xyz = String.format("XYZ: %.1f, %.1f, %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        ctx.drawText(mc.textRenderer, xyz, x + 85, y + 16, 0xFFAAAAAA, true);
    }
}
