package com.ganeshddonations.ganesh_festival_donations.controller;




import com.ganeshddonations.ganesh_festival_donations.aspect.EnhancedPerformanceAspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
public class PerformanceMonitoringController {

    @Autowired
    private EnhancedPerformanceAspect performanceAspect;

    @GetMapping("/performance-metrics")
    public ResponseEntity<Map<String, EnhancedPerformanceAspect.PerformanceMetrics>> getPerformanceMetrics() {
        return ResponseEntity.ok(performanceAspect.getAllMetrics());
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Performance monitoring is active!");
    }
}
