package network.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import network.model.Link;
import network.model.NetworkData;
import network.model.Node;

import java.util.HashMap;
import java.util.Map;

public class NetworkCanvas extends Canvas {

    private NetworkData currentNetwork;
    private Node draggedNode;

    public NetworkCanvas(double width, double height) {
        super(width, height);
        setupMouseDrag();
    }

    private void setupMouseDrag() {
        setOnMousePressed(e -> {
            if (currentNetwork == null) return;
            for (Node n : currentNetwork.getNodes()) {
                if (Math.hypot(e.getX() - n.getX(), e.getY() - n.getY()) <= 22) {
                    draggedNode = n;
                    break;
                }
            }
        });

        setOnMouseDragged(e -> {
            if (draggedNode != null) {
                double x = Math.max(40, Math.min(getWidth() - 40, e.getX()));
                double y = Math.max(45, Math.min(getHeight() - 45, e.getY()));
                // Обновляем координаты через рефлексию или сеттеры (добавьте setX/setY в Node)
                draggedNode.setX(x);
                draggedNode.setY(y);
                render(currentNetwork);
            }
        });

        setOnMouseReleased(e -> draggedNode = null);
    }

    public void render(NetworkData network) {
        this.currentNetwork = network;
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());

        // Сетка на фоне для аккуратного инженерного вида
        gc.setStroke(Color.web("#eeeeee"));
        gc.setLineWidth(1.0);
        for (int x = 0; x < getWidth(); x += 30) gc.strokeLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 30) gc.strokeLine(0, y, getWidth(), y);

        Map<String, Node> nodeById = new HashMap<>();
        for (Node n : network.getNodes()) nodeById.put(n.getId(), n);

        // 1. Отрисовка каналов связи
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        for (Link link : network.getLinks()) {
            Node src = nodeById.get(link.getSourceId());
            Node dst = nodeById.get(link.getTargetId());
            if (src == null || dst == null) continue;

            double util = link.getTraffic() / link.getCapacity();
            if (util > 0.8) gc.setStroke(Color.web("#e53935"));
            else if (util > 0.55) gc.setStroke(Color.web("#fb8c00"));
            else gc.setStroke(Color.web("#43a047"));

            gc.setLineWidth(3.5);
            gc.strokeLine(src.getX(), src.getY(), dst.getX(), dst.getY());

            // Белый бейдж для подписи пропускной способности (чтобы линия не перечеркивала текст)
            double midX = (src.getX() + dst.getX()) / 2.0;
            double midY = (src.getY() + dst.getY()) / 2.0;
            String label = String.format("%.0f/%.0f", link.getTraffic(), link.getCapacity());
            drawBadge(gc, label, midX - 28, midY - 10, 56, 18);
        }

        // 2. Отрисовка узлов
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        for (Node node : network.getNodes()) {
            double nodeUtil = node.getCurrentLoad() / node.getMaxThroughput();
            Color fill = nodeUtil > 0.85 ? Color.web("#e53935") : Color.web("#1e88e5");

            // Мягкая тень
            gc.setFill(Color.rgb(0, 0, 0, 0.15));
            gc.fillOval(node.getX() - 18, node.getY() - 16, 40, 40);

            // Круг узла
            gc.setFill(fill);
            gc.fillOval(node.getX() - 20, node.getY() - 20, 40, 40);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2.0);
            gc.strokeOval(node.getX() - 20, node.getY() - 20, 40, 40);

            // ID внутри круга
            gc.setFill(Color.WHITE);
            gc.fillText(node.getId(), node.getX() - 8, node.getY() + 4);

            // Бейдж нагрузки над узлом
            String nodeLabel = String.format("%.0f/%.0f Мбит/с", node.getCurrentLoad(), node.getMaxThroughput());
            drawBadge(gc, nodeLabel, node.getX() - 48, node.getY() - 42, 96, 18);
        }

        // 3. Легенда в левом нижнем углу
        drawLegend(gc);
    }

    private void drawBadge(GraphicsContext gc, String text, double x, double y, double w, double h) {
        gc.setFill(Color.rgb(255, 255, 255, 0.92));
        gc.fillRoundRect(x, y, w, h, 6, 6);
        gc.setStroke(Color.web("#cccccc"));
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(x, y, w, h, 6, 6);
        gc.setFill(Color.web("#222222"));
        gc.fillText(text, x + 6, y + 13);
    }

    private void drawLegend(GraphicsContext gc) {
        double y = getHeight() - 28;
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
        gc.setFill(Color.web("#43a047")); gc.fillRect(15, y, 12, 12);
        gc.setFill(Color.BLACK); gc.fillText("Норма (≤55%)", 32, y + 10);

        gc.setFill(Color.web("#fb8c00")); gc.fillRect(120, y, 12, 12);
        gc.setFill(Color.BLACK); gc.fillText("Повышенная (55–80%)", 137, y + 10);

        gc.setFill(Color.web("#e53935")); gc.fillRect(265, y, 12, 12);
        gc.setFill(Color.BLACK); gc.fillText("Перегрузка (>80%)", 282, y + 10);
    }
}