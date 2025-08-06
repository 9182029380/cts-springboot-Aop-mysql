package com.ganeshddonations.ganesh_festival_donations.repository;

import com.ganeshddonations.ganesh_festival_donations.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DonorRepository extends JpaRepository<Donor, Long> {

    Optional<Donor> findByEmail(String email);

    List<Donor> findByNameContainingIgnoreCase(String name);

    @Query("SELECT d FROM Donor d WHERE d.phone = ?1")
    Optional<Donor> findByPhone(String phone);

    @Query("SELECT COUNT(d) FROM Donor d")
    long countTotalDonors();
}
