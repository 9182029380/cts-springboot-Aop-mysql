package com.ganeshddonations.ganesh_festival_donations.controller;

import com.ganeshddonations.ganesh_festival_donations.annotation.LogExecution;
import com.ganeshddonations.ganesh_festival_donations.entity.Donor;
import com.ganeshddonations.ganesh_festival_donations.service.DonorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/donors")
@LogExecution("DonorController")
public class DonorController {

    @Autowired
    private DonorService donorService;

    @PostMapping
    public ResponseEntity<Donor> createDonor(@Valid @RequestBody Donor donor) {
        try {
            Donor savedDonor = donorService.saveDonor(donor);
            return new ResponseEntity<>(savedDonor, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<Donor>> getAllDonors() {
        List<Donor> donors = donorService.getAllDonors();
        return new ResponseEntity<>(donors, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Donor> getDonorById(@PathVariable Long id) {
        Optional<Donor> donor = donorService.getDonorById(id);
        return donor.map(d -> new ResponseEntity<>(d, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Donor> getDonorByEmail(@PathVariable String email) {
        Optional<Donor> donor = donorService.getDonorByEmail(email);
        return donor.map(d -> new ResponseEntity<>(d, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Donor>> searchDonorsByName(@RequestParam String name) {
        List<Donor> donors = donorService.searchDonorsByName(name);
        return new ResponseEntity<>(donors, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Donor> updateDonor(@PathVariable Long id, @Valid @RequestBody Donor donor) {
        donor.setId(id);
        try {
            Donor updatedDonor = donorService.updateDonor(donor);
            return new ResponseEntity<>(updatedDonor, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonor(@PathVariable Long id) {
        try {
            donorService.deleteDonor(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getTotalDonorCount() {
        long count = donorService.getTotalDonorCount();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}
