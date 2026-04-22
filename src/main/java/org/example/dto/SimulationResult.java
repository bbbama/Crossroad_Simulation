package org.example.dto;

import java.util.List;

public class SimulationResult {
    private List<StepStatus> stepStatuses;

    public SimulationResult(List<StepStatus> stepStatuses) {
        this.stepStatuses = stepStatuses;
    }

    public List<StepStatus> getStepStatuses() { return stepStatuses; }
    public void setStepStatuses(List<StepStatus> stepStatuses) { this.stepStatuses = stepStatuses; }
}
