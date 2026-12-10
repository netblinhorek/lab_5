package network.service;

import network.model.Link;
import network.model.NetworkData;
import network.model.Node;

import java.util.*;

public class TopologyRecognizer {

    public String recognize(NetworkData network) {
        int n = network.getNodes().size();
        int m = network.getLinks().size();

        if (n == 0) return "Пустая сеть";
        if (n == 1) return "Одиночный узел";

        Map<String, Set<String>> adj = new HashMap<>();
        for (Node node : network.getNodes()) {
            adj.put(node.getId(), new HashSet<>());
        }
        for (Link link : network.getLinks()) {
            if (adj.containsKey(link.getSourceId()) && adj.containsKey(link.getTargetId())
                    && !link.getSourceId().equals(link.getTargetId())) {
                adj.get(link.getSourceId()).add(link.getTargetId());
                adj.get(link.getTargetId()).add(link.getSourceId());
            }
        }

        if (!isConnected(adj)) {
            return "Несвязная топология (изолированные сегменты)";
        }

        int deg1 = 0;
        int deg2 = 0;
        int degFull = 0;

        for (Set<String> neighbors : adj.values()) {
            int d = neighbors.size();
            if (d == 1) deg1++;
            if (d == 2) deg2++;
            if (d == n - 1) degFull++;
        }

        if (n >= 3 && degFull == n) return "Полносвязная (Full Mesh)";
        if (n >= 3 && degFull == 1 && deg1 == n - 1) return "Звезда (Star)";
        if (n >= 3 && deg2 == n && m == n) return "Кольцо (Ring)";
        if (n >= 2 && deg1 == 2 && deg2 == n - 2 && m == n - 1) return "Шина / Линейная цепочка (Bus/Line)";
        if (m == n - 1) return "Древовидная / Иерархическая (Tree)";

        return "Ячеистая / Смешанная (Partial Mesh)";
    }

    private boolean isConnected(Map<String, Set<String>> adj) {
        if (adj.isEmpty()) return true;
        String start = adj.keySet().iterator().next();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            String curr = queue.poll();
            for (String next : adj.get(curr)) {
                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return visited.size() == adj.size();
    }
}