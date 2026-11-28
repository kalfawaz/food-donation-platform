package com.fooddonation.dto;

import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationRequest;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.RequestStatus;

import java.time.LocalDateTime;

// A donation request as the frontend sees it, with the main donation and charity details
public record RequestResponse(
        Long requestId,
        Long donationId,
        String foodType,
        int quantity,
        String pickupLocation,
        LocalDateTime expiresAt,
        DonationStatus donationStatus,
        String charityName,
        String charityPhone,
        String note,
        RequestStatus status,
        LocalDateTime requestedAt
) {
    public static RequestResponse from(DonationRequest r) {
        Donation d = r.getDonation();
        return new RequestResponse(r.getRequestId(), d.getDonationId(), d.getFoodType(), d.getQuantity(),
                d.getPickupLocation(), d.getExpiresAt(), DonationResponse.displayStatus(d),
                r.getCharity().getName(), r.getCharity().getPhone(), r.getNote(), r.getStatus(), r.getRequestedAt());
    }
}
