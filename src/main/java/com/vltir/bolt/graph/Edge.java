package com.vltir.bolt.graph;

public interface Edge<TId, TWeight> {
    TId getSourceId();
    TId getTargetId();
    TWeight getWeight();
}
