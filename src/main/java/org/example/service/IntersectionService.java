package org.example.service;

import org.example.model.*;
import org.example.dto.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class IntersectionService {
    private final Map<String, Road> roads = new HashMap<>();

    private enum Phase {
        P1_NS_STRAIGHT, P2_N_LEFT, P3_S_LEFT, P4_EW_STRAIGHT, P5_E_LEFT, P6_W_LEFT, YELLOW, ALL_RED
    }

    private Phase currentPhase = Phase.P1_NS_STRAIGHT;
    private Phase nextPhase = Phase.P2_N_LEFT;
    private int timer = 5; // czas zielonego

    public IntersectionService() {
        roads.put("NORTH", new Road("NORTH"));
        roads.put("SOUTH", new Road("SOUTH"));
        roads.put("EAST", new Road("EAST"));
        roads.put("WEST", new Road("WEST"));
        updateLights();
    }

    public StepStatus step() {
        // koniec czasu lub inteligentne skrócenie
        if (timer <= 0 || shouldSwitchEarly()) {
            planNextPhase();
        }

        // Ruch pojazdów
        List<String> leftVehicles = new ArrayList<>();
        for (Road road : roads.values()) {
            for (Lane lane : road.getLanes()) {
                if (isLaneMoving(road.getName(), lane.getLaneType())) {
                    if (lane.hasVehicle()) {
                        leftVehicles.add(lane.removeVehicle().vehicleId());
                    }
                }
            }
        }

        timer--;
        return new StepStatus(leftVehicles);
    }

    // INTELIGENTNE SKRACANIE OBECNEJ FAZY
    private boolean shouldSwitchEarly() {
        // skracamy tylko zielone fazy
        if (currentPhase == Phase.YELLOW || currentPhase == Phase.ALL_RED) return false;

        boolean activeLanesEmpty = true;
        boolean someoneWaitingElsewhere = false;
        boolean hugeTrafficElsewhere = false;

        for (Road road : roads.values()) {
            for (Lane lane : road.getLanes()) {
                boolean movingNow = isLaneMoving(road.getName(), lane.getLaneType());
                
                if (movingNow && lane.hasVehicle()) activeLanesEmpty = false;
                
                if (!movingNow && lane.hasVehicle()) {
                    someoneWaitingElsewhere = true;
                    // Jeśli ktoś czeka w korku (5+ aut), ustawiamy flagę zmiany
                    if (lane.size() >= 5) hugeTrafficElsewhere = true;
                }
            }
        }

        // Obecna droga jest pusta a ktoś inny czeka
        if (activeLanesEmpty && someoneWaitingElsewhere) return true;
        
        //Gdzieś indziej jest wielki korek ale dajemy min. 2 kroki na obecnej fazie
        if (hugeTrafficElsewhere && timer < 3) return true;

        return false;
    }

    //POMIJANIE PUSTYCH FAZ PRZY ZMIANIE
    private void planNextPhase() {
        if (currentPhase == Phase.YELLOW) {
            currentPhase = Phase.ALL_RED;
            timer = 1;
        } else if (currentPhase == Phase.ALL_RED) {
            currentPhase = nextPhase;
            timer = 5;
        } else {
            // Szukamy fazy która przepusci auta na innej drodze/pasie
            Phase bestNext = findNextPhaseWithVehicles();

            // Jeśli tylko na obecnej drodze są auta, nie ziemiamy świateł
            if (bestNext == currentPhase) {
                timer = 5; 
            } else {
                nextPhase = bestNext;
                currentPhase = Phase.YELLOW;
                timer = 1;
            }
        }
        updateLights();
    }

    private Phase findNextPhaseWithVehicles() {
        Phase candidate = getFollowingPhase(currentPhase);
        for (int i = 0; i < 6; i++) {
            if (hasVehiclesForPhase(candidate)) return candidate;
            candidate = getFollowingPhase(candidate);
        }
        return Phase.P1_NS_STRAIGHT; //domyślnie wróć do P1
    }

    private boolean hasVehiclesForPhase(Phase p) {
        for (Road road : roads.values()) {
            for (Lane lane : road.getLanes()) {
                if (isLaneMovingInPhase(road.getName(), lane.getLaneType(), p)) {
                    if (lane.hasVehicle()) return true;
                }
            }
        }
        return false;
    }

    // system sprawdzający kto jedzie w danej fazie
    private boolean isLaneMovingInPhase(String roadName, LaneType type, Phase p) {
        if (p == Phase.P1_NS_STRAIGHT) return (roadName.equals("NORTH") || roadName.equals("SOUTH")) && (type == LaneType.STRAIGHT || type == LaneType.STRAIGHT_RIGHT);
        if (p == Phase.P2_N_LEFT) return roadName.equals("NORTH") && type == LaneType.LEFT;
        if (p == Phase.P3_S_LEFT) return roadName.equals("SOUTH") && type == LaneType.LEFT;
        if (p == Phase.P4_EW_STRAIGHT) return (roadName.equals("EAST") || roadName.equals("WEST")) && (type == LaneType.STRAIGHT || type == LaneType.STRAIGHT_RIGHT);
        if (p == Phase.P5_E_LEFT) return roadName.equals("EAST") && type == LaneType.LEFT;
        if (p == Phase.P6_W_LEFT) return roadName.equals("WEST") && type == LaneType.LEFT;
        return false;
    }

    private boolean isLaneMoving(String roadName, LaneType type) {
        if (currentPhase == Phase.ALL_RED) return false;
        if (currentPhase == Phase.YELLOW) return isLaneMovingInPhase(roadName, type, nextPhase);
        return isLaneMovingInPhase(roadName, type, currentPhase);
    }

    private Phase getFollowingPhase(Phase p) {
        switch (p) {
            case P1_NS_STRAIGHT: return Phase.P2_N_LEFT;
            case P2_N_LEFT:      return Phase.P3_S_LEFT;
            case P3_S_LEFT:      return Phase.P4_EW_STRAIGHT;
            case P4_EW_STRAIGHT: return Phase.P5_E_LEFT;
            case P5_E_LEFT:      return Phase.P6_W_LEFT;
            case P6_W_LEFT:      return Phase.P1_NS_STRAIGHT;
            default:             return Phase.P1_NS_STRAIGHT;
        }
    }

    private void updateLights() {
        for (Road road : roads.values()) {
            for (Lane lane : road.getLanes()) {
                if (isLaneMoving(road.getName(), lane.getLaneType())) {
                    if (currentPhase == Phase.YELLOW) lane.setLight(TrafficLight.YELLOW);
                    else lane.setLight(TrafficLight.GREEN);
                } else {
                    lane.setLight(TrafficLight.RED);
                }
            }
        }
    }

    public void addVehicle(String id, String start, String end) {
        Road r = roads.get(start.toUpperCase());
        if (r != null) r.addVehicle(new Vehicle(id, start.toUpperCase(), end.toUpperCase()));
    }

    public SimulationResult runSimulation(List<Command> cmds) {
        List<StepStatus> results = new ArrayList<>();
        for (Command c : cmds) {
            if (c.getType().equals("addVehicle")) addVehicle(c.getVehicleId(), c.getStartRoad(), c.getEndRoad());
            else if (c.getType().equals("step")) results.add(step());
        }
        return new SimulationResult(results);
    }

    public Map<String, Integer> getQueueSizes() {
        Map<String, Integer> m = new HashMap<>();
        for (Road r : roads.values()) m.put(r.getName(), r.getQueueSize());
        return m;
    }
}
