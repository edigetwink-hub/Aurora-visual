package com.visualclient.modules;

import com.visualclient.core.Module;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

public class ESP extends Module {
    public ESP() {
        super("ESP", Category.RENDER);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!isEnabled() || MinecraftClient.getInstance().world == null) return;
            for (Entity e : MinecraftClient.getInstance().world.getEntities()) {
                if (e instanceof PlayerEntity && e != MinecraftClient.getInstance().player) {
                    Box box = e.getBoundingBox().offset(-e.getX(), -e.getY(), -e.getZ());
                    VertexConsumer vc = context.consumers().getBuffer(RenderLayer.getLines());
                    VertexRendering.drawBox(context.matrixStack(), vc, box, 0f, 1f, 0f, 1f);
                }
            }
        });
    }
}
