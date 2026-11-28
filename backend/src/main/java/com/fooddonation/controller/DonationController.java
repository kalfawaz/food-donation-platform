package com.fooddonation.controller;

import com.fooddonation.dto.DonationDto;
import com.fooddonation.dto.DonationResponse;
import com.fooddonation.dto.HistoryResponse;
import com.fooddonation.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    // Only donors can create a donation (PB-03, PB-05)
    @PostMapping
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonationResponse> create(@Valid @RequestBody DonationDto dto, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(donationService.createDonation(dto, principal.getName()));
    }

    // The logged-in donor's own donations
    @GetMapping("/mine")
    @PreAuthorize("hasRole('DONOR')")
    public List<DonationResponse> myDonations(Principal principal) {
        return donationService.getMyDonations(principal.getName());
    }

    // PB-08: edit my donation (only while it is AVAILABLE)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DONOR')")
    public DonationResponse update(@PathVariable Long id, @Valid @RequestBody DonationDto dto, Principal principal) {
        return donationService.updateDonation(id, dto, principal.getName());
    }

    // PB-08: cancel my donation (only while it is AVAILABLE)
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('DONOR')")
    public DonationResponse cancel(@PathVariable Long id, Principal principal) {
        return donationService.cancelDonation(id, principal.getName());
    }

    // PB-07: upload an optional food image (form field name: "file")
    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('DONOR')")
    public DonationResponse uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file,
                                        Principal principal) {
        return donationService.uploadImage(id, file, principal.getName());
    }

    // PB-19: the receiving charity confirms it got the food
    @PatchMapping("/{id}/receipt")
    @PreAuthorize("hasRole('CHARITY')")
    public DonationResponse confirmReceipt(@PathVariable Long id, Principal principal) {
        return donationService.confirmReceipt(id, principal.getName());
    }

    // PB-20: status history of a donation (only people involved, and the admin)
    @GetMapping("/{id}/history")
    public List<HistoryResponse> history(@PathVariable Long id, Principal principal) {
        return donationService.getHistory(id, principal.getName());
    }

    // PB-13: details of one donation (any logged-in user)
    @GetMapping("/{id}")
    public DonationResponse details(@PathVariable Long id) {
        return donationService.getDonation(id);
    }

    // PB-09 + PB-10: available donations for charities, e.g. /api/donations?q=rice&category=Bakery&location=Olaya
    @GetMapping
    @PreAuthorize("hasAnyRole('CHARITY', 'ADMIN')")
    public List<DonationResponse> available(@RequestParam(required = false) String q,
                                            @RequestParam(required = false) String category,
                                            @RequestParam(required = false) String location) {
        return donationService.getAvailableDonations(q, category, location);
    }
}
