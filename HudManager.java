package com.visualclient.ui.hud;

import com.visualclient.VisualClient;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class HudManager {
    public static final List<HudElement> elements = new ArrayList<>();

    private HudManager() {}

    public static void init() {
        elements.add(new Watermark());
        elements.add(new KeybindsHud());
        elements.add(new ArrayListHud());
        elements.add(new PlayerHud());
        elements.add(new PotionsHud());
        elements.add(new TargetHUD());

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.of(VisualClient.MOD_ID, "aurora_hud"),
                (ctx, tickCounter) -> renderAll(ctx, false)
        );
    }

    public static void renderAll(DrawContext ctx, boolean editing) {
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        for (HudElement e : elements) {
            e.render(ctx, sw, sh, editing);
        }
        if (!editing) Notifications.render(ctx, sw);
    }

    public static void resetAll() {
        for (HudElement e : elements) e.reset();
    }
}
