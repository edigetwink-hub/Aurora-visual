package com.visualclient.ui;

import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.core.ThemeManager;
import com.visualclient.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends Screen {
    private final List<Panel> panels = new ArrayList<>();
    private final int themeButtonWidth = 60;
    private final int themeButtonHeight = 16;

    public ClickGUI() {
        super(Text.literal("Aurora Visual"));
        int x = 20;
        for (Module.Category category : Module.Category.values()) {
            panels.add(new Panel(category, x, 60, 130));
            x += 140;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // ПРИНУДИТЕЛЬНО СКРЫВАЕМ ВАНИЛЬНЫЙ ХУД
        MinecraftClient.getInstance().options.hudHidden = true;

        // Затемняем фон игры (Эффект Glass)
        ctx.fill(0, 0, width, height, 0x99000000);

        // Отрисовка заголовка (логотипа)
        ctx.drawText(textRenderer, "Aurora Visual", 20, 20, ThemeManager.getAccentColor(), true);

        // Отрисовка кнопок тем (Blur, Glass, Dark)
        int themeX = 20;
        for (ThemeManager.Theme theme : ThemeManager.Theme.values()) {
            boolean hovered = mouseX >= themeX && mouseX <= themeX + themeButtonWidth && mouseY >= 35 && mouseY <= 35 + themeButtonHeight;
            int bgColor = ThemeManager.getTheme() == theme ? ThemeManager.getAccentColor() : (hovered ? 0xFF333333 : 0xFF1A1A1A);
            
            // Делаем кнопки тем скругленными
            Render2D.drawRoundedRect(ctx, themeX, 35, themeButtonWidth, themeButtonHeight, 4, bgColor);
            ctx.drawCenteredTextWithShadow(textRenderer, theme.name(), themeX + themeButtonWidth / 2, 39, 0xFFFFFFFF);
            
            themeX += themeButtonWidth + 5;
        }

        // Отрисовка панелей модулей
        for (Panel panel : panels) {
            panel.render(ctx, mouseX, mouseY);
        }
        
        // Кастомный курсор (кружок вместо стрелочки)
        Render2D.drawRoundedRect(ctx, mouseX - 3, mouseY - 3, 6, 6, 3, ThemeManager.getAccentColor());
        
        ctx.drawText(textRenderer, "Right Shift - закрыть", 20, height - 20, 0xFFAAAAAA, true);
    }

    @Override
    public void removed() {
        // ВОЗВРАЩАЕМ ВАНИЛЬНЫЙ ХУД, КОГДА МЕНЮ ЗАКРЫВАЕТСЯ
        MinecraftClient.getInstance().options.hudHidden = false;
        super.removed();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int themeX = 20;
        for (ThemeManager.Theme theme : ThemeManager.Theme.values()) {
            if (click.x() >= themeX && click.x() <= themeX + themeButtonWidth && click.y() >= 35 && click.y() <= 35 + themeButtonHeight) {
                ThemeManager.setTheme(theme);
                return true;
            }
            themeX += themeButtonWidth + 5;
        }

        for (Panel panel : panels) {
            if (panel.mouseClicked(click.x(), click.y(), click.button())) return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() { return false; }

    public static class Panel {
        private final Module.Category category;
        private final int x, y, width;
        private final int headerHeight = 20;
        private final int buttonHeight = 18;

        public Panel(Module.Category category, int x, int y, int width) {
            this.category = category;
            this.x = x;
            this.y = y;
            this.width = width;
        }

        public void render(DrawContext ctx, int mouseX, int mouseY) {
            List<Module> modules = ModuleManager.modules.stream()
                    .filter(m -> m.getCategory() == category).toList();

            int height = headerHeight + (modules.size() * buttonHeight) + 5;

            // Отрисовка фона панели со скруглением
            Render2D.drawRoundedRect(ctx, x, y, width, height, 6, ThemeManager.getBackgroundColor());
            
            // Отрисовка заголовка панели
            Render2D.drawRoundedRect(ctx, x, y, width, headerHeight, 6, ThemeManager.getAccentColor());
            // Закрашиваем нижние углы заголовка, чтобы они не были круглыми
            ctx.fill(x, y + headerHeight - 6, x + width, y + headerHeight, ThemeManager.getAccentColor());
            
            ctx.drawText(MinecraftClient.getInstance().textRenderer, 
                    category.name(), x + 8, y + 6, 0xFFFFFFFF, true);

            int currentY = y + headerHeight + 2;

            for (Module module : modules) {
                boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= currentY && mouseY <= currentY + buttonHeight;
                
                if (hovered) {
                    Render2D.drawRoundedRect(ctx, x + 2, currentY, width - 4, buttonHeight, 4, 0x33FFFFFF);
                }

                int textColor = module.isEnabled() ? ThemeManager.getAccentColor() : ThemeManager.getTextColor();
                ctx.drawText(MinecraftClient.getInstance().textRenderer, 
                        module.getName(), x + 10, currentY + 5, textColor, true);

                // Индикатор включения (тоже скругленный)
                if (module.isEnabled()) {
                    Render2D.drawRoundedRect(ctx, x + width - 14, currentY + 6, 8, 6, 3, ThemeManager.getAccentColor());
                }

                currentY += buttonHeight;
            }
        }

        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0) {
                List<Module> modules = ModuleManager.modules.stream()
                        .filter(m -> m.getCategory() == category).toList();
                int currentY = y + headerHeight + 2;

                for (Module module : modules) {
                    if (mouseX >= x && mouseX <= x + width && mouseY >= currentY && mouseY <= currentY + buttonHeight) {
                        module.toggle();
                        return true;
                    }
                    currentY += buttonHeight;
                }
            }
            return false;
        }
    }
}
