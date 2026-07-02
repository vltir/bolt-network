package com.vltir.bolt.routing;

import java.util.Set;

public interface RoutingTable<TId, TWeight> {
    Set<TId> getNextNodes(TId startId, TId targetId);
    TWeight getShortestDistance(TId startId, TId targetId);

}
