package org.example.service;

import org.example.model.*;
import org.example.dto.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class IntersectionService {
    private final Map<RoadName, Road> roads = new HashMap<>();

    private enum Phase {
        P1_NS_STRAIGHT, P2_N_LEFT_WE_RIGHT, P3_S_LEFT_WE_RIGHT, P4_EW_STRAIGHT, P5_E_LEFT_NS_RIGHT, P6_W_LEFT_NS_RIGHT, YELLOW, ALL_RED
    }

    private Phase currentPhase = Phase.P1_NS_STRAIGHT;
    private Phase nextPhase = Phase.P2_N_LEFT_WE_RIGHT;
    private int timer = 5;

    public IntersectionService() {
        for (RoadName name : RoadName.values()) {
            roads.put(name, new Road(name));
        }
        updateLights();
    }

    public StepStatus step() {
        // Planowanie fazy - na początku kroku ustalamy stan świateł
        if (timer <= 0 || shouldSwitchEarly()) {
            planNextPhase();
        }

        // Ruch pojazdów zgodnie z ustalonymi światłami
        List<String> leftVehicles = new ArrayList<>();
        for (Road road : roads.values()) {
            for (Lane lane : road.getLanes()) {
                TrafficLight currentLight = lane.getLight();

                if (lane.hasVehicle()) {
                    Vehicle v = lane.peekVehicle();
                    boolean canGo = false;

                    if (currentLight == TrafficLight.GREEN) {
                        canGo = true;
                    } else if (currentLight == TrafficLight.GREEN_ARROW) {
                        if (isVehicleTurningRight(v)) {
                            canGo = true;
                        }
                    }

                    if (canGo) {
                        leftVehicles.add(lane.removeVehicle().vehicleId());
                    }
                }
            }
        }

        timer--;
        return new StepStatus(leftVehicles);
    }

    private boolean shouldSwitchEarly() {
        if (currentPhase == Phase.YELLOW || currentPhase == Phase.ALL_RED) {
            return false;
        }

        boolean activeLanesMoving = false;
        boolean someoneWaitingElsewhere = false;
        boolean hugeTrafficElsewhere = false;

        for (Road road : roads.values()) {
            for (Lane lane : road.getLanes()) {
                TrafficLight light = lane.getLight();
                boolean canMoveNow = false;

                if (lane.hasVehicle()) {
                    Vehicle firstVehicle = lane.peekVehicle();
                    if (light == TrafficLight.GREEN) {
                        canMoveNow = true;
                    } else if (light == TrafficLight.GREEN_ARROW) {
                        if (isVehicleTurningRight(firstVehicle)) {
                            canMoveNow = true;
                        }
                    }
                }

                if (canMoveNow) {
                    activeLanesMoving = true;
                } else if (lane.hasVehicle()) {
                    someoneWaitingElsewhere = true;
                    if (lane.size() >= 5) {
                        hugeTrafficElsewhere = true;
                    }
                }
            }
        }

        if (!activeLanesMoving && someoneWaitingElsewhere) {
            return true;
        }
        
        if (hugeTrafficElsewhere && timer < 3) {
            return true;
        }

        return false;
    }

    private void planNextPhase() {
        if (currentPhase == Phase.YELLOW) {
            currentPhase = Phase.ALL_RED;
            timer = 1;
        } else if (currentPhase == Phase.ALL_RED) {
            currentPhase = nextPhase;
            timer = 5;
        } else {
            Phase bestNext = findNextPhaseWithVehicles();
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
            if (hasVehiclesForPhase(candidate)) {
                return candidate;
            }
            candidate = getFollowingPhase(candidate);
        }
        return Phase.P1_NS_STRAIGHT;
    }

    private boolean hasVehiclesForPhase(Phase p) {
        for (Road road : roads.values()) {
            for (Lane lane : road.getLanes()) {
                if (!lane.hasVehicle()) {
                    continue;
                }

                TrafficLight light = getLightForPhase(road.getName(), lane.getLaneType(), p);
                Vehicle firstVehicle = lane.peekVehicle();

                if (light == TrafficLight.GREEN) {
                    return true;
                }
                if (light == TrafficLight.GREEN_ARROW && isVehicleTurningRight(firstVehicle)) {
                    return true;
                }
            }
        }
        return false;
    }

    private TrafficLight getLightForPhase(RoadName roadName, LaneType type, Phase p) {
        return switch (p) {
            case P1_NS_STRAIGHT -> {
                if ((roadName == RoadName.NORTH || roadName == RoadName.SOUTH) && (type == LaneType.STRAIGHT || type == LaneType.STRAIGHT_RIGHT)) {
                    yield TrafficLight.GREEN;
                }
                yield TrafficLight.RED;
            }
            case P2_N_LEFT_WE_RIGHT -> {
                if (roadName == RoadName.NORTH && type == LaneType.LEFT) {
                    yield TrafficLight.GREEN;
                }
                if ((roadName == RoadName.WEST || roadName == RoadName.EAST) && type == LaneType.STRAIGHT_RIGHT) {
                    yield TrafficLight.GREEN_ARROW;
                }
                yield TrafficLight.RED;
            }
            case P3_S_LEFT_WE_RIGHT -> {
                if (roadName == RoadName.SOUTH && type == LaneType.LEFT) {
                    yield TrafficLight.GREEN;
                }
                if ((roadName == RoadName.WEST || roadName == RoadName.EAST) && type == LaneType.STRAIGHT_RIGHT) {
                    yield TrafficLight.GREEN_ARROW;
                }
                yield TrafficLight.RED;
            }
            case P4_EW_STRAIGHT -> {
                if ((roadName == RoadName.EAST || roadName == RoadName.WEST) && (type == LaneType.STRAIGHT || type == LaneType.STRAIGHT_RIGHT)) {
                    yield TrafficLight.GREEN;
                }
                yield TrafficLight.RED;
            }
            case P5_E_LEFT_NS_RIGHT -> {
                if (roadName == RoadName.EAST && type == LaneType.LEFT) {
                    yield TrafficLight.GREEN;
                }
                if ((roadName == RoadName.NORTH || roadName == RoadName.SOUTH) && type == LaneType.STRAIGHT_RIGHT) {
                    yield TrafficLight.GREEN_ARROW;
                }
                yield TrafficLight.RED;
            }
            case P6_W_LEFT_NS_RIGHT -> {
                if (roadName == RoadName.WEST && type == LaneType.LEFT) {
                    yield TrafficLight.GREEN;
                }
                if ((roadName == RoadName.NORTH || roadName == RoadName.SOUTH) && type == LaneType.STRAIGHT_RIGHT) {
                    yield TrafficLight.GREEN_ARROW;
                }
                yield TrafficLight.RED;
            }
            default -> TrafficLight.RED;
        };
    }

    private void updateLights() {
        for (Road road : roads.values()) {
            for (Lane lane : road.getLanes()) {
                TrafficLight light = getLightForPhase(road.getName(), lane.getLaneType(), currentPhase);

                if (currentPhase == Phase.YELLOW) {
                    TrafficLight nextLight = getLightForPhase(road.getName(), lane.getLaneType(), nextPhase);
                    if (nextLight != TrafficLight.RED) {
                        lane.setLight(TrafficLight.YELLOW);
                    } else {
                        lane.setLight(TrafficLight.RED);
                    }
                } else if (currentPhase == Phase.ALL_RED) {
                    lane.setLight(TrafficLight.RED);
                } else {
                    lane.setLight(light);
                }
            }
        }
    }

    private boolean isVehicleTurningRight(Vehicle vehicle) {
        int start = RoadName.valueOf(vehicle.startRoad().toUpperCase()).ordinal();
        int end = RoadName.valueOf(vehicle.endRoad().toUpperCase()).ordinal();
        int turn = (end - start + 4) % 4;
        return turn == 3;
    }

    private Phase getFollowingPhase(Phase p) {
        return switch (p) {
            case P1_NS_STRAIGHT -> Phase.P2_N_LEFT_WE_RIGHT;
            case P2_N_LEFT_WE_RIGHT -> Phase.P3_S_LEFT_WE_RIGHT;
            case P3_S_LEFT_WE_RIGHT -> Phase.P4_EW_STRAIGHT;
            case P4_EW_STRAIGHT -> Phase.P5_E_LEFT_NS_RIGHT;
            case P5_E_LEFT_NS_RIGHT -> Phase.P6_W_LEFT_NS_RIGHT;
            case P6_W_LEFT_NS_RIGHT -> Phase.P1_NS_STRAIGHT;
            default -> Phase.P1_NS_STRAIGHT;
        };
    }

    public void addVehicle(String id, String start, String end) {
        RoadName name = RoadName.valueOf(start.toUpperCase());
        Road r = roads.get(name);
        if (r != null) {
            r.addVehicle(new Vehicle(id, start.toUpperCase(), end.toUpperCase()));
        }
    }

    public SimulationResult runSimulation(List<Command> cmds) {
        List<StepStatus> results = new ArrayList<>();
        for (Command c : cmds) {
            if (c.getType().equals("addVehicle")) {
                addVehicle(c.getVehicleId(), c.getStartRoad(), c.getEndRoad());
            } else if (c.getType().equals("step")) {
                results.add(step());
            }
        }
        return new SimulationResult(results);
    }

    public Map<String, Integer> getQueueSizes() {
        Map<String, Integer> m = new HashMap<>();
        for (Road r : roads.values()) {
            m.put(r.getName().name(), r.getQueueSize());
        }
        return m;
    }
}
