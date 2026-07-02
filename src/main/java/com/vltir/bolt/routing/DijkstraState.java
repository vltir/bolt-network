package com.vltir.bolt.routing;

import com.vltir.bolt.math.WeightOperations;

import java.util.*;

public class DijkstraState<TId, TWeight extends Comparable<TWeight>> {
    private final TId startNode;
    private final WeightOperations<TWeight> weightOps;
    private final Map<TId, TWeight> distances = new HashMap<>();
    private final Map<TId, Set<TId>> predecessors = new HashMap<>();
    private final PriorityQueue<Vertex<TId, TWeight>> priorityQueue;


    public DijkstraState(TId startNode, List<TId> allNodes, WeightOperations<TWeight> weightOps) {
        this.startNode = startNode;
        this.weightOps = weightOps;
        this.priorityQueue = new PriorityQueue<>(Comparator.comparing(Vertex::weight));

        for (TId node : allNodes) {
            distances.put(node, weightOps.infinity());
            predecessors.put(node, new HashSet<>());
        }

        distances.put(startNode, weightOps.zero());
        priorityQueue.add(new Vertex<>(startNode, weightOps.zero()));
    }

    public boolean isEmpty() {
        return priorityQueue.isEmpty();
    }

    public PriorityQueue<Vertex<TId, TWeight>> getPriorityQueue() {
        return priorityQueue;
    }

    public Vertex<TId, TWeight> extractMin() {
        return priorityQueue.poll();
    }

    public TWeight getDistance(TId node) {
        return distances.getOrDefault(node, weightOps.infinity());
    }

    public Map<TId, Set<TId>> getPredecessors() {
        return predecessors;
    }

    public Map<TId, TWeight> getDistances() {
        return distances;
    }

    public void relax(TId u, TId v, TWeight edgeWeight) {
        TWeight distU = distances.get(u);
        if (distU == null || distU.equals(weightOps.infinity())) {
            return;
        }

        TWeight newDist = weightOps.add(distU, edgeWeight);
        TWeight currentDistV = distances.get(v);

        if (newDist.compareTo(currentDistV) < 0) {
            distances.put(v, newDist);

            Set<TId> preds = predecessors.get(v);
            preds.clear();
            preds.add(u);

            priorityQueue.add(new Vertex<>(v, newDist));
        }
        else if (newDist.compareTo(currentDistV) == 0 && !v.equals(startNode)) {
            predecessors.get(v).add(u);
        }
    }
}
