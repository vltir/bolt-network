package com.vltir.bolt.graph;

import java.util.Collection;

public interface Graph<TId, TWeight> {
    Collection<Node<TId>> getNodes();
    Collection<Edge<TId, TWeight>> getEdges();
    Collection<Edge<TId, TWeight>> getAdjacentEdges(TId nodeId);
    void addNode(Node<TId> node);
    void removeNode(TId nodeId);
    void addEdge(TId sourceId, TId targetId, TWeight weight);
    void removeEdge(TId sourceId, TId targetId);

}
