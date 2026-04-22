package org.example.service;

import org.example.model.Road;
import org.example.model.TrafficLight;
import org.example.model.Vehicle;
import org.example.dto.StepStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IntersectionServiceTest {

    @Test
    @DisplayName("Multiple vehicles from different lanes should leave in one step")
    void testMultipleLanesMovement() {
        IntersectionService service = new IntersectionService();

        service.addVehicle("v1", "NORTH", "SOUTH"); // prosto
        service.addVehicle("v2", "NORTH", "EAST");  // lewo
        service.addVehicle("v3", "NORTH", "WEST");  // prawo

        StepStatus status = service.step();

        List<String> left = status.getLeftVehicles();
        assertEquals(3, left.size(), "Three vehicles from 3 lanes should leave at once");
        assertTrue(left.contains("v1"));
        assertTrue(left.contains("v2"));
        assertTrue(left.contains("v3"));
    }

    @Test
    @DisplayName("Should switch to yellow earlier when there is congestion on other road")
    void testEarlySwitchOnCongestion() {
        IntersectionService service = new IntersectionService();

        for (int i = 0; i < 6; i++) {
            service.addVehicle("e" + i, "EAST", "WEST");
        }

        service.step(); // korek na EAST

        assertEquals(TrafficLight.YELLOW, service.getLights().get("NORTH"), 
            "Should switch to YELLOW early due to congestion on EAST");
    }

    @Test
    @DisplayName("Vehicles should NOT leave on red light")
    void testNoMovementOnRed() {
        IntersectionService service = new IntersectionService();
        service.addVehicle("v_east", "EAST", "WEST");

        StepStatus status = service.step();

        assertTrue(status.getLeftVehicles().isEmpty(), "Vehicle should NOT leave on red light");
        assertEquals(1, service.getQueueSizes().get("EAST"), "Vehicle should still be in the queue");
    }
}
