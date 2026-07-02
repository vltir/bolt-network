package com.vltir.bolt.routing;

import com.vltir.bolt.graph.Graph;

import java.util.Map;
import java.util.Set;

public interface RoutableGraph<TId, TWeight extends Comparable<TWeight>> extends Graph<TId, TWeight> {
    Set<TId> getNextSteps(TId current, TId destination);
    Set<TId> getDestinationsViaNeighbor(TId currentNode, TId neighborId);
    Map<TId, Set<TId>> getRoutingSegments(TId currentNode);

}
