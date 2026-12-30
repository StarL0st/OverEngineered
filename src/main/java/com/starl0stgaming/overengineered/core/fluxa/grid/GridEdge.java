package com.starl0stgaming.overengineered.core.fluxa.grid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.starl0stgaming.overengineered.Overengineered;
import com.starl0stgaming.overengineered.util.AABBUtil;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public record GridEdge(UUID a, UUID b, AABB bounds, ResourceLocation material) {
    public static final Codec<GridEdge> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUIDUtil.CODEC.fieldOf("a").forGetter(GridEdge::a),
                    UUIDUtil.CODEC.fieldOf("b").forGetter(GridEdge::b),
                    AABBUtil.AABB_CODEC.fieldOf("bounds").forGetter(GridEdge::bounds),
                    ResourceLocation.CODEC.fieldOf("material").forGetter(GridEdge::material)
            ).apply(instance, GridEdge::new));

    public static final ResourceLocation DEFAULT_MATERIAL =
            ResourceLocation.fromNamespaceAndPath(Overengineered.MODID, "default");

    public static AABB boundsBetween(GridPosition a, GridPosition b) {
        return cell(a).minmax(cell(b));
    }

    private static AABB cell(GridPosition pos) {
        Vec3 min = GridCalculator.gridPosToWorldPos(pos);
        return new AABB(min, min.add(GridCalculator.GRID_WIDTH, GridCalculator.GRID_WIDTH, GridCalculator.GRID_WIDTH));
    }
}
