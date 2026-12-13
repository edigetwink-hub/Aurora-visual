package com.visualclient;

import com.visualclient.core.ModuleManager;
import com.visualclient.ui.ClickGUI;
import com.visualclient.ui.hud.ArrayListHud;
import com.visualclient.ui.hud.KeybindsHud;
import com.visualclient.ui.hud.TargetHUD;
import com.visualclient.ui.hud.Watermark;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VisualClient implements ClientModInitializer {
    public static final String MOD_ID = "visualclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Aurora Visual initializing...");

        ModuleManager.init();
        
        // Подключаем все HUD
        Watermark.init();
        ArrayListHud.init(); 
        KeybindsHud.init();
        TargetHUD.init();

        KeyBinding.Category category = KeyBinding.Category.create(
                Identifier.of(MOD_ID, "main")
        );

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualclient.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGUI());
                } else {
                    client.setScreen(null); 
                }
            }
        });

        LOGGER.info("Aurora Visual ready.");
    }
}
