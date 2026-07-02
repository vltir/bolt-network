package com.vltir.bolt;

import com.vltir.bolt.graph.Graph;
import com.vltir.bolt.graph.MemoryGraph;
import com.vltir.bolt.math.DoubleWeightOperations;
import com.vltir.bolt.math.WeightOperations;
import com.vltir.bolt.routing.ApspAlgorithm;
import com.vltir.bolt.routing.MultiSourceDijkstraApsp;
import com.vltir.bolt.routing.RoutingTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;

class MultiSourceDijkstraApspTest {

    private ApspAlgorithm<String, Double> algorithm;
    private Graph<String, Double> graph;

    @BeforeEach
    void setUp() {
        WeightOperations<Double> weightOps = new DoubleWeightOperations();
        algorithm = new MultiSourceDijkstraApsp<>(weightOps);
        graph = new MemoryGraph<>();
    }

    @Test
    void testCalculateRouting_WithDiamondGraph_FindsAllOptimalPathsSymmetrically() {
        // Diamant-Graph aufbauen
        graph.addEdge("A", "B", 1.0);
        graph.addEdge("B", "D", 1.0);
        graph.addEdge("A", "C", 1.0);
        graph.addEdge("C", "D", 1.0);

        RoutingTable<String, Double> table = algorithm.calculateRouting(graph);

        // Hinweg-Prüfung: A -> D splittet sich auf B und C auf
        Set<String> nextFromA = table.getNextNodes("A", "D");
        assertEquals(2, nextFromA.size());
        assertTrue(nextFromA.contains("B"));
        assertTrue(nextFromA.contains("C"));

        // Rückweg-Prüfung: D -> A muss sich ebenfalls spiegelverkehrt auf B und C aufsplitten
        Set<String> nextFromD = table.getNextNodes("D", "A");
        assertEquals(2, nextFromD.size());
        assertTrue(nextFromD.contains("B"));
        assertTrue(nextFromD.contains("C"));

        assertEquals(2.0, table.getShortestDistance("A", "D"));
    }

    @Test
    void testCalculateRouting_WithDisconnectedGraph_ReturnsEmptySetAndInfinity() {
        // Zwei getrennte Grapheninseln: (A-B) und (X-Y)
        graph.addEdge("A", "B", 1.0);
        graph.addEdge("X", "Y", 2.0);

        RoutingTable<String, Double> table = algorithm.calculateRouting(graph);

        // Es darf kein Pfad zwischen den Inseln existieren
        assertTrue(table.getNextNodes("A", "X").isEmpty());
        assertEquals(Double.POSITIVE_INFINITY, table.getShortestDistance("A", "X"));

        // Lokales Routing innerhalb der Inseln muss trotzdem perfekt funktionieren
        assertTrue(table.getNextNodes("A", "B").contains("B"));
        assertEquals(1.0, table.getShortestDistance("A", "B"));
    }

    @Test void ShortestDistanceCanContainMultipleCorrectResults() {
        graph.addEdge("A", "B", 1.0);
        graph.addEdge("B", "C", 1.0);
        graph.addEdge("C", "D", 1.0);
        graph.addEdge("D", "A", 1.0);

        RoutingTable<String, Double> table = algorithm.calculateRouting(graph);

        assertThat(table.getShortestDistance("A", "C")).isCloseTo(2.0, within(1e-9));
        assertThat(table.getNextNodes("B", "D")).containsExactlyInAnyOrder("A", "C");
    }

    @Test void hasBidirectionality() {
        graph.addEdge("A", "B", 1.0);

        RoutingTable<String, Double> table = algorithm.calculateRouting(graph);

        assertThat(table.getNextNodes("B", "A")).contains("A");
    }
}