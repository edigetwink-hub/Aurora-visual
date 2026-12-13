package com.visualclient.ui.hud;

import com.visualclient.VisualClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class Watermark {
    private static final Identifier LOGO = Identifier.of("auroraclient", "textures/gui/logo.png");

    public static void init() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.of(VisualClient.MOD_ID, "watermark"),
                (ctx, tickCounter) -> render(ctx)
        );
    }

    private static void render(DrawContext ctx) {
        // Добавили RenderPipelines.GUI_TEXTURED первым аргументом
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, 10, 10, 0.0f, 0.0f, 64, 64, 512, 512);
    }
}
