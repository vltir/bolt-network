package com.vltir.bolt.math;

public class DoubleWeightOperations implements WeightOperations<Double> {
    @Override
    public Double zero() {
        return 0.0;
    }

    @Override
    public Double infinity() {
        return Double.POSITIVE_INFINITY;
    }

    @Override
    public Double add(Double a, Double b) {
        if (a.equals(Double.POSITIVE_INFINITY) || b.equals(Double.POSITIVE_INFINITY)) {
            return Double.POSITIVE_INFINITY;
        }
        return a + b;
    }
}
