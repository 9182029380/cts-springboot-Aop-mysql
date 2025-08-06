package com.ganeshddonations.ganesh_festival_donations.repository;


import com.ganeshddonations.ganesh_festival_donations.entity.Donation;
import com.ganeshddonations.ganesh_festival_donations.entity.DonationType;
import com.ganeshddonations.ganesh_festival_donations.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {

    List<Donation> findByDonorId(Long donorId);

    List<Donation> findByDonationType(DonationType donationType);

    List<Donation> findByPaymentMethod(PaymentMethod paymentMethod);

    List<Donation> findByDonationDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT SUM(d.amount) FROM Donation d")
    BigDecimal getTotalDonationAmount();

    @Query("SELECT SUM(d.amount) FROM Donation d WHERE d.donationType = ?1")
    BigDecimal getTotalAmountByDonationType(DonationType donationType);

    @Query("SELECT d FROM Donation d WHERE d.amount >= ?1 ORDER BY d.amount DESC")
    List<Donation> findDonationsAboveAmount(BigDecimal amount);

    @Query("SELECT COUNT(d) FROM Donation d WHERE d.donationDate >= ?1")
    long countDonationsSince(LocalDateTime date);
}
