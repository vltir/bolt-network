package com.vltir.bolt.routing;

import com.vltir.bolt.math.WeightOperations;
import com.vltir.bolt.graph.Edge;
import com.vltir.bolt.graph.Graph;
import com.vltir.bolt.graph.Node;

import java.util.*;

public class MultiSourceDijkstraApsp<TId, TWeight extends Comparable<TWeight>> implements ApspAlgorithm<TId, TWeight> {

    private final WeightOperations<TWeight> weightOps;
    private final PathInverter<TId> pathInverter;

    public MultiSourceDijkstraApsp(WeightOperations<TWeight> weightOps) {
        this.weightOps = Objects.requireNonNull(weightOps);
        this.pathInverter = new PathInverter<>();
    }

    @Override
    public RoutingTable<TId, TWeight> calculateRouting(Graph<TId, TWeight> graph) {
        List<TId> allNodes = graph.getNodes().stream()
                .map(Node::getId)
                .toList();

        Map<TId, Map<TId, TWeight>> distanceMatrix = new HashMap<>();
        Map<TId, Map<TId, Set<TId>>> nextMatrix = new HashMap<>();

        for (TId startNode : allNodes) {
            DijkstraState<TId, TWeight> state = new DijkstraState<>(startNode, allNodes, weightOps);

            while (!state.isEmpty()) {
                var current = state.extractMin();
                TId u = current.id();

                if (current.weight().compareTo(state.getDistance(u)) > 0) {
                    continue;
                }

                for (Edge<TId, TWeight> edge : graph.getAdjacentEdges(u)) {
                    TId v = edge.getSourceId().equals(u) ? edge.getTargetId() : edge.getSourceId();
                    state.relax(u, v, edge.getWeight());
                }
            }

            distanceMatrix.put(startNode, state.getDistances());

            Map<TId, Set<TId>> nextHopsForStart = pathInverter.invertToNextHops(startNode, state.getPredecessors());
            nextMatrix.put(startNode, nextHopsForStart);
        }

        return new ConcurrentRoutingTable<>(nextMatrix, distanceMatrix, weightOps.infinity());
    }
}
