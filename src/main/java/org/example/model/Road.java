package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class Road {
    private final String name;
    private final List<Lane> lanes = new ArrayList<>();
    private TrafficLight currentLight = TrafficLight.RED;

    public Road(String name) {
        this.name = name;
        lanes.add(new Lane(LaneType.LEFT, TrafficLight.RED));
        lanes.add(new Lane(LaneType.STRAIGHT, TrafficLight.RED));
        lanes.add(new Lane(LaneType.STRAIGHT_RIGHT, TrafficLight.RED));
    }

    public void addVehicle(Vehicle vehicle) {
        selectLane(vehicle).addVehicle(vehicle);
    }

    private Lane selectLane(Vehicle v) {
        int s = getVal(v.startRoad());
        int e = getVal(v.endRoad());
        int turn = (e - s + 4) % 4;

        if (turn == 1) return lanes.get(0); // Lewo
        if (turn == 3) return lanes.get(2); // Prawo
        return bestStraight(); // Prosto
    }

    private Lane bestStraight() {
        if (lanes.get(2).size() < lanes.get(1).size()) return lanes.get(2);
        return lanes.get(1);
    }

    private int getVal(String d) {
        if (d.equals("NORTH")) return 0;
        if (d.equals("EAST")) return 1;
        if (d.equals("SOUTH")) return 2;
        if (d.equals("WEST")) return 3;
        return 0;
    }

    public List<Lane> getLanes() { return lanes; }

    public void setLight(TrafficLight light) {
        this.currentLight = light;
        for (Lane l : lanes) l.setLight(light);
    }

    public TrafficLight getLight() { return currentLight; }
    public String getName() { return name; }

    public int getQueueSize() {
        int total = 0;
        for (Lane l : lanes) total += l.size();
        return total;
    }
}
