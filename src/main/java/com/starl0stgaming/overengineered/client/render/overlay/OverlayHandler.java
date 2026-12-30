package com.starl0stgaming.overengineered.client.render.overlay;

import com.starl0stgaming.overengineered.Overengineered;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import java.util.HashMap;
import java.util.Map;

public class OverlayHandler {
    private HashMap<OverlayInfo, OverlayRender> overlays;

    public OverlayHandler() {
        this.overlays = new HashMap<>();
    }

    public void registerOverlay(OverlayInfo info, OverlayRender renderer) {
        this.overlays.put(info, renderer);
    }

    public void registerOverlaysToMC(RegisterGuiLayersEvent event) {
        for(Map.Entry<OverlayInfo, OverlayRender> entry : this.getOverlays().entrySet()) {
            event.registerAbove(entry.getKey().getGuiLayer(),
                    ResourceLocation.fromNamespaceAndPath(Overengineered.MODID, entry.getKey().identifier),
                    ((guiGraphics, deltaTracker) -> {
                        entry.getValue().renderOverlay(guiGraphics, deltaTracker);
                    }));
        }
    }

    public HashMap<OverlayInfo, OverlayRender> getOverlays() {
        return overlays;
    }

    @FunctionalInterface
    public interface OverlayRender {
        void renderOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker);
    }

    public static class OverlayInfo {
        private String identifier;
        private ResourceLocation guiLayer;

        public OverlayInfo() {}

        public String getIdentifier() {
            return identifier;
        }

        public void setIdentifier(String identifier) {
            this.identifier = identifier;
        }

        public ResourceLocation getGuiLayer() {
            return guiLayer;
        }

        public void setGuiLayer(ResourceLocation guiLayer) {
            this.guiLayer = guiLayer;
        }
    }
}
