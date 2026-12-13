package com.visualclient;

import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.ui.ClickGUI;
import com.visualclient.ui.HudEditor;
import com.visualclient.ui.hud.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VisualClient implements ClientModInitializer {
    public static final String MOD_ID = "visualclient";
    public static final String VERSION = "1.0.2";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    
    private static KeyBinding openGuiKey;
    private static KeyBinding openHudEditorKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        Watermark.init();
        ArrayListHud.init(); 
        KeybindsHud.init();
        TargetHUD.init();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.visualclient.clickgui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        openHudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.visualclient.hudeditor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGUI());
                else client.setScreen(null); 
            }
            while (openHudEditorKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HudEditor());
                else client.setScreen(null); 
            }

            // ИСПРАВЛЕНО: Используем client.getWindow() вместо long
            if (client.currentScreen == null) {
                for (Module m : ModuleManager.modules) {
                    if (m.getKeyBind() != 0) {
                        if (InputUtil.isKeyPressed(client.getWindow(), m.getKeyBind())) {
                            if (!m.isEnabled()) m.setEnabled(true);
                        } else {
                            if (m.isEnabled() && (m.getName().equals("Zoom") || m.getName().equals("FreeLook"))) {
                                m.setEnabled(false);
                            }
                        }
                    }
                }
            }

            for (Module m : ModuleManager.modules) {
                if (m.isEnabled()) m.onTick();
            }
        });
    }
}
