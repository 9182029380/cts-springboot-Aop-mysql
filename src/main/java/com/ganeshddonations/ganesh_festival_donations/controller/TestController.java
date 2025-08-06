package com.ganeshddonations.ganesh_festival_donations.controller;


import com.ganeshddonations.ganesh_festival_donations.annotation.PerformanceMonitor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/fast-operation")
    @PerformanceMonitor(threshold = 100)
    public String fastOperation() {
        // Simulate fast operation (under threshold)
        try { Thread.sleep(50); } catch (InterruptedException e) {}
        return "Fast operation completed!";
    }

    @GetMapping("/slow-operation")
    @PerformanceMonitor(threshold = 200)
    public String slowOperation() {
        // Simulate slow operation (over threshold)
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        return "Slow operation completed!";
    }

    @GetMapping("/variable-operation")
    @PerformanceMonitor(threshold = 300)
    public String variableOperation(@RequestParam(defaultValue = "100") int delay) {
        // Simulate variable performance based on parameter
        try { Thread.sleep(delay); } catch (InterruptedException e) {}
        return "Variable operation completed with " + delay + "ms delay!";
    }

    @GetMapping("/database-simulation")
    @PerformanceMonitor(threshold = 500)
    public String databaseSimulation() {
        // Simulate database operation
        try {
            Thread.sleep(200); // Connection time
            Thread.sleep(300); // Query execution time
            Thread.sleep(100); // Result processing time
        } catch (InterruptedException e) {}
        return "Database operation simulation completed!";
    }
}
