package com.vltir.bolt.routing;

import com.vltir.bolt.graph.Graph;

public interface ApspAlgorithm<TId, TWeight extends Comparable<TWeight>> {
    RoutingTable<TId, TWeight> calculateRouting(Graph<TId, TWeight> graph);
}
