package com.visualclient.ui.hud;

import com.visualclient.VisualClient;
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
                Identifier.fromNamespaceAndPath(VisualClient.MOD_ID, "watermark"),
                (ctx, tickCounter) -> render(ctx)
        );
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int x = 6;
        int y = 6;
        int width = 90;
        int height = 16;

        ctx.fill(x, y, x + width, y + height, 0x99000000);
        ctx.fill(x, y, x + 3, y + height, 0xFF4A90D9);
        ctx.drawText(mc.textRenderer, "Visual Client", x + 8, y + 4, 0xFFFFFFFF, true);
    }
}
