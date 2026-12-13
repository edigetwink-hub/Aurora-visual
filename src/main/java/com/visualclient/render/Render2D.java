package com.visualclient.render;

import net.minecraft.client.gui.DrawContext;

public class Render2D {
    // Рисует прямоугольник со скругленными углами
    public static void drawRoundedRect(DrawContext ctx, int x, int y, int width, int height, int radius, int color) {
        // Центральная часть
        ctx.fill(x + radius, y, x + width - radius, y + height, color);
        // Левая и правая части
        ctx.fill(x, y + radius, x + radius, y + height - radius, color);
        ctx.fill(x + width - radius, y + radius, x + width, y + height - radius, color);
        
        // Рисуем углы (упрощенный алгоритм для производительности)
        for (int i = 0; i <= radius; i++) {
            int dx = (int) Math.sqrt(radius * radius - i * i);
            // Левый верхний
            ctx.fill(x + radius - dx, y + i, x + radius, y + i + 1, color);
            // Правый верхний
            ctx.fill(x + width - radius, y + i, x + width - radius + dx, y + i + 1, color);
            // Левый нижний
            ctx.fill(x + radius - dx, y + height - i - 1, x + radius, y + height - i, color);
            // Правый нижний
            ctx.fill(x + width - radius, y + height - i - 1, x + width - radius + dx, y + height - i, color);
        }
    }

    // Рисует контур (обводку) для скругленного прямоугольника
    public static void drawRoundedOutline(DrawContext ctx, int x, int y, int width, int height, int radius, int color) {
        ctx.fill(x + radius, y, x + width - radius, y + 1, color); // Верх
        ctx.fill(x + radius, y + height - 1, x + width - radius, y + height, color); // Низ
        ctx.fill(x, y + radius, x + 1, y + height - radius, color); // Лево
        ctx.fill(x + width - 1, y + radius, x + width, y + height - radius, color); // Право
        
        for (int i = 0; i <= radius; i++) {
            int dx = (int) Math.sqrt(radius * radius - i * i);
            ctx.fill(x + radius - dx, y + i, x + radius - dx + 1, y + i + 1, color); // ЛВ
            ctx.fill(x + width - radius + dx - 1, y + i, x + width - radius + dx, y + i + 1, color); // ПВ
            ctx.fill(x + radius - dx, y + height - i - 1, x + radius - dx + 1, y + height - i, color); // ЛН
            ctx.fill(x + width - radius + dx - 1, y + height - i - 1, x + width - radius + dx, y + height - i, color); // ПН
        }
    }
}
