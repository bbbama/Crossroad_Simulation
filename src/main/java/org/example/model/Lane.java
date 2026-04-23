package org.example.model;

import java.util.LinkedList;
import java.util.Queue;

public class Lane {
    private final LaneType type;
    private final Queue<Vehicle> laneQueue;
    private TrafficLight light;

    public Lane(LaneType type, TrafficLight light) {
        this.type = type;
        this.light = light;
        laneQueue = new LinkedList<>();
    }

    public void addVehicle(Vehicle vehicle){laneQueue.add(vehicle);}
    public Vehicle removeVehicle(){return laneQueue.poll();}
    public Vehicle peekVehicle(){return laneQueue.peek();}
    public boolean hasVehicle(){return !laneQueue.isEmpty();}
    public int size(){return laneQueue.size();}
    public LaneType getLaneType(){return this.type;}
    public void setLight(TrafficLight l){this.light=l;}
    public TrafficLight getLight(){return this.light;}
}
