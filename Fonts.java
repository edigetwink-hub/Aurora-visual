package com.visualclient.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Кастомные шрифты (Inter). Подключаются через assets/auroraclient/font/ui.json и bold.json.
 * Если текст в интерфейсе выглядит чуть выше/ниже, чем нужно, меняй Y_ADJUST (на 1 пиксель).
 */
public final class Fonts {
    public static final int Y_ADJUST = 0;

    private static final Style REGULAR = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("auroraclient", "ui")));
    private static final Style BOLD = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("auroraclient", "bold")));

    private Fonts() {}

    public static Text text(String s, boolean bold) {
        return Text.literal(s).setStyle(bold ? BOLD : REGULAR);
    }

    public static int width(String s, boolean bold) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text(s, bold));
    }

    /** Y для текста, чтобы он стоял по центру блока высотой boxH, начинающегося с boxY. */
    public static int textY(int boxY, int boxH) {
        return boxY + (boxH - 6) / 2 + Y_ADJUST;
    }

    public static void draw(DrawContext ctx, String s, int x, int y, int color, boolean bold) {
        ctx.drawText(MinecraftClient.getInstance().textRenderer, text(s, bold), x, y, color, false);
    }

    public static void drawRight(DrawContext ctx, String s, int rightX, int y, int color, boolean bold) {
        draw(ctx, s, rightX - width(s, bold), y, color, bold);
    }

    public static void drawCentered(DrawContext ctx, String s, int centerX, int y, int color, boolean bold) {
        draw(ctx, s, centerX - width(s, bold) / 2, y, color, bold);
    }
}
