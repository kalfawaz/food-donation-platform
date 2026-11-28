package com.fooddonation.repository;

import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationRequest;
import com.fooddonation.model.RequestStatus;
import com.fooddonation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonationRequestRepository extends JpaRepository<DonationRequest, Long> {

    // PB-21: requests sent by one charity
    List<DonationRequest> findByCharityOrderByRequestedAtDesc(User charity);

    // PB-12: requests for the donations of one donor
    List<DonationRequest> findByDonationDonorOrderByRequestedAtDesc(User donor);

    // PB-23: pending requests are rejected when the admin removes the listing
    List<DonationRequest> findByDonationAndStatus(Donation donation, RequestStatus status);
}
