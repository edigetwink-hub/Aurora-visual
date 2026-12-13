package com.visualclient;

import com.visualclient.core.Config;
import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import com.visualclient.ui.ClickGUI;
import com.visualclient.ui.HudEditor;
import com.visualclient.ui.hud.HudManager;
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
    public static final String VERSION = "1.0.3";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding openGuiKey;
    private static KeyBinding openHudEditorKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        HudManager.init();
        Config.load();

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

            for (Module m : ModuleManager.modules) {
                int key = m.getKeyBind();
                boolean down = key != 0 && InputUtil.isKeyPressed(client.getWindow(), key);
                if (client.currentScreen == null && key != 0) {
                    if (m.isHoldMode()) {
                        if (down != m.isEnabled()) m.setEnabled(down);
                    } else if (down && !m.isKeyDown()) {
                        m.toggle();
                    }
                }
                m.setKeyDown(down);
            }

            for (Module m : ModuleManager.modules) {
                if (m.isEnabled()) m.onTick();
            }
        });
    }
}
