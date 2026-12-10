package network.model;

public class Node {
    private String id;
    private double x;
    private double y;
    private double maxThroughput;
    private double currentLoad;

    public Node(String id, double x, double y, double maxThroughput, double currentLoad) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.maxThroughput = maxThroughput;
        this.currentLoad = currentLoad;
    }

    public String getId() { return id; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getMaxThroughput() { return maxThroughput; }
    public void setMaxThroughput(double maxThroughput) { this.maxThroughput = maxThroughput; }
    public double getCurrentLoad() { return currentLoad; }
    public void setCurrentLoad(double currentLoad) { this.currentLoad = currentLoad; }

    @Override
    public String toString() {
        return id + " (" + (int) maxThroughput + " Мбит/с)";
    }
}