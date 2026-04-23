package org.example.model;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class Road {
    private final RoadName name;
    private final Map<LaneType, Lane> lanes = new HashMap<>();

    public Road(RoadName name) {
        this.name = name;
        lanes.put(LaneType.LEFT, new Lane(LaneType.LEFT, TrafficLight.RED));
        lanes.put(LaneType.STRAIGHT, new Lane(LaneType.STRAIGHT, TrafficLight.RED));
        lanes.put(LaneType.STRAIGHT_RIGHT, new Lane(LaneType.STRAIGHT_RIGHT, TrafficLight.RED));
    }

    public void addVehicle(Vehicle vehicle) {
        selectLane(vehicle).addVehicle(vehicle);
    }

    private Lane selectLane(Vehicle v) {
        int s = getVal(v.startRoad());
        int e = getVal(v.endRoad());
        int turn = (e - s + 4) % 4;

        if (turn == 1) {
            return lanes.get(LaneType.LEFT);
        }
        if (turn == 3) {
            return lanes.get(LaneType.STRAIGHT_RIGHT);
        }
        
        // Dla jazdy prosto wybieramy mniej zatłoczony pas
        Lane straight = lanes.get(LaneType.STRAIGHT);
        Lane straightRight = lanes.get(LaneType.STRAIGHT_RIGHT);
        
        if (straightRight.size() < straight.size()) {
            return straightRight;
        }
        return straight;
    }

    private int getVal(String d) {
        return RoadName.valueOf(d.toUpperCase()).ordinal();
    }

    public Collection<Lane> getLanes() {
        return lanes.values();
    }
    
    public Lane getLane(LaneType type) {
        return lanes.get(type);
    }

    public RoadName getName() {
        return name;
    }

    public int getQueueSize() {
        int total = 0;
        for (Lane l : lanes.values()) {
            total += l.size();
        }
        return total;
    }
}
