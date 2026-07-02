package com.vltir.bolt.routing;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

public class ConcurrentRoutingTable<TId, TWeight extends Comparable<TWeight>> implements RoutingTable<TId, TWeight> {
    private final Map<TId, Map<TId, Set<TId>>> nextMatrix;
    private final Map<TId, Map<TId, TWeight>> distanceMatrix;
    private final TWeight infinity;

    public ConcurrentRoutingTable(Map<TId, Map<TId, Set<TId>>> nextMatrix, Map<TId, Map<TId, TWeight>> distanceMatrix, TWeight infinity) {
        this.nextMatrix = nextMatrix;
        this.distanceMatrix = distanceMatrix;
        this.infinity = infinity;
    }

    @Override
    public Set<TId> getNextNodes(TId startId, TId targetId) {
        if (nextMatrix.containsKey(startId) && nextMatrix.get(startId).containsKey(targetId)) {
            return Collections.unmodifiableSet(nextMatrix.get(startId).get(targetId));
        }
        return Collections.emptySet();
    }

    @Override
    public TWeight getShortestDistance(TId startId, TId targetId) {
        if (distanceMatrix.containsKey(startId) && distanceMatrix.get(startId).containsKey(targetId)) {
            return distanceMatrix.get(startId).get(targetId);
        }
        return infinity;
    }
}
