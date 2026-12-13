package com.visualclient.ui;

import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.core.Setting;
import com.visualclient.core.ThemeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends Screen {
    private final List<Panel> panels = new ArrayList<>();

    public ClickGUI() {
        super(Text.literal("Aurora Visual"));
        int x = 20;
        for (Module.Category category : Module.Category.values()) {
            panels.add(new Panel(category, x, 60, 140));
            x += 150;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftClient.getInstance().options.hudHidden = true;
        ctx.fill(0, 0, width, height, 0x99000000);
        for (Panel panel : panels) panel.render(ctx, mouseX, mouseY);
    }

    @Override
    public void removed() {
        MinecraftClient.getInstance().options.hudHidden = false;
        super.removed();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Panel panel : panels) {
            if (panel.mouseClicked(click.x(), click.y(), click.button())) return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Обработка бинда
        for (Panel panel : panels) {
            if (panel.isBinding) {
                if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                    panel.bindingModule.setKeyBind(0);
                } else {
                    panel.bindingModule.setKeyBind(keyCode);
                }
                panel.isBinding = false;
                panel.bindingModule = null;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }

    public static class Panel {
        private final Module.Category category;
        private final int x, y, width;
        private int height = 20;
        private boolean isBinding = false;
        private Module bindingModule = null;

        public Panel(Module.Category category, int x, int y, int width) {
            this.category = category; this.x = x; this.y = y; this.width = width;
        }

        public void render(DrawContext ctx, int mouseX, int mouseY) {
            List<Module> modules = ModuleManager.modules.stream().filter(m -> m.getCategory() == category).toList();
            
            // Считаем высоту с учетом раскрытых настроек
            height = 20;
            for (Module m : modules) {
                height += 18;
                if (m.isExpanded()) height += (m.getSettings().size() * 18) + 18;
            }

            com.visualclient.render.Render2D.drawRoundedRect(ctx, x, y, width, height, 6, ThemeManager.getBackgroundColor());
            com.visualclient.render.Render2D.drawRoundedRect(ctx, x, y, width, 20, 6, ThemeManager.getAccentColor());
            
            ctx.drawText(MinecraftClient.getInstance().textRenderer, category.name(), x + 8, y + 6, 0xFFFFFFFF, true);

            int currentY = y + 22;
            for (Module module : modules) {
                boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= currentY && mouseY <= currentY + 16;
                if (hovered) com.visualclient.render.Render2D.drawRoundedRect(ctx, x + 2, currentY, width - 4, 16, 4, 0x33FFFFFF);

                int textColor = module.isEnabled() ? ThemeManager.getAccentColor() : ThemeManager.getTextColor();
                ctx.drawText(MinecraftClient.getInstance().textRenderer, module.getName(), x + 8, currentY + 4, textColor, true);
                
                // Бинд
                if (module.getKeyBind() != 0) {
                    String bind = GLFW.glfwGetKeyName(module.getKeyBind(), 0);
                    if (bind != null) ctx.drawText(MinecraftClient.getInstance().textRenderer, "[" + bind.toUpperCase() + "]", x + width - 25, currentY + 4, 0xFFAAAAAA, true);
                }

                currentY += 18;

                // Настройки (если раскрыт)
                if (module.isExpanded()) {
                    for (Setting<?> s : module.getSettings()) {
                        // Слайдеры и кнопки
                        String val = s.getValue() instanceof String ? (String) s.getValue() : String.format("%.2f", s.getValue());
                        ctx.drawText(MinecraftClient.getInstance().textRenderer, s.getName() + ": " + val, x + 15, currentY + 3, 0xFFAAAAAA, true);
                        currentY += 16;
                    }
                    // Кнопка Bind
                    boolean bindHovered = mouseX >= x + 15 && mouseX <= x + 70 && mouseY >= currentY && mouseY <= currentY + 14;
                    com.visualclient.render.Render2D.drawRoundedRect(ctx, x + 15, currentY, 55, 14, 3, isBinding && bindingModule == module ? 0xFFFF5555 : (bindHovered ? 0xFF444444 : 0xFF222222));
                    ctx.drawText(MinecraftClient.getInstance().textRenderer, isBinding && bindingModule == module ? "..." : "Bind", x + 26, currentY + 3, 0xFFFFFFFF, true);
                    
                    currentY += 18;
                }
            }
        }

        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (isBinding) return false;

            List<Module> modules = ModuleManager.modules.stream().filter(m -> m.getCategory() == category).toList();
            int currentY = y + 22;

            for (Module module : modules) {
                if (mouseX >= x && mouseX <= x + width && mouseY >= currentY && mouseY <= currentY + 16) {
                    if (button == 0) { module.toggle(); return true; } // ЛКМ - вкл/выкл
                    if (button == 1) { module.setExpanded(!module.isExpanded()); return true; } // ПКМ - настройки
                }
                currentY += 18;

                if (module.isExpanded()) {
                    for (Setting<?> s : module.getSettings()) {
                        if (mouseX >= x + 15 && mouseX <= x + width - 5 && mouseY >= currentY && mouseY <= currentY + 16 && button == 0) {
                            // Переключение строк (для Ambience)
                            if (s.getValue() instanceof String) {
                                String v = (String) s.getValue();
                                if (v.equals("Day")) ((Setting<String>)s).setValue("Night");
                                else if (v.equals("Night")) ((Setting<String>)s).setValue("Noon");
                                else if (v.equals("Noon")) ((Setting<String>)s).setValue("Midnight");
                                else if (v.equals("Midnight")) ((Setting<String>)s).setValue("Day");
                                else if (v.equals("Clear")) ((Setting<String>)s).setValue("Rain");
                                else if (v.equals("Rain")) ((Setting<String>)s).setValue("Thunder");
                                else if (v.equals("Thunder")) ((Setting<String>)s).setValue("Clear");
                                return true;
                            }
                        }
                        currentY += 16;
                    }
                    // Клик по кнопке Bind
                    if (mouseX >= x + 15 && mouseX <= x + 70 && mouseY >= currentY && mouseY <= currentY + 14 && button == 0) {
                        isBinding = true;
                        bindingModule = module;
                        return true;
                    }
                    currentY += 18;
                }
            }
            return false;
        }
    }
}
