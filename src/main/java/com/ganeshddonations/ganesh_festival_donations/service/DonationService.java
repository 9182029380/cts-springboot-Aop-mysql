package com.ganeshddonations.ganesh_festival_donations.service;

import com.ganeshddonations.ganesh_festival_donations.annotation.LogExecution;
import com.ganeshddonations.ganesh_festival_donations.annotation.PerformanceMonitor;
import com.ganeshddonations.ganesh_festival_donations.annotation.ValidateDonation;
import com.ganeshddonations.ganesh_festival_donations.entity.Donation;
import com.ganeshddonations.ganesh_festival_donations.entity.DonationType;
import com.ganeshddonations.ganesh_festival_donations.entity.PaymentMethod;
import com.ganeshddonations.ganesh_festival_donations.repository.DonationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@LogExecution
public class DonationService {

    private static final Logger logger = LoggerFactory.getLogger(DonationService.class);

    @Autowired
    private DonationRepository donationRepository;

    @ValidateDonation
    @PerformanceMonitor(threshold = 800)
    @Transactional
    public Donation saveDonation(Donation donation) {
        logger.info("Processing donation of amount: {} from donor: {}",
                donation.getAmount(), donation.getDonor().getName());

        // Generate transaction ID if not provided
        if (donation.getTransactionId() == null || donation.getTransactionId().isEmpty()) {
            donation.setTransactionId(generateTransactionId());
        }

        Donation savedDonation = donationRepository.save(donation);
        logger.info("Donation saved successfully with ID: {}", savedDonation.getId());

        return savedDonation;
    }

    @PerformanceMonitor(threshold = 400)
    public List<Donation> getAllDonations() {
        return donationRepository.findAll();
    }

    public Optional<Donation> getDonationById(Long id) {
        return donationRepository.findById(id);
    }

    public List<Donation> getDonationsByDonor(Long donorId) {
        return donationRepository.findByDonorId(donorId);
    }

    public List<Donation> getDonationsByType(DonationType donationType) {
        return donationRepository.findByDonationType(donationType);
    }

    public List<Donation> getDonationsByPaymentMethod(PaymentMethod paymentMethod) {
        return donationRepository.findByPaymentMethod(paymentMethod);
    }

    @PerformanceMonitor(threshold = 1000)
    public List<Donation> getDonationsBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        return donationRepository.findByDonationDateBetween(startDate, endDate);
    }

    @PerformanceMonitor(threshold = 10)
    public BigDecimal getTotalDonationAmount() {
        BigDecimal total = donationRepository.getTotalDonationAmount();
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalAmountByType(DonationType donationType) {
        BigDecimal total = donationRepository.getTotalAmountByDonationType(donationType);
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<Donation> getHighValueDonations(BigDecimal minAmount) {
        return donationRepository.findDonationsAboveAmount(minAmount);
    }

    public long getRecentDonationsCount(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return donationRepository.countDonationsSince(since);
    }

    private String generateTransactionId() {
        return "GD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
