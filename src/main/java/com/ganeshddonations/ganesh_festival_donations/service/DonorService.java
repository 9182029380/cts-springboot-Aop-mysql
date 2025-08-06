package com.ganeshddonations.ganesh_festival_donations.service;

import com.ganeshddonations.ganesh_festival_donations.annotation.LogExecution;
import com.ganeshddonations.ganesh_festival_donations.annotation.PerformanceMonitor;
import com.ganeshddonations.ganesh_festival_donations.entity.Donor;
import com.ganeshddonations.ganesh_festival_donations.repository.DonorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@LogExecution
public class DonorService {

    private static final Logger logger = LoggerFactory.getLogger(DonorService.class);

    @Autowired
    private DonorRepository donorRepository;

    @PerformanceMonitor(threshold = 500)
    @Transactional
    public Donor saveDonor(Donor donor) {
        logger.info("Saving donor: {}", donor.getName());

        // Check if donor with same email exists
        Optional<Donor> existingDonor = donorRepository.findByEmail(donor.getEmail());
        if (existingDonor.isPresent()) {
            throw new RuntimeException("Donor with email " + donor.getEmail() + " already exists");
        }

        return donorRepository.save(donor);
    }

    @PerformanceMonitor(threshold = 300)
    public List<Donor> getAllDonors() {
        return donorRepository.findAll();
    }

    @PerformanceMonitor(threshold = 200)
    public Optional<Donor> getDonorById(Long id) {
        return donorRepository.findById(id);
    }

    @PerformanceMonitor(threshold = 200)
    public Optional<Donor> getDonorByEmail(String email) {
        return donorRepository.findByEmail(email);
    }

    public List<Donor> searchDonorsByName(String name) {
        return donorRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional
    public Donor updateDonor(Donor donor) {
        logger.info("Updating donor with ID: {}", donor.getId());
        return donorRepository.save(donor);
    }

    @Transactional
    public void deleteDonor(Long id) {
        logger.info("Deleting donor with ID: {}", id);
        donorRepository.deleteById(id);
    }

    public long getTotalDonorCount() {
        return donorRepository.countTotalDonors();
    }
}
