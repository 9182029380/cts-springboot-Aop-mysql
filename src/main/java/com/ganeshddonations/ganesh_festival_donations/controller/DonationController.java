package com.ganeshddonations.ganesh_festival_donations.controller;

import com.ganeshddonations.ganesh_festival_donations.annotation.LogExecution;
import com.ganeshddonations.ganesh_festival_donations.entity.Donation;
import com.ganeshddonations.ganesh_festival_donations.entity.DonationType;
import com.ganeshddonations.ganesh_festival_donations.entity.PaymentMethod;
import com.ganeshddonations.ganesh_festival_donations.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/donations")
@LogExecution("DonationController")
public class DonationController {

    @Autowired
    private DonationService donationService;

    @PostMapping
    public ResponseEntity<Donation> createDonation(@Valid @RequestBody Donation donation) {
        try {
            Donation savedDonation = donationService.saveDonation(donation);
            return new ResponseEntity<>(savedDonation, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<Donation>> getAllDonations() {
        List<Donation> donations = donationService.getAllDonations();
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Donation> getDonationById(@PathVariable Long id) {
        Optional<Donation> donation = donationService.getDonationById(id);
        return donation.map(d -> new ResponseEntity<>(d, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/donor/{donorId}")
    public ResponseEntity<List<Donation>> getDonationsByDonor(@PathVariable Long donorId) {
        List<Donation> donations = donationService.getDonationsByDonor(donorId);
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }

    @GetMapping("/type/{donationType}")
    public ResponseEntity<List<Donation>> getDonationsByType(@PathVariable DonationType donationType) {
        List<Donation> donations = donationService.getDonationsByType(donationType);
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }

    @GetMapping("/payment-method/{paymentMethod}")
    public ResponseEntity<List<Donation>> getDonationsByPaymentMethod(@PathVariable PaymentMethod paymentMethod) {
        List<Donation> donations = donationService.getDonationsByPaymentMethod(paymentMethod);
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<Donation>> getDonationsBetweenDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<Donation> donations = donationService.getDonationsBetweenDates(startDate, endDate);
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }

    @GetMapping("/total-amount")
    public ResponseEntity<BigDecimal> getTotalDonationAmount() {
        BigDecimal totalAmount = donationService.getTotalDonationAmount();
        return new ResponseEntity<>(totalAmount, HttpStatus.OK);
    }

    @GetMapping("/total-amount/type/{donationType}")
    public ResponseEntity<BigDecimal> getTotalAmountByType(@PathVariable DonationType donationType) {
        BigDecimal totalAmount = donationService.getTotalAmountByType(donationType);
        return new ResponseEntity<>(totalAmount, HttpStatus.OK);
    }

    @GetMapping("/high-value")
    public ResponseEntity<List<Donation>> getHighValueDonations(@RequestParam BigDecimal minAmount) {
        List<Donation> donations = donationService.getHighValueDonations(minAmount);
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }

    @GetMapping("/recent-count")
    public ResponseEntity<Long> getRecentDonationsCount(@RequestParam(defaultValue = "7") int days) {
        long count = donationService.getRecentDonationsCount(days);
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}
