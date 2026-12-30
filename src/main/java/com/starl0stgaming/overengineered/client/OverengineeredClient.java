package com.starl0stgaming.overengineered.client;

import com.starl0stgaming.overengineered.client.render.outline.OutlineRenderer;
import com.starl0stgaming.overengineered.client.render.overlay.OverlayHandler;
import com.starl0stgaming.overengineered.client.render.overlay.TestOverlay;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public class OverengineeredClient {
    public static final Minecraft MC_CLIENT = Minecraft.getInstance();

    public static double mouseScrollDelta;

    public static double getMouseScrollDelta() {
        return mouseScrollDelta;
    }

    public static void setMouseScrollDelta(double mouseScrollDelta) {
        OverengineeredClient.mouseScrollDelta = mouseScrollDelta;
    }

    public static final OutlineRenderer OUTLINE_RENDERER = new OutlineRenderer();
    public static final OverlayHandler OVERLAY_HANDLER = new OverlayHandler();

    public static void initializeOverlays() {
        OverlayHandler.OverlayInfo info = new OverlayHandler.OverlayInfo();
        info.setIdentifier("test_overlay");
        info.setGuiLayer(VanillaGuiLayers.HOTBAR);
        OVERLAY_HANDLER.registerOverlay(info, new TestOverlay());
    }
}
