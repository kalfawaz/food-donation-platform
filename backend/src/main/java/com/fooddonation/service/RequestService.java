package com.fooddonation.service;

import com.fooddonation.dto.DecisionDto;
import com.fooddonation.dto.RequestDto;
import com.fooddonation.dto.RequestResponse;
import com.fooddonation.exception.BadRequestException;
import com.fooddonation.exception.ConflictException;
import com.fooddonation.exception.ForbiddenException;
import com.fooddonation.exception.NotFoundException;
import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationRequest;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.RequestStatus;
import com.fooddonation.model.StatusHistory;
import com.fooddonation.model.User;
import com.fooddonation.repository.DonationRepository;
import com.fooddonation.repository.DonationRequestRepository;
import com.fooddonation.repository.StatusHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Donation requests: a charity asks for a donation, the donor approves or rejects (UC-02, UC-03)
@Service
public class RequestService {

    private final DonationRequestRepository requestRepository;
    private final DonationRepository donationRepository;
    private final StatusHistoryRepository historyRepository;
    private final DonationService donationService;
    private final UserService userService;

    public RequestService(DonationRequestRepository requestRepository, DonationRepository donationRepository,
                          StatusHistoryRepository historyRepository, DonationService donationService,
                          UserService userService) {
        this.requestRepository = requestRepository;
        this.donationRepository = donationRepository;
        this.historyRepository = historyRepository;
        this.donationService = donationService;
        this.userService = userService;
    }

    // PB-11: the charity requests an available donation
    @Transactional
    public RequestResponse requestDonation(Long donationId, RequestDto dto, String charityEmail) {
        User charity = userService.findByEmail(charityEmail);
        Donation donation = donationService.findDonation(donationId);

        // Saves the request only if the donation is still available (see DonationRepository)
        if (donationRepository.markRequestedIfAvailable(donationId, LocalDateTime.now()) == 0) {
            throw new ConflictException("This donation is no longer available");
        }
        donation.setStatus(DonationStatus.REQUESTED);
        historyRepository.save(new StatusHistory(donation, DonationStatus.AVAILABLE, DonationStatus.REQUESTED, charity));

        DonationRequest request = new DonationRequest();
        request.setDonation(donation);
        request.setCharity(charity);
        request.setNote(dto == null ? null : dto.note());
        return RequestResponse.from(requestRepository.save(request));
    }

    // PB-21: the charity's own requests and their status
    @Transactional(readOnly = true)
    public List<RequestResponse> getMyRequests(String charityEmail) {
        return requestRepository.findByCharityOrderByRequestedAtDesc(userService.findByEmail(charityEmail))
                .stream().map(RequestResponse::from).toList();
    }

    // PB-12: requests for my donations (donor)
    @Transactional(readOnly = true)
    public List<RequestResponse> getReceivedRequests(String donorEmail) {
        return requestRepository.findByDonationDonorOrderByRequestedAtDesc(userService.findByEmail(donorEmail))
                .stream().map(RequestResponse::from).toList();
    }

    // PB-12: approve -> request and donation APPROVED; reject -> request REJECTED, donation back to AVAILABLE
    @Transactional
    public RequestResponse decide(Long requestId, DecisionDto dto, String donorEmail) {
        DonationRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));
        Donation donation = request.getDonation();
        User donor = donation.getDonor();

        if (!donor.getEmail().equals(donorEmail)) {
            throw new ForbiddenException("You can only answer requests for your own donations");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("This request was already answered");
        }

        if (dto.decision() == RequestStatus.APPROVED) {
            if (donation.getExpiresAt().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("This food has already expired");
            }
            request.setStatus(RequestStatus.APPROVED);
            donation.setCharity(request.getCharity());   // this charity will receive the food
            donationService.changeStatus(donation, DonationStatus.APPROVED, donor);
        } else if (dto.decision() == RequestStatus.REJECTED) {
            request.setStatus(RequestStatus.REJECTED);
            donationService.changeStatus(donation, DonationStatus.AVAILABLE, donor);
        } else {
            throw new BadRequestException("Decision must be APPROVED or REJECTED");
        }
        return RequestResponse.from(requestRepository.save(request));
    }
}
