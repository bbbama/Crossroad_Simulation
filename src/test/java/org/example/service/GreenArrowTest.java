package org.example.service;

import org.example.model.LaneType;
import org.example.model.TrafficLight;
import org.example.model.RoadName;
import org.example.dto.Command;
import org.example.dto.StepStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class GreenArrowTest {

    @Test
    public void testGreenArrowMovement() {
        IntersectionService service = new IntersectionService();
        
        service.addVehicle("v1-right", RoadName.EAST.name(), RoadName.NORTH.name());
        
        System.out.println("Starting simulation...");
        
        // P1_NS_STRAIGHT -> YELLOW
        StepStatus status = service.step();
        System.out.println("Step 1 (YELLOW): Left: " + status.getLeftVehicles());
        
        // YELLOW -> ALL_RED
        status = service.step();
        System.out.println("Step 2 (ALL_RED): Left: " + status.getLeftVehicles());

        // ALL_RED -> P2_N_LEFT_WE_RIGHT (Tu pojawia się strzałka dla EAST)
        status = service.step();
        System.out.println("Step 3 (P2 - Green Arrow): Left: " + status.getLeftVehicles());
        
        assertTrue(status.getLeftVehicles().contains("v1-right"), "v1-right powinien przejechać w fazie P2 na strzałce");

        // Teraz test blokowania pasa
        service.addVehicle("v2-straight", RoadName.EAST.name(), RoadName.WEST.name());
        service.addVehicle("v3-straight", RoadName.EAST.name(), RoadName.WEST.name());
        service.addVehicle("v4-straight", RoadName.EAST.name(), RoadName.WEST.name());
        // v2-straight (pas STRAIGHT), v3-straight (pas STRAIGHT), v4-straight (pas STRAIGHT_RIGHT)
        
        // Jesteśmy w fazie P2, v4-straight jest na pasie STRAIGHT_RIGHT, gdzie świeci strzałka
        // Nie powinien ruszyć
        status = service.step();
        System.out.println("Step 4 (P2): Left: " + status.getLeftVehicles());
        assertFalse(status.getLeftVehicles().contains("v4-straight"), "v4-straight nie powinien jechać na strzałce prosto");
    }
}
