package com.visualclient.modules;

import com.visualclient.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.RenderLayer; // Используем RenderLayer, но с новым методом
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

public class ESP extends Module {
    public ESP() {
        super("ESP", Category.RENDER);
    }

    @Override
    public void onTick() {
        // Мы используем тик для проверки, но рендер будет вызван через миксин или другой хук.
        // Для простоты пока оставим модуль как переключатель.
        // В будущем мы добавим миксин для рендера, чтобы избежать ошибок с WorldRenderEvents.
    }
}
