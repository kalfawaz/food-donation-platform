package com.fooddonation.dto;

import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationStatus;

import java.time.LocalDateTime;

// What the frontend receives for a donation (never exposes the donor's password or email)
public record DonationResponse(
        Long donationId,
        String foodType,
        String category,
        int quantity,
        LocalDateTime preparedAt,
        LocalDateTime expiresAt,
        String pickupLocation,
        String description,
        String imageUrl,
        DonationStatus status,
        String donorName,
        String donorPhone,
        String charityName,
        String volunteerName,
        String removalReason,
        LocalDateTime createdAt
) {
    // PB-14: an available donation whose expiry time has passed is shown as EXPIRED
    public static DonationStatus displayStatus(Donation d) {
        if (d.getStatus() == DonationStatus.AVAILABLE && d.getExpiresAt().isBefore(LocalDateTime.now())) {
            return DonationStatus.EXPIRED;
        }
        return d.getStatus();
    }

    public static DonationResponse from(Donation d) {
        return new DonationResponse(d.getDonationId(), d.getFoodType(), d.getCategory(), d.getQuantity(),
                d.getPreparedAt(), d.getExpiresAt(), d.getPickupLocation(), d.getDescription(), d.getImageUrl(),
                displayStatus(d), d.getDonor().getName(), d.getDonor().getPhone(),
                d.getCharity() == null ? null : d.getCharity().getName(),
                d.getAssignment() == null ? null : d.getAssignment().getVolunteer().getName(),
                d.getRemovalReason(),
                d.getCreatedAt());
    }
}
