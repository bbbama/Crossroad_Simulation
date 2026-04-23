package org.example.service;

import org.example.dto.StepStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IntersectionServiceTest {

    @Test
    @DisplayName("Pojazdy prosto powinny ruszyć w pierwszej fazie")
    void testStraightMovement() {
        IntersectionService service = new IntersectionService();
        service.addVehicle("v1", "NORTH", "SOUTH");

        StepStatus status = service.step();
        assertTrue(status.getLeftVehicles().contains("v1"), "v1 powinien wyjechać w pierwszym kroku");
    }

    @Test
    @DisplayName("Lewoskręt musi czekać na swoją fazę i w końcu wyjechać")
    void testLeftTurnSeparation() {
        IntersectionService service = new IntersectionService();
        service.addVehicle("v1", "NORTH", "EAST"); // lewoskręt -faza P2

        // Sprawdzamy przez kilka kroków, czy auto w końcu wyjedzie
        boolean left = false;
        for (int i = 0; i < 10; i++) {
            StepStatus status = service.step();
            if (status.getLeftVehicles().contains("v1")) {
                left = true;
                break;
            }
        }
        assertTrue(left, "v1 powinien wyjechać w swojej fazie lewoskrętu w ciągu 10 kroków");
    }

    @Test
    @DisplayName("Pojazdy nie mogą ruszyć w fazie ALL_RED")
    void testNoMovementInAllRed() {
        IntersectionService service = new IntersectionService();
        
        // Pusta droga NORTH-SOUTH - wymusza przejście do fazy YELLOW
        service.step(); 
        service.addVehicle("v1", "NORTH", "SOUTH");
        
        // YELLOW -> ALL_RED
        service.step(); 
        
        // sprawdzamy czy v1 ruszy
        StepStatus status = service.step(); 
        assertTrue(status.getLeftVehicles().isEmpty(), "W fazie przejściowej nikt nie powinien ruszyć");
    }

    @Test
    @DisplayName("System powinien obsłużyć korek")
    void testTrafficHandling() {
        IntersectionService service = new IntersectionService();
        
        // Dodajemy auta na lewoskręt - faza P2
        service.addVehicle("waiter", "NORTH", "EAST");
        
        // Przeklikujemy aż wyjedzie
        boolean left = false;
        for (int i = 0; i < 15; i++) {
            StepStatus status = service.step();
            if (status.getLeftVehicles().contains("waiter")) {
                left = true;
                break;
            }
        }
        assertTrue(left, "Auto z kolejki powinno w końcu opuścić skrzyżowanie");
    }
}
