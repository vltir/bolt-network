package com.vltir.bolt.graph;

import java.util.*;

public class MemoryGraph<TId, TWeight> implements Graph<TId, TWeight> {
    private final Map<TId, Node<TId>> nodes = new HashMap<>();
    private final Map<TId, Map<TId, Edge<TId, TWeight>>> adjacencyMap = new HashMap<>();

    @Override
    public Collection<Node<TId>> getNodes() {
        return nodes.values();
    }

    @Override
    public Collection<Edge<TId, TWeight>> getEdges() {
        List<Edge<TId, TWeight>> allEdges = new ArrayList<>();
        for (var map : adjacencyMap.values()) {
            allEdges.addAll(map.values());
        }
        return allEdges;
    }

    @Override
    public Collection<Edge<TId, TWeight>> getAdjacentEdges(TId nodeId) {
        if (!adjacencyMap.containsKey(nodeId)) {
            return Collections.emptyList();
        }
        return adjacencyMap.get(nodeId).values();
    }

    @Override
    public void addNode(Node<TId> node) {
        nodes.putIfAbsent(node.getId(), node);
        adjacencyMap.putIfAbsent(node.getId(), new HashMap<>());
    }

    @Override
    public void removeNode(TId nodeId) {
        nodes.remove(nodeId);
        adjacencyMap.remove(nodeId);
        for (var neighbors : adjacencyMap.values()) {
            neighbors.remove(nodeId);
        }
    }

    @Override
    public void addEdge(TId sourceId, TId targetId, TWeight weight) {
        addNode(new DefaultNode<>(sourceId));
        addNode(new DefaultNode<>(targetId));

        adjacencyMap.get(sourceId).put(targetId, new DefaultEdge<>(sourceId, targetId, weight));
        adjacencyMap.get(targetId).put(sourceId, new DefaultEdge<>(targetId, sourceId, weight));
    }

    @Override
    public void removeEdge(TId sourceId, TId targetId) {
        if (adjacencyMap.containsKey(sourceId)) {
            adjacencyMap.get(sourceId).remove(targetId);
        }
        if (adjacencyMap.containsKey(targetId)) {
            adjacencyMap.get(targetId).remove(sourceId);
        }
    }
}
