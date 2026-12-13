package com.visualclient.ui.hud;

import com.visualclient.VisualClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class Watermark {
    // Путь к нашей картинке (важно: auroraclient - это id из твоего fabric.mod.json)
    private static final Identifier LOGO = Identifier.of("auroraclient", "textures/gui/logo.png");

    public static void init() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.of(VisualClient.MOD_ID, "watermark"),
                (ctx, tickCounter) -> render(ctx)
        );
    }

    private static void render(DrawContext ctx) {
        int x = 10;
        int y = 10;
        
        // Рисуем картинку (x, y, u, v, ширина, высота, размер_картинки_X, размер_картинки_Y)
        // Я поставил размер 64x64, чтобы не было слишком огромным.
        // Если логос будет сплюснутым, поменяй 64 на 32 или наоборот.
        ctx.drawTexture(LOGO, x, y, 0, 0, 64, 64, 512, 512);
    }
}
