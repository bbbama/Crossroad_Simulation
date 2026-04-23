package org.example;

import org.example.model.LaneType;
import org.example.model.Road;
import org.example.model.RoadName;
import org.example.model.Vehicle;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoadTest {

    @Test
    @DisplayName("Should select STRAIGHT lane when going North to South")
    void testLaneSelectionStraightN() {
        Road northRoad = new Road(RoadName.NORTH);
        Vehicle vehicle = new Vehicle("v1", "NORTH", "SOUTH");

        northRoad.addVehicle(vehicle);

        assertTrue(northRoad.getLane(LaneType.STRAIGHT).hasVehicle(), "Vehicle should be in STRAIGHT lane");
        assertEquals(1, northRoad.getQueueSize());
        assertEquals(LaneType.STRAIGHT, northRoad.getLane(LaneType.STRAIGHT).getLaneType());
    }

    @Test
    @DisplayName("Should select LEFT lane when going North to East")
    void testLaneSelectionLeftN() {
        Road northRoad = new Road(RoadName.NORTH);
        Vehicle vehicle = new Vehicle("v1", "NORTH", "EAST");

        northRoad.addVehicle(vehicle);

        assertTrue(northRoad.getLane(LaneType.LEFT).hasVehicle(), "Vehicle should be in LEFT lane");
        assertEquals(LaneType.LEFT, northRoad.getLane(LaneType.LEFT).getLaneType());
    }

    @Test
    @DisplayName("Should select RIGHT lane when going North to West")
    void testLaneSelectionRightN(){
        Road northRoad = new Road(RoadName.NORTH);
        Vehicle vehicle = new Vehicle("v1", "NORTH", "WEST");

        northRoad.addVehicle(vehicle);

        assertTrue(northRoad.getLane(LaneType.STRAIGHT_RIGHT).hasVehicle(),"Vehicle should be in RIGHT lane");
        assertEquals(LaneType.STRAIGHT_RIGHT, northRoad.getLane(LaneType.STRAIGHT_RIGHT).getLaneType());
    }

    @Test
    @DisplayName("Should select STRAIGHT lane when going South to North")
    void testLaneSelectionStraightS() {
        Road southRoad = new Road(RoadName.SOUTH);
        Vehicle vehicle = new Vehicle("v1", "SOUTH", "NORTH");

        southRoad.addVehicle(vehicle);

        assertTrue(southRoad.getLane(LaneType.STRAIGHT).hasVehicle(), "Vehicle should be in STRAIGHT lane");
        assertEquals(1, southRoad.getQueueSize());
        assertEquals(LaneType.STRAIGHT, southRoad.getLane(LaneType.STRAIGHT).getLaneType());
    }

    @Test
    @DisplayName("Should select RIGHT lane when going South to East")
    void testLaneSelectionRightS() {
        Road southRoad = new Road(RoadName.SOUTH);
        Vehicle vehicle = new Vehicle("v1", "SOUTH", "EAST");

        southRoad.addVehicle(vehicle);

        assertTrue(southRoad.getLane(LaneType.STRAIGHT_RIGHT).hasVehicle(), "Vehicle should be in RIGHT lane");
        assertEquals(LaneType.STRAIGHT_RIGHT, southRoad.getLane(LaneType.STRAIGHT_RIGHT).getLaneType());
    }

    @Test
    @DisplayName("Should select LEFT lane when going South to West")
    void testLaneSelectionLeftS(){
        Road southRoad = new Road(RoadName.SOUTH);
        Vehicle vehicle = new Vehicle("v1", "SOUTH", "WEST");

        southRoad.addVehicle(vehicle);

        assertTrue(southRoad.getLane(LaneType.LEFT).hasVehicle(),"Vehicle should be in LEFT lane");
        assertEquals(LaneType.LEFT, southRoad.getLane(LaneType.LEFT).getLaneType());
    }

    @Test
    @DisplayName("Should select LEFT lane when going East to South")
    void testLaneSelectionLeftE() {
        Road eastRoad = new Road(RoadName.EAST);
        Vehicle vehicle = new Vehicle("v1", "EAST", "SOUTH");

        eastRoad.addVehicle(vehicle);

        assertTrue(eastRoad.getLane(LaneType.LEFT).hasVehicle(), "Vehicle should be in LEFT lane");
        assertEquals(LaneType.LEFT, eastRoad.getLane(LaneType.LEFT).getLaneType());
    }

    @Test
    @DisplayName("Should select STRAIGHT lane when going East to West")
    void testLaneSelectionStraightE() {
        Road eastRoad = new Road(RoadName.EAST);
        Vehicle vehicle = new Vehicle("v1", "EAST", "WEST");

        eastRoad.addVehicle(vehicle);

        assertTrue(eastRoad.getLane(LaneType.STRAIGHT).hasVehicle(), "Vehicle should be in STRAIGHT lane");
        assertEquals(LaneType.STRAIGHT, eastRoad.getLane(LaneType.STRAIGHT).getLaneType());
    }

    @Test
    @DisplayName("Should select RIGHT lane when going East to North")
    void testLaneSelectionRightE() {
        Road eastRoad = new Road(RoadName.EAST);
        Vehicle vehicle = new Vehicle("v1", "EAST", "NORTH");

        eastRoad.addVehicle(vehicle);

        assertTrue(eastRoad.getLane(LaneType.STRAIGHT_RIGHT).hasVehicle(), "Vehicle should be in RIGHT lane");
        assertEquals(LaneType.STRAIGHT_RIGHT, eastRoad.getLane(LaneType.STRAIGHT_RIGHT).getLaneType());
    }

    @Test
    @DisplayName("Should select LEFT lane when going West to North")
    void testLaneSelectionLeftW() {
        Road westRoad = new Road(RoadName.WEST);
        Vehicle vehicle = new Vehicle("v1", "WEST", "NORTH");

        westRoad.addVehicle(vehicle);

        assertTrue(westRoad.getLane(LaneType.LEFT).hasVehicle(), "Vehicle should be in LEFT lane");
        assertEquals(LaneType.LEFT, westRoad.getLane(LaneType.LEFT).getLaneType());
    }

    @Test
    @DisplayName("Should select STRAIGHT lane when going West to East")
    void testLaneSelectionStraightW() {
        Road westRoad = new Road(RoadName.WEST);
        Vehicle vehicle = new Vehicle("v1", "WEST", "EAST");

        westRoad.addVehicle(vehicle);

        assertTrue(westRoad.getLane(LaneType.STRAIGHT).hasVehicle(), "Vehicle should be in STRAIGHT lane");
        assertEquals(LaneType.STRAIGHT, westRoad.getLane(LaneType.STRAIGHT).getLaneType());
    }

    @Test
    @DisplayName("Should select RIGHT lane when going West to South")
    void testLaneSelectionRightW() {
        Road westRoad = new Road(RoadName.WEST);
        Vehicle vehicle = new Vehicle("v1", "WEST", "SOUTH");

        westRoad.addVehicle(vehicle);

        assertTrue(westRoad.getLane(LaneType.STRAIGHT_RIGHT).hasVehicle(), "Vehicle should be in RIGHT lane");
        assertEquals(LaneType.STRAIGHT_RIGHT, westRoad.getLane(LaneType.STRAIGHT_RIGHT).getLaneType());
    }

    @Test
    @DisplayName("Should distribute STRAIGHT vehicles between middle and right lanes")
    void testStraightDistribution() {
        Road road = new Road(RoadName.NORTH);

        road.addVehicle(new Vehicle("v1", "NORTH", "SOUTH"));
        road.addVehicle(new Vehicle("v2", "NORTH", "SOUTH"));

        assertTrue(road.getLane(LaneType.STRAIGHT).hasVehicle(), "First straight vehicle should be in middle lane");
        assertTrue(road.getLane(LaneType.STRAIGHT_RIGHT).hasVehicle(), "Second straight vehicle should be in right lane");
        
        assertEquals(2, road.getQueueSize());
    }
}
