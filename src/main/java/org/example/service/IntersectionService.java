package org.example.service;

import org.example.model.*;
import org.example.dto.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class IntersectionService {
    private final Map<String, Road> roads = new HashMap<>();
    private enum Phase { NS_GREEN, NS_YELLOW, EW_GREEN, EW_YELLOW }
    private Phase currentPhase = Phase.NS_GREEN;
    private int timer = 2;
    private static final int LIMIT = 5;

    public IntersectionService() {
        roads.put("NORTH", new Road("NORTH"));
        roads.put("SOUTH", new Road("SOUTH"));
        roads.put("EAST", new Road("EAST"));
        roads.put("WEST", new Road("WEST"));
        setLights("NORTH", "SOUTH", TrafficLight.GREEN);
    }

    private void setLights(String d1, String d2, TrafficLight light) {
        for (Road r : roads.values()) {
            if (r.getName().equals(d1) || r.getName().equals(d2)) r.setLight(light);
            else r.setLight(TrafficLight.RED);
        }
    }

    public void addVehicle(String id, String start, String end) {
        Road r = roads.get(start.toUpperCase());
        if (r != null) r.addVehicle(new Vehicle(id, start.toUpperCase(), end.toUpperCase()));
    }

    public StepStatus step() {
        if (timer <= 0 || shouldSwitch()) switchPhase();

        List<String> left = new ArrayList<>();
        List<String> active = getActiveDirs();
        
        for (String dir : active) {
            for (Lane lane : roads.get(dir).getLanes()) {
                if (lane.hasVehicle()) left.add(lane.removeVehicle().vehicleId());
            }
        }
        timer--;
        return new StepStatus(left);
    }

    private List<String> getActiveDirs() {
        if (currentPhase == Phase.NS_GREEN || currentPhase == Phase.NS_YELLOW) return Arrays.asList("NORTH", "SOUTH");
        return Arrays.asList("EAST", "WEST");
    }

    private boolean shouldSwitch() {
        if (currentPhase == Phase.NS_GREEN) return check(getTotal("NORTH", "SOUTH"), getTotal("EAST", "WEST"));
        if (currentPhase == Phase.EW_GREEN) return check(getTotal("EAST", "WEST"), getTotal("NORTH", "SOUTH"));
        return false;
    }

    private boolean check(int active, int waiting) {
        return (active == 0 && waiting > 0) || (waiting >= LIMIT && active < 2);
    }

    private void switchPhase() {
        if (currentPhase == Phase.NS_GREEN) {
            setLights("NORTH", "SOUTH", TrafficLight.YELLOW);
            currentPhase = Phase.NS_YELLOW;
            timer = 1;
        } else if (currentPhase == Phase.NS_YELLOW) {
            if (getTotal("EAST", "WEST") > 0) {
                setLights("EAST", "WEST", TrafficLight.GREEN);
                currentPhase = Phase.EW_GREEN;
            } else {
                setLights("NORTH", "SOUTH", TrafficLight.GREEN);
                currentPhase = Phase.NS_GREEN;
            }
            timer = 2;
        } else if (currentPhase == Phase.EW_GREEN) {
            setLights("EAST", "WEST", TrafficLight.YELLOW);
            currentPhase = Phase.EW_YELLOW;
            timer = 1;
        } else if (currentPhase == Phase.EW_YELLOW) {
            if (getTotal("NORTH", "SOUTH") > 0) {
                setLights("NORTH", "SOUTH", TrafficLight.GREEN);
                currentPhase = Phase.NS_GREEN;
            } else {
                setLights("EAST", "WEST", TrafficLight.GREEN);
                currentPhase = Phase.EW_GREEN;
            }
            timer = 2;
        }
    }

    private int getTotal(String d1, String d2) {
        return roads.get(d1).getQueueSize() + roads.get(d2).getQueueSize();
    }

    public SimulationResult runSimulation(List<Command> cmds) {
        List<StepStatus> results = new ArrayList<>();
        for (Command c : cmds) {
            if (c.getType().equals("addVehicle")) addVehicle(c.getVehicleId(), c.getStartRoad(), c.getEndRoad());
            else if (c.getType().equals("step")) results.add(step());
        }
        return new SimulationResult(results);
    }

    public Map<String, TrafficLight> getLights() {
        Map<String, TrafficLight> m = new HashMap<>();
        for (Road r : roads.values()) m.put(r.getName(), r.getLight());
        return m;
    }

    public Map<String, Integer> getQueueSizes() {
        Map<String, Integer> m = new HashMap<>();
        for (Road r : roads.values()) m.put(r.getName(), r.getQueueSize());
        return m;
    }
}
