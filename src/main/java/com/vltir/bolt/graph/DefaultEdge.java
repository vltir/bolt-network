package com.vltir.bolt.graph;

import java.util.Objects;

public record DefaultEdge<TId, TWeight>(TId getSourceId, TId getTargetId, TWeight getWeight) implements Edge<TId, TWeight> {
    public DefaultEdge {
        Objects.requireNonNull(getSourceId, "Source ID cannot be null");
        Objects.requireNonNull(getTargetId, "Target ID cannot be null");
        Objects.requireNonNull(getWeight, "Weight cannot be null");
    }
}
