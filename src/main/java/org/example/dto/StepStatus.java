package org.example.dto;

import java.util.List;

public class StepStatus {
    private List<String> leftVehicles;

    public StepStatus(List<String> leftVehicles) {
        this.leftVehicles = leftVehicles;
    }

    public List<String> getLeftVehicles() { return leftVehicles; }
    public void setLeftVehicles(List<String> leftVehicles) { this.leftVehicles = leftVehicles; }
}
