package com.vltir.bolt;

import com.vltir.bolt.graph.Graph;
import com.vltir.bolt.graph.MemoryGraph;
import com.vltir.bolt.math.DoubleWeightOperations;
import com.vltir.bolt.math.WeightOperations;
import com.vltir.bolt.routing.ApspAlgorithm;
import com.vltir.bolt.routing.MultiSourceDijkstraApsp;
import com.vltir.bolt.routing.RoutableGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RoutableGraphTest {
    private ApspAlgorithm<String, Double> algorithm;
    private Graph<String, Double> baseGraph;

    @BeforeEach
    void setUp() {
        WeightOperations<Double> weightOps = new DoubleWeightOperations();
        algorithm = new MultiSourceDijkstraApsp<>(weightOps);
        baseGraph = new MemoryGraph<>();
    }

    @Test
    void testGetRoutingSegments_GroupsDestinationsCorrectlyByNeighbor() {
        // ARRANGE
        baseGraph.addEdge("A", "B", 1.0);
        baseGraph.addEdge("B", "D", 1.0);
        baseGraph.addEdge("D", "E", 1.0);

        baseGraph.addEdge("A", "C", 1.0);
        baseGraph.addEdge("C", "F", 1.0);

        // ACT
        RoutableGraph<String, Double> routableGraph = new ConcurrentRoutableGraph<>(baseGraph, algorithm);

        Map<String, Set<String>> segments = routableGraph.getRoutingSegments("A");

        // ASSERT
        assertEquals(2, segments.size());
        assertTrue(segments.containsKey("B"));
        assertTrue(segments.containsKey("C"));

        Set<String> segmentB = segments.get("B");
        assertEquals(3, segmentB.size());
        assertTrue(segmentB.contains("B"));
        assertTrue(segmentB.contains("D"));
        assertTrue(segmentB.contains("E"));

        Set<String> segmentC = segments.get("C");
        assertEquals(2, segmentC.size());
        assertTrue(segmentC.contains("C"));
        assertTrue(segmentC.contains("F"));

        assertFalse(segmentB.contains("F"));
    }
}
