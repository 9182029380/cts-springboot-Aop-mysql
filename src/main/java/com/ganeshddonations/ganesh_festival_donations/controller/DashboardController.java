package com.ganeshddonations.ganesh_festival_donations.controller;

import com.ganeshddonations.ganesh_festival_donations.annotation.LogExecution;
import com.ganeshddonations.ganesh_festival_donations.annotation.PerformanceMonitor;
import com.ganeshddonations.ganesh_festival_donations.entity.DonationType;
import com.ganeshddonations.ganesh_festival_donations.service.DonationService;
import com.ganeshddonations.ganesh_festival_donations.service.DonorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@LogExecution("DashboardController")
public class DashboardController {

    @Autowired
    private DonationService donationService;

    @Autowired
    private DonorService donorService;

    @GetMapping("/stats")
    @PerformanceMonitor(threshold = 2000)
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // Total statistics
        stats.put("totalDonors", donorService.getTotalDonorCount());
        stats.put("totalDonationAmount", donationService.getTotalDonationAmount());
        stats.put("recentDonationsCount", donationService.getRecentDonationsCount(7));

        // Donations by type
        Map<String, BigDecimal> donationsByType = new HashMap<>();
        for (DonationType type : DonationType.values()) {
            donationsByType.put(type.name(), donationService.getTotalAmountByType(type));
        }
        stats.put("donationsByType", donationsByType);

        // High value donations
        stats.put("highValueDonationsCount",
                donationService.getHighValueDonations(new BigDecimal("10000")).size());

        return new ResponseEntity<>(stats, HttpStatus.OK);
    }

    @GetMapping("/summary")
    @PerformanceMonitor(threshold = 1500)
    public ResponseEntity<Map<String, String>> getDashboardSummary() {
        Map<String, String> summary = new HashMap<>();

        BigDecimal totalAmount = donationService.getTotalDonationAmount();
        long totalDonors = donorService.getTotalDonorCount();
        long recentDonations = donationService.getRecentDonationsCount(30);

        summary.put("message", "Ganesh Festival Donation Summary");
        summary.put("totalCollected", "₹" + totalAmount.toString());
        summary.put("totalDonors", String.valueOf(totalDonors));
        summary.put("thisMonth", String.valueOf(recentDonations) + " donations");
        summary.put("status", "Active Collection Period");

        return new ResponseEntity<>(summary, HttpStatus.OK);
    }
}
