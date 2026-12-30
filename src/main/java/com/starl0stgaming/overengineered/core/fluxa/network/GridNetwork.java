package com.starl0stgaming.overengineered.core.fluxa.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.starl0stgaming.overengineered.Overengineered;
import com.starl0stgaming.overengineered.core.fluxa.grid.GridCalculator;
import com.starl0stgaming.overengineered.core.fluxa.grid.GridEdge;
import com.starl0stgaming.overengineered.core.fluxa.grid.GridNode;

import net.minecraft.core.UUIDUtil;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.stream.Collectors;

public class GridNetwork {
    private HashMap<UUID, GridNode> nodes;
    public UUID identifier;

    private HashMap<UUIDPair, GridEdge> edges;

    public static final Codec<GridNetwork> GRID_NETWORK_CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, GridNode.GRID_NODE_CODEC).fieldOf("nodes").forGetter(GridNetwork::getNodes),
                UUIDUtil.CODEC.fieldOf("identifier").forGetter(GridNetwork::getIdentifier),
                GridEdge.CODEC.listOf().<Map<UUIDPair, GridEdge>>xmap(
                        list -> list.stream().collect(Collectors.toMap(e -> UUIDPair.of(e.a(), e.b()), e -> e, (x, y) -> y)),
                        map -> List.copyOf(map.values())).optionalFieldOf("edges", Map.of()).forGetter(GridNetwork::getEdges)
        ).apply(instance, GridNetwork::new));


    private GridNetwork(Map<UUID, GridNode> nodes, UUID identifier, Map<UUIDPair, GridEdge> edges) {
        this.nodes = new HashMap<>(nodes);
        this.identifier = identifier;
        this.edges = new HashMap<>(edges);
    }

    public GridNetwork() {
        this.nodes = new HashMap<>();
        this.edges = new HashMap<>();

        this.identifier = UUID.randomUUID();
    }

    public UUID getIdentifier() {
        return identifier;
    }

    public HashMap<UUID, GridNode> getNodes() {
        return nodes;
    }

    public HashMap<UUIDPair, GridEdge> getEdges() {
        return edges;
    }

    public Set<UUIDPair> connectionPairs() {
        return new HashSet<>(this.edges.keySet());
    }

    public GridEdge raycast(Vec3 from, Vec3 to) {
        GridEdge closest = null;
        double best = Double.MAX_VALUE;
        for(GridEdge edge : this.edges.values()) {
            var hit = edge.bounds().clip(from, to);
            if(hit.isEmpty()) continue;
            double distance = hit.get().distanceToSqr(from);
            if(distance < best) {
                best = distance;
                closest = edge;
            }
        }
        return closest;
    }

    public UUIDPair checkIntercept(Vec3 pos) {
        return this.edges.entrySet().stream()
                .filter(entry -> entry.getValue().bounds().contains(pos))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    public boolean addConnection(UUID id1, UUID id2) {
        if(!this.nodes.containsKey(id1) || !this.nodes.containsKey(id2)) {
            Overengineered.LOGGER.error("[NETWORK] ERROR: Neither nodes are in network! (" + this.getIdentifier().toString() +")");
            return false;
        }

        var node1 = this.nodes.get(id1);
        var node2 = this.nodes.get(id2);

        var pos1 = GridCalculator.gridPosToWorldPos(node1.getPosition());
        var pos2 = GridCalculator.gridPosToWorldPos(node2.getPosition());

        if(GridCalculator.getDirectionBetween(pos1, pos2) == null) return false;

        node1.addNeighbor(node2.getIdentifier());
        node2.addNeighbor(node1.getIdentifier());

        this.edges.putIfAbsent(UUIDPair.of(id1, id2), new GridEdge(id1, id2,
                GridEdge.boundsBetween(node1.getPosition(), node2.getPosition()),
                GridEdge.DEFAULT_MATERIAL));
        return true;
    }

    public Set<UUID> neighbors(UUID node) {
        return this.nodes.get(node).getNeighbors();
    }

    public void bfs(UUID start, NodeVisitor visitor) {
        if(!nodes.containsKey(start)) return;

        Set<UUID> visited = new HashSet<>();
        Deque<UUID> frontier = new ArrayDeque<>();
        frontier.add(start);
        visited.add(start);

        int depth = 0;
        while(!frontier.isEmpty()) {
            int levelSize = frontier.size();
            for(int i = 0; i < levelSize; i++) {
                UUID id = frontier.poll();
                GridNode node = nodes.get(id);
                if(node == null) continue;
                if(!visitor.visit(node, depth)) return;
                for(UUID neighbor : node.getNeighbors()) {
                    if(visited.add(neighbor)) {
                        frontier.add(neighbor);
                    }
                }
                depth++;
            }
        }
    }

    public List<Set<UUID>> connectedComponents() {
        List<Set<UUID>> components = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for(UUID id : nodes.keySet()) {
            if(seen.contains(id)) continue;
            Set<UUID> component = new HashSet<>();
            bfs(id, (node, depth) -> {
                component.add(node.getIdentifier());
                return true;
            });
            seen.addAll(component);
            components.add(component);
        }
        return components;
    }

    public void absorb(GridNetwork other) {
        other.getNodes().values().forEach(this::addNode);
        this.edges.putAll(other.getEdges());
    }

    public boolean addNode(GridNode node) {
        node.setParentNetwork(this.identifier);
        return this.nodes.put(node.getIdentifier(), node) != null;
    }

    public boolean removeNode(UUID identifier) {
        nodes.get(identifier).setParentNetwork(null);
        return this.nodes.remove(identifier) instanceof GridNode;
    }

    public GridNode getNode(UUID identifier) {
        return this.nodes.get(identifier);
    }

    public boolean hasNode(UUID identifier) {
        return this.nodes.containsKey(identifier);
    }

    public boolean hasNode(GridNode node) {
        return this.nodes.containsValue(node);
    }

    public record UUIDPair(UUID first, UUID second) {
        public static final Codec<UUIDPair> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        UUIDUtil.CODEC.fieldOf("first").forGetter(UUIDPair::first),
                        UUIDUtil.CODEC.fieldOf("second").forGetter(UUIDPair::second)
                ).apply(instance, UUIDPair::new));

        public static UUIDPair of(UUID a, UUID b) {
            return a.compareTo(b) <= 0 ? new UUIDPair(a, b) : new UUIDPair(b, a);
        }
    }

    @FunctionalInterface
    public interface NodeVisitor {
        boolean visit(GridNode node, int depth);
    }
}
