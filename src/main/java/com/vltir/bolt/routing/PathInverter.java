package com.vltir.bolt.routing;

import java.util.*;

public class PathInverter<TId> {
    public Map<TId, Set<TId>> invertToNextHops(TId startNode, Map<TId, Set<TId>> predecessors) {
        Map<TId, Set<TId>> nextHopsForStart = new HashMap<>();

        for (TId targetNode : predecessors.keySet()) {
            nextHopsForStart.put(targetNode, new HashSet<>());

            if (targetNode.equals(startNode)) {
                nextHopsForStart.get(targetNode).add(startNode);
                continue;
            }

            Set<TId> firstSteps = findFirstSteps(startNode, targetNode, predecessors);
            nextHopsForStart.get(targetNode).addAll(firstSteps);
        }

        return nextHopsForStart;
    }

    private Set<TId> findFirstSteps(TId startNode, TId targetNode, Map<TId, Set<TId>> predecessors) {
        Set<TId> result = new HashSet<>();
        Set<TId> visited = new HashSet<>();
        Queue<TId> queue = new LinkedList<>();

        queue.add(targetNode);
        visited.add(targetNode);

        while (!queue.isEmpty()) {
            TId current = queue.poll();
            Set<TId> preds = predecessors.get(current);

            if (preds == null) continue;

            for (TId pred : preds) {
                if (pred.equals(startNode)) {
                    result.add(current);
                } else if (!visited.contains(pred)) {
                    visited.add(pred);
                    queue.add(pred);
                }
            }
        }
        return result;
    }
}
