package org.example.controller;

import org.example.dto.*;
import org.example.service.IntersectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    private final IntersectionService intersectionService;

    public SimulationController(IntersectionService intersectionService) {
        this.intersectionService = intersectionService;
    }

    @PostMapping("/run")
    public ResponseEntity<SimulationResult> runSimulation(@RequestBody CommandList commandList) {
        SimulationResult result = intersectionService.runSimulation(commandList.getCommands());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/vehicle")
    public ResponseEntity<Void> addVehicle(@RequestBody Command command) {
        intersectionService.addVehicle(
            command.getVehicleId(),
            command.getStartRoad(),
            command.getEndRoad()
        );
        return ResponseEntity.ok().build();
    }

    @PostMapping("/step")
    public ResponseEntity<StepStatus> step() {
        StepStatus status = intersectionService.step();
        return ResponseEntity.ok(status);
    }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        return ResponseEntity.ok(intersectionService.getQueueSizes());
    }
}