package com.vltir.bolt;

import com.vltir.bolt.graph.Edge;
import com.vltir.bolt.graph.Graph;
import com.vltir.bolt.graph.Node;
import com.vltir.bolt.routing.ApspAlgorithm;
import com.vltir.bolt.routing.RoutableGraph;
import com.vltir.bolt.routing.RoutingTable;

import java.util.*;

public class ConcurrentRoutableGraph<TId, TWeight extends Comparable<TWeight>> implements RoutableGraph<TId, TWeight> {
    private final Graph<TId, TWeight> innerGraph;
    private final ApspAlgorithm<TId, TWeight> apspAlgorithm;
    private RoutingTable<TId, TWeight> routingTable;

    public ConcurrentRoutableGraph(Graph<TId, TWeight> innerGraph, ApspAlgorithm<TId, TWeight> apspAlgorithm) {
        this.innerGraph = Objects.requireNonNull(innerGraph);
        this.apspAlgorithm = Objects.requireNonNull(apspAlgorithm);
        rebuildRouting();
    }

    private void rebuildRouting() {
        this.routingTable = this.apspAlgorithm.calculateRouting(innerGraph);
    }


    @Override
    public Set<TId> getNextSteps(TId current, TId destination) {
        return routingTable.getNextNodes(current, destination);
    }

    @Override
    public Set<TId> getDestinationsViaNeighbor(TId currentNode, TId neighborId) {
        Set<TId> optimalDestinations = new HashSet<>();
        for (Node<TId> destinationNode : innerGraph.getNodes()) {
            TId destId = destinationNode.getId();

            if (destId.equals(currentNode)) continue;

            Set<TId> nextHops = routingTable.getNextNodes(currentNode, destId);
            if (nextHops.contains(neighborId)) {
                optimalDestinations.add(destId);
            }
        }
        return optimalDestinations;
    }

    @Override
    public Map<TId, Set<TId>> getRoutingSegments(TId currentNode) {
        Map<TId, Set<TId>> segments = new HashMap<>();

        for (Edge<TId, TWeight> edge : innerGraph.getAdjacentEdges(currentNode)) {
            TId neighborId = edge.getSourceId().equals(currentNode) ? edge.getTargetId() : edge.getSourceId();

            Set<TId> destinations = getDestinationsViaNeighbor(currentNode, neighborId);
            segments.put(neighborId, destinations);
        }

        return segments;
    }

    @Override
    public Collection<Node<TId>> getNodes() {
        return innerGraph.getNodes();
    }

    @Override
    public Collection<Edge<TId, TWeight>> getEdges() {
        return innerGraph.getEdges();
    }

    @Override
    public Collection<Edge<TId, TWeight>> getAdjacentEdges(TId nodeId) {
        return innerGraph.getAdjacentEdges(nodeId);
    }

    @Override
    public void addNode(Node<TId> node) {
        innerGraph.addNode(node);
        rebuildRouting();
    }

    @Override
    public void removeNode(TId nodeId) {
        innerGraph.removeNode(nodeId);
        rebuildRouting();
    }

    @Override
    public void addEdge(TId sourceId, TId targetId, TWeight weight) {
        innerGraph.addEdge(sourceId, targetId, weight);
        rebuildRouting();
    }

    @Override
    public void removeEdge(TId sourceId, TId targetId) {
        innerGraph.removeEdge(sourceId, targetId);
        rebuildRouting();
    }
}
