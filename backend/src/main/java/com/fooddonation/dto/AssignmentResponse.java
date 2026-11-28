package com.fooddonation.dto;

import com.fooddonation.model.Assignment;
import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.User;

import java.time.LocalDateTime;

// PB-16: what the volunteer needs to pick up and deliver the food
public record AssignmentResponse(
        Long assignmentId,
        Long donationId,
        String foodType,
        int quantity,
        LocalDateTime expiresAt,
        DonationStatus donationStatus,
        String pickupLocation,
        String donorName,
        String donorPhone,
        String charityName,
        String charityPhone,
        String charityAddress,
        String volunteerName,
        LocalDateTime assignedAt,
        LocalDateTime pickedUpAt,
        LocalDateTime deliveredAt
) {
    public static AssignmentResponse from(Assignment a) {
        Donation d = a.getDonation();
        User charity = d.getCharity();
        return new AssignmentResponse(a.getAssignmentId(), d.getDonationId(), d.getFoodType(), d.getQuantity(),
                d.getExpiresAt(), d.getStatus(), d.getPickupLocation(),
                d.getDonor().getName(), d.getDonor().getPhone(),
                charity == null ? null : charity.getName(),
                charity == null ? null : charity.getPhone(),
                charity == null ? null : charity.getAddress(),
                a.getVolunteer().getName(),
                a.getAssignedAt(), a.getPickedUpAt(), a.getDeliveredAt());
    }
}
