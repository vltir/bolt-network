package com.vltir.bolt;

import com.vltir.bolt.math.DoubleWeightOperations;
import com.vltir.bolt.math.WeightOperations;
import com.vltir.bolt.routing.DijkstraState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DijkstraStateTest {
    private WeightOperations<Double> weightOps;
    private List<String> allNodes;

    @BeforeEach
    void setUp() {
        weightOps = new DoubleWeightOperations(); // Nutzen die Double-Implementierung
        allNodes = List.of("A", "B", "C", "D");
    }

    @Test
    void testRelax_NewShorterPath_OverwritesPredecessors() {
        // Arrange: Startknoten ist A
        DijkstraState<String, Double> state = new DijkstraState<>("A", allNodes, weightOps);

        // Simuliere: Weg von A -> B mit Gewicht 5.0
        state.relax("A", "B", 5.0);

        // Act: Ein neuer, kürzerer Weg von C -> B mit Gesamtlänge 3.0 (A->C sei 1.0, C->B sei 2.0)
        // Dazu tricksen wir im State und setzen die Distanz zu C manuell voraus, indem wir A->C relaxieren
        state.relax("A", "C", 1.0);
        state.relax("C", "B", 2.0); // Neuer Weg zu B ist nun 3.0 (kürzer als 5.0)

        // Assert
        assertEquals(3.0, state.getDistance("B"));
        Set<String> predsOfB = state.getPredecessors().get("B");

        assertEquals(1, predsOfB.size());
        assertTrue(predsOfB.contains("C"), "Der alte Vorgänger 'A' hätte gelöscht werden müssen.");
        assertFalse(predsOfB.contains("A"));
    }

    @Test
    void testRelax_EqualPath_AddsAlternativePredecessor() {
        // Arrange
        DijkstraState<String, Double> state = new DijkstraState<>("A", allNodes, weightOps);

        // Weg 1: A -> B (Gewicht 2.0)
        state.relax("A", "B", 2.0);

        // Weg 2: A -> C (Gewicht 1.0) und dann C -> B (Gewicht 1.0) -> Gesamtdistanz zu B ist wieder 2.0
        state.relax("A", "C", 1.0);
        state.relax("C", "B", 1.0); // Gleichstand!

        // Assert
        assertEquals(2.0, state.getDistance("B"));
        Set<String> predsOfB = state.getPredecessors().get("B");

        // Es müssen BEIDE Knoten als Vorgänger hinterlegt sein
        assertEquals(2, predsOfB.size());
        assertTrue(predsOfB.contains("A"));
        assertTrue(predsOfB.contains("C"));
    }
}
