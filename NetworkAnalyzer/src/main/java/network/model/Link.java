package network.model;

public class Link {
    private String sourceId;
    private String targetId;
    private double capacity;
    private double traffic;
    private double cost;

    public Link(String sourceId, String targetId, double capacity, double traffic, double cost) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.capacity = capacity;
        this.traffic = traffic;
        this.cost = cost;
    }

    public String getSourceId() { return sourceId; }
    public String getTargetId() { return targetId; }
    public double getCapacity() { return capacity; }
    public void setCapacity(double capacity) { this.capacity = capacity; }
    public double getTraffic() { return traffic; }
    public void setTraffic(double traffic) { this.traffic = traffic; }
    public double getCost() { return cost; }

    @Override
    public String toString() {
        return sourceId + " <-> " + targetId + " (" + (int) traffic + "/" + (int) capacity + ")";
    }
}