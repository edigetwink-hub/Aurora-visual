package com.visualclient.modules;

import com.visualclient.core.Module;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Tracers extends Module {
    public Tracers() {
        super("Tracers", Category.RENDER);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!isEnabled() || MinecraftClient.getInstance().world == null) return;
            for (Entity e : MinecraftClient.getInstance().world.getEntities()) {
                if (e instanceof PlayerEntity && e != MinecraftClient.getInstance().player) {
                    VertexConsumer vc = context.consumers().getBuffer(RenderLayer.getLines());
                    Vec3d cam = context.camera().getPos();
                    Vec3d target = e.getPos();
                    // Просто рисуем линию (упрощенно)
                    org.joml.Matrix4f mat = context.matrixStack().peek().getPositionMatrix();
                    vc.vertex(mat, 0, 0, 0).color(0, 1, 1, 1);
                    vc.vertex(mat, (float)(target.x - cam.x), (float)(target.y - cam.y), (float)(target.z - cam.z)).color(0, 1, 1, 1);
                }
            }
        });
    }
}
