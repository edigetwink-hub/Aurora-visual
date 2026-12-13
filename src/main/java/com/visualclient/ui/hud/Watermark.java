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
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
            Identifier.of(VisualClient.MOD_ID, "watermark"), (ctx, tick) -> render(ctx));
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        int x = 10, y = 10;
        int width = 160, height = 36;

        // Фон
        Render2D.drawRoundedRect(ctx, x, y, width, height, 6, ThemeManager.getBackgroundColor());
        ctx.fill(x, y + 6, x + 3, y + height - 6, ThemeManager.getAccentColor());

        // Название
        ctx.drawText(mc.textRenderer, "Aurora Visual", x + 10, y + 5, ThemeManager.getTextColor(), true);
        ctx.drawText(mc.textRenderer, "v" + VisualClient.VERSION, x + 10 + mc.textRenderer.getWidth("Aurora Visual") + 4, y + 5, ThemeManager.getAccentColor(), true);
        
        // Разделитель
        ctx.fill(x + 8, y + 16, x + width - 8, y + 17, 0x33FFFFFF);

        // Инфо (FPS, Пинг)
        String fps = mc.getCurrentFps() + " FPS";
        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null) {
            ping = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency();
        }
        ctx.drawText(mc.textRenderer, fps, x + 10, y + 22, 0xFFAAAAAA, true);
        ctx.drawText(mc.textRenderer, ping + " ms", x + 60, y + 22, 0xFFAAAAAA, true);

        // Координаты
        String xyz = String.format("%.0f, %.0f, %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        ctx.drawText(mc.textRenderer, xyz, x + 110, y + 22, 0xFFAAAAAA, true);
    }
}
