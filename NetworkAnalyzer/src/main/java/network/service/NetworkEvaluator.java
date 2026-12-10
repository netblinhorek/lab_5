package network.service;

import network.model.EvaluationReport;
import network.model.Link;
import network.model.NetworkData;
import network.model.Node;
import network.service.TopologyRecognizer;

import java.util.HashMap;
import java.util.Map;

public class NetworkEvaluator {

    private final TopologyRecognizer recognizer = new TopologyRecognizer();

    public void recalculateNodeLoads(NetworkData network) {
        Map<String, Double> loadMap = new HashMap<>();
        for (Node n : network.getNodes()) {
            loadMap.put(n.getId(), 0.0);
        }
        for (Link l : network.getLinks()) {
            loadMap.computeIfPresent(l.getSourceId(), (k, v) -> v + l.getTraffic());
            loadMap.computeIfPresent(l.getTargetId(), (k, v) -> v + l.getTraffic());
        }
        for (Node n : network.getNodes()) {
            n.setCurrentLoad(loadMap.getOrDefault(n.getId(), 0.0));
        }
    }

    public EvaluationReport evaluate(NetworkData network) {
        recalculateNodeLoads(network);

        double totalCost = 0;
        double maxLinkUtil = 0;
        double sumLinkUtil = 0;
        double totalDelayMs = 0;
        int bottlenecks = 0;

        for (Link link : network.getLinks()) {
            totalCost += link.getCost() * (link.getCapacity() / 1000.0);
            double util = link.getTraffic() / link.getCapacity();
            sumLinkUtil += util;
            if (util > maxLinkUtil) maxLinkUtil = util;
            if (util > 0.75) bottlenecks++;

            if (link.getCapacity() > link.getTraffic()) {
                totalDelayMs += 1000.0 / (link.getCapacity() - link.getTraffic());
            } else {
                totalDelayMs += 500.0;
            }
        }

        double maxNodeUtil = 0;
        for (Node node : network.getNodes()) {
            double nUtil = node.getCurrentLoad() / node.getMaxThroughput();
            if (nUtil > maxNodeUtil) maxNodeUtil = nUtil;
            if (nUtil > 0.85) bottlenecks++;
        }

        double avgLinkUtil = sumLinkUtil / network.getLinks().size();
        double avgDelay = totalDelayMs / network.getLinks().size();

        double optimizationScore = Math.max(0,
                100.0 - (maxLinkUtil * 35.0) - (maxNodeUtil * 25.0) - (avgDelay * 2.5) - (bottlenecks * 12.0));
        double implementationScore = Math.max(0,
                100.0 - (totalCost / 25.0) - (bottlenecks * 10.0));

        return new EvaluationReport(
                recognizer.recognize(network),
                network.getNodes().size(),
                network.getLinks().size(),
                avgLinkUtil,
                maxLinkUtil,
                maxNodeUtil,
                avgDelay,
                bottlenecks,
                totalCost,
                optimizationScore,
                implementationScore
        );
    }
}