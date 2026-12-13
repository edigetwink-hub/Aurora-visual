package com.visualclient.ui.hud;

import com.visualclient.VisualClient;
import com.visualclient.core.ThemeManager;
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
        int width = 180;
        int height = 30;

        // Фон
        ctx.fill(x, y, x + width, y + height, ThemeManager.getBackgroundColor());
        ctx.fill(x, y, x + 3, y + height, ThemeManager.getAccentColor()); // Полоска

        // Текст: Название
        ctx.drawText(mc.textRenderer, "Aurora Visual", x + 8, y + 5, ThemeManager.getTextColor(), true);
        ctx.drawText(mc.textRenderer, "Premium Client", x + 8, y + 15, ThemeManager.getAccentColor(), true);

        // Инфа (FPS, Пинг, Координаты)
        String fps = mc.getCurrentFps() + " FPS";
        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null) {
            ping = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency();
        }
        String pingStr = ping + " ms";
        String xyz = String.format("XYZ: %.1f, %.1f, %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());

        ctx.drawText(mc.textRenderer, fps, x + 90, y + 5, 0xFFAAAAAA, true);
        ctx.drawText(mc.textRenderer, pingStr, x + 140, y + 5, 0xFFAAAAAA, true);
        ctx.drawText(mc.textRenderer, xyz, x + 90, y + 15, 0xFFAAAAAA, true);
    }
}
