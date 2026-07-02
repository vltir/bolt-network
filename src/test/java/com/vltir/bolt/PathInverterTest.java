package com.vltir.bolt;

import com.vltir.bolt.routing.PathInverter;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PathInverterTest {
    @Test
    void testInvertToNextHops_WithBranchingPaths() {
        // Arrange
        PathInverter<String> inverter = new PathInverter<>();
        String startNode = "A";

        // Wir bauen manuell die Vorgänger-Struktur nach einem Dijkstra-Lauf von 'A' aus auf:
        // Ein Diamant-Graph: A -> B -> D und A -> C -> D
        Map<String, Set<String>> predecessors = new HashMap<>();
        predecessors.put("A", new HashSet<>()); // Startknoten hat keinen Vorgänger
        predecessors.put("B", new HashSet<>(Set.of("A"))); // B hat Vorgänger A
        predecessors.put("C", new HashSet<>(Set.of("A"))); // C hat Vorgänger A
        predecessors.put("D", new HashSet<>(Set.of("B", "C"))); // D hat BEIDE als Vorgänger (Gleichstand!)

        // Act
        Map<String, Set<String>> nextHops = inverter.invertToNextHops(startNode, predecessors);

        // Assert
        // 1. Wenn wir von A nach B wollen, ist der Next-Hop B
        assertTrue(nextHops.get("B").contains("B"));

        // 2. Wenn wir von A nach D (dem Ziel) wollen, müssen uns BEIDE Wege (über B und C) offenstehen!
        Set<String> nextStepsToD = nextHops.get("D");
        assertEquals(2, nextStepsToD.size());
        assertTrue(nextStepsToD.contains("B"), "B sollte ein gültiger Next-Hop nach D sein.");
        assertTrue(nextStepsToD.contains("C"), "C sollte ein gültiger Next-Hop nach D sein.");
    }
}
