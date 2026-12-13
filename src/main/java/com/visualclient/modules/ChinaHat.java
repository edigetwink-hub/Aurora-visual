package com.visualclient.modules;

import com.visualclient.core.Module;
import com.visualclient.core.Setting;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;

public class ChinaHat extends Module {
    public final Setting<String> hatType = new Setting<>("Type", "China");

    public ChinaHat() {
        super("ChinaHat", Category.PLAYER);
        addSetting(hatType);
        
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!isEnabled() || MinecraftClient.getInstance().player == null) return;
            
            MatrixStack matrices = context.matrixStack();
            VertexConsumer vertexConsumer = context.consumers().getBuffer(RenderLayer.getLines());
            MinecraftClient mc = MinecraftClient.getInstance();
            
            matrices.push();
            // Ставим шляпу на голову игрока
            matrices.translate(0, mc.player.getHeight() + 0.2, 0);
            
            // Рисуем шляпу (упрощенный бокс, чтобы не сломать рендер)
            Box hatBox = new Box(-0.4, 0, -0.4, 0.4, 0.2, 0.4);
            net.minecraft.client.render.VertexRendering.drawBox(matrices, vertexConsumer, hatBox, 1.0f, 0.0f, 0.0f, 1.0f);
            
            matrices.pop();
        });
    }
}
