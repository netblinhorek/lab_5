package network.service;

import network.model.Link;
import network.model.NetworkData;
import network.model.Node;

public class PresetFactory {

    public static NetworkData create(String type) {
        NetworkData data = new NetworkData();

        switch (type) {
            case "Звезда":
                data.getNodes().add(new Node("R1", 310, 240, 3000, 0));
                data.getNodes().add(new Node("R2", 140, 110, 1000, 0));
                data.getNodes().add(new Node("R3", 480, 110, 1000, 0));
                data.getNodes().add(new Node("R4", 140, 370, 1000, 0));
                data.getNodes().add(new Node("R5", 480, 370, 1000, 0));
                data.getLinks().add(new Link("R1", "R2", 1000, 450, 150));
                data.getLinks().add(new Link("R1", "R3", 1000, 820, 150));
                data.getLinks().add(new Link("R1", "R4", 1000, 300, 150));
                data.getLinks().add(new Link("R1", "R5", 1000, 600, 150));
                break;

            case "Кольцо":
                data.getNodes().add(new Node("R1", 200, 120, 1500, 0));
                data.getNodes().add(new Node("R2", 420, 120, 1500, 0));
                data.getNodes().add(new Node("R3", 420, 350, 1500, 0));
                data.getNodes().add(new Node("R4", 200, 350, 1500, 0));
                data.getLinks().add(new Link("R1", "R2", 1000, 520, 120));
                data.getLinks().add(new Link("R2", "R3", 1000, 680, 120));
                data.getLinks().add(new Link("R3", "R4", 1000, 410, 120));
                data.getLinks().add(new Link("R4", "R1", 1000, 490, 120));
                break;

            case "Полносвязная":
                data.getNodes().add(new Node("R1", 310, 90, 2500, 0));
                data.getNodes().add(new Node("R2", 470, 240, 2500, 0));
                data.getNodes().add(new Node("R3", 310, 390, 2500, 0));
                data.getNodes().add(new Node("R4", 150, 240, 2500, 0));
                data.getLinks().add(new Link("R1", "R2", 1000, 350, 220));
                data.getLinks().add(new Link("R2", "R3", 1000, 400, 220));
                data.getLinks().add(new Link("R3", "R4", 1000, 300, 220));
                data.getLinks().add(new Link("R4", "R1", 1000, 450, 220));
                data.getLinks().add(new Link("R1", "R3", 1000, 500, 280));
                data.getLinks().add(new Link("R2", "R4", 1000, 380, 280));
                break;

            case "Шина (Цепочка)":
                data.getNodes().add(new Node("R1", 110, 240, 1000, 0));
                data.getNodes().add(new Node("R2", 240, 240, 1500, 0));
                data.getNodes().add(new Node("R3", 380, 240, 1500, 0));
                data.getNodes().add(new Node("R4", 510, 240, 1000, 0));
                data.getLinks().add(new Link("R1", "R2", 1000, 400, 100));
                data.getLinks().add(new Link("R2", "R3", 1000, 760, 100));
                data.getLinks().add(new Link("R3", "R4", 1000, 350, 100));
                break;

            default: // Ячеистая
                data.getNodes().add(new Node("R1", 160, 120, 2000, 0));
                data.getNodes().add(new Node("R2", 460, 120, 2000, 0));
                data.getNodes().add(new Node("R3", 460, 360, 2000, 0));
                data.getNodes().add(new Node("R4", 160, 360, 2000, 0));
                data.getLinks().add(new Link("R1", "R2", 1000, 500, 160));
                data.getLinks().add(new Link("R2", "R3", 1000, 450, 160));
                data.getLinks().add(new Link("R3", "R4", 1000, 600, 160));
                data.getLinks().add(new Link("R4", "R1", 1000, 400, 160));
                data.getLinks().add(new Link("R1", "R3", 1000, 550, 200));
                break;
        }
        return data;
    }
}