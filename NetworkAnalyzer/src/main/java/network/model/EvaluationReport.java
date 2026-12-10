package network.model;

public record EvaluationReport(
        String topologyType,
        int nodeCount,
        int linkCount,
        double avgLinkUtil,
        double maxLinkUtil,
        double maxNodeUtil,
        double avgDelayMs,
        int bottlenecks,
        double totalCost,
        double optimizationScore,
        double implementationScore
) {
    public String formatText() {
        return String.format(
                "Топология: %s\n" +
                        "Узлов: %d | Линий: %d\n" +
                        "----------------------------------------\n" +
                        "Средняя / макс. загрузка линий: %.1f%% / %.1f%%\n" +
                        "Макс. загрузка узлов: %.1f%%\n" +
                        "Средняя задержка (M/M/1): %.2f мс\n" +
                        "Критических узких мест: %d\n" +
                        "Сметная стоимость реализации: %.1f у.е.\n" +
                        "----------------------------------------\n" +
                        "Оценка оптимизации: %.1f / 100\n" +
                        "Оценка реализации:  %.1f / 100",
                topologyType, nodeCount, linkCount,
                avgLinkUtil * 100, maxLinkUtil * 100,
                maxNodeUtil * 100, avgDelayMs,
                bottlenecks, totalCost,
                optimizationScore, implementationScore
        );
    }
}