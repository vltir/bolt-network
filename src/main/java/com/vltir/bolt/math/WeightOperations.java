package com.vltir.bolt.math;

public interface WeightOperations<TWeight> {
    TWeight zero();
    TWeight infinity();
    TWeight add(TWeight a, TWeight b);
}
