package com.vltir.bolt.graph;

import java.util.Objects;

public record DefaultNode<TId>(TId getId) implements Node<TId> {
    public DefaultNode {
        Objects.requireNonNull(getId, "Node ID cannot be null");
    }
}
