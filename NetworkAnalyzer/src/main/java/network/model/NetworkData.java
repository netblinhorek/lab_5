package network.model;

import java.util.ArrayList;
import java.util.List;

public class NetworkData {
    private List<network.model.Node> nodes = new ArrayList<>();
    private List<Link> links = new ArrayList<>();

    public List<network.model.Node> getNodes() { return nodes; }
    public void setNodes(List<network.model.Node> nodes) { this.nodes = nodes; }
    public List<Link> getLinks() { return links; }
    public void setLinks(List<Link> links) { this.links = links; }
}