package com.visualclient.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;

public final class Icons {
    private Icons() {}

    /** Логотип-пульс (4 столбика). Ширина 11 px, центр по cx/cy. */
    public static void wave(DrawContext ctx, int cx, int cy, int color) {
        int[] heights = {4, 9, 6, 10};
        int left = cx - 5;
        for (int i = 0; i < 4; i++) {
            int hh = heights[i];
            int x = left + i * 3;
            ctx.fill(x, cy - hh / 2, x + 2, cy - hh / 2 + hh, color);
        }
    }

    /** Три точки "..." */
    public static void dots(DrawContext ctx, int cx, int cy, int color) {
        ctx.fill(cx - 5, cy - 1, cx - 3, cy + 1, color);
        ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, color);
        ctx.fill(cx + 3, cy - 1, cx + 5, cy + 1, color);
    }

    /** Голова игрока (скин). */
    public static void head(DrawContext ctx, int x, int y, int size) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) {
                PlayerSkinDrawer.draw(ctx, entry.getSkinTextures(), x, y, size);
                return;
            }
        }
        ctx.fill(x, y, x + size, y + size, 0xFF55556A);
    }
}
