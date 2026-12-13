package com.visualclient.ui;

import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.core.ThemeManager;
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
        ctx.fill(0, 0, width, height, 0x66000000);

        int themeX = 20;
        ctx.drawText(textRenderer, "Aurora Visual", 20, 20, ThemeManager.getAccentColor(), true);

        for (ThemeManager.Theme theme : ThemeManager.Theme.values()) {
            boolean hovered = mouseX >= themeX && mouseX <= themeX + themeButtonWidth && mouseY >= 35 && mouseY <= 35 + themeButtonHeight;
            int bgColor = ThemeManager.getTheme() == theme ? ThemeManager.getAccentColor() : (hovered ? 0xFF333333 : 0xFF1A1A1A);

            ctx.fill(themeX, 35, themeX + themeButtonWidth, 35 + themeButtonHeight, bgColor);
            ctx.drawCenteredTextWithShadow(textRenderer, theme.name(), themeX + themeButtonWidth / 2, 39, 0xFFFFFFFF);

            themeX += themeButtonWidth + 5;
        }

        for (Panel panel : panels) {
            panel.render(ctx, mouseX, mouseY);
        }

        ctx.drawText(textRenderer, "Right Shift - закрыть", 20, height - 20, 0xFFAAAAAA, true);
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

            ctx.fill(x, y, x + width, y + height, ThemeManager.getBackgroundColor());
            ctx.fill(x, y, x + width, y + headerHeight, ThemeManager.getAccentColor());

            ctx.drawText(MinecraftClient.getInstance().textRenderer,
                    category.name(), x + 5, y + 6, 0xFFFFFFFF, true);

            int currentY = y + headerHeight + 2;

            for (Module module : modules) {
                boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= currentY && mouseY <= currentY + buttonHeight;
                if (hovered) {
                    ctx.fill(x + 2, currentY, x + width - 2, currentY + buttonHeight, 0x33FFFFFF);
                }

                int textColor = module.isEnabled() ? ThemeManager.getAccentColor() : ThemeManager.getTextColor();

                ctx.drawText(MinecraftClient.getInstance().textRenderer,
                        module.getName(), x + 8, currentY + 5, textColor, true);

                if (module.isEnabled()) {
                    ctx.fill(x + width - 12, currentY + 6, x + width - 6, currentY + 12, ThemeManager.getAccentColor());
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
