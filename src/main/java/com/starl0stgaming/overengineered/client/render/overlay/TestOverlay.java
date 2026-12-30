package com.starl0stgaming.overengineered.client.render.overlay;

import com.starl0stgaming.overengineered.client.OverengineeredClient;
import com.starl0stgaming.overengineered.client.render.fluxa.GridRenderer;
import com.starl0stgaming.overengineered.core.fluxa.grid.GridCalculator;
import com.starl0stgaming.overengineered.core.registry.OEItemRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.stream.Collectors;

public class TestOverlay implements OverlayHandler.OverlayRender {
    @Override
    public void renderOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        if(!OverengineeredClient.MC_CLIENT.player.isHolding(OEItemRegistry.DEBUG_WAND.asItem())) return;

        guiGraphics.renderItem(new ItemStack(Items.OBSIDIAN), 256, 450);
        GridRenderer.getInstance().getRenderNodes()
                .values()
                .stream()
                .filter(n -> n.getPosition().equals(GridCalculator.toGridPosition(OverengineeredClient.MC_CLIENT.hitResult.getLocation()))).collect(Collectors.toSet());

        guiGraphics.renderTooltip(OverengineeredClient.MC_CLIENT.font,
                Component.literal(
                        "e"
                ), OverengineeredClient.MC_CLIENT.getWindow().getWidth() / 4, OverengineeredClient.MC_CLIENT.getWindow().getGuiScaledHeight() / 2);
    }
}
