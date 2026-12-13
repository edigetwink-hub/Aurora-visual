package com.visualclient.modules;

import com.visualclient.core.Module;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;

public class ChinaHat extends Module {
    public ChinaHat() {
        super("ChinaHat", Category.PLAYER);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!isEnabled() || MinecraftClient.getInstance().player == null) return;
            MatrixStack matrices = context.matrixStack();
            matrices.push();
            matrices.translate(0, MinecraftClient.getInstance().player.getHeight() + 0.1, 0);
            VertexConsumer vc = context.consumers().getBuffer(RenderLayer.getLines());
            // Рисуем плоский квадрат над головой (как шляпа)
            Box hat = new Box(-0.4, 0, -0.4, 0.4, 0.1, 0.4);
            net.minecraft.client.render.VertexRendering.drawBox(matrices, vc, hat, 1.0f, 0.0f, 0.0f, 1.0f);
            matrices.pop();
        });
    }
}
