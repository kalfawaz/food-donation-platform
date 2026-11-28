package com.fooddonation.service;

import com.fooddonation.dto.DonationDto;
import com.fooddonation.dto.DonationResponse;
import com.fooddonation.dto.HistoryResponse;
import com.fooddonation.exception.BadRequestException;
import com.fooddonation.exception.ForbiddenException;
import com.fooddonation.exception.NotFoundException;
import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.Role;
import com.fooddonation.model.StatusHistory;
import com.fooddonation.model.User;
import com.fooddonation.repository.DonationRepository;
import com.fooddonation.repository.StatusHistoryRepository;
import com.fooddonation.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final StatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final ImageStorageService imageStorage;

    public DonationService(DonationRepository donationRepository, StatusHistoryRepository historyRepository,
                           UserRepository userRepository, ImageStorageService imageStorage) {
        this.donationRepository = donationRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.imageStorage = imageStorage;
    }

    // PB-05, PB-06: create a donation
    @Transactional
    public DonationResponse createDonation(DonationDto dto, String donorEmail) {
        validateDates(dto);
        User donor = findUser(donorEmail);
        Donation donation = new Donation();
        donation.setDonor(donor);
        copyFields(dto, donation);
        donation.setStatus(DonationStatus.AVAILABLE);

        Donation saved = donationRepository.save(donation);
        historyRepository.save(new StatusHistory(saved, null, DonationStatus.AVAILABLE, donor));
        return DonationResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<DonationResponse> getMyDonations(String donorEmail) {
        return donationRepository.findByDonorOrderByCreatedAtDesc(findUser(donorEmail))
                .stream().map(DonationResponse::from).toList();
    }

    // PB-08: the donor edits their own donation while it is still available
    @Transactional
    public DonationResponse updateDonation(Long id, DonationDto dto, String donorEmail) {
        Donation donation = findOwnAvailableDonation(id, donorEmail, "edited");
        validateDates(dto);
        copyFields(dto, donation);
        return DonationResponse.from(donationRepository.save(donation));
    }

    // PB-08: the donor cancels their own donation while it is still available
    @Transactional
    public DonationResponse cancelDonation(Long id, String donorEmail) {
        Donation donation = findOwnAvailableDonation(id, donorEmail, "cancelled");
        changeStatus(donation, DonationStatus.CANCELLED, donation.getDonor());
        return DonationResponse.from(donation);
    }

    // PB-07: attach an optional image to my available donation
    @Transactional
    public DonationResponse uploadImage(Long id, MultipartFile file, String donorEmail) {
        Donation donation = findOwnAvailableDonation(id, donorEmail, "changed");
        String fileName = imageStorage.saveDonationImage(id, file);
        donation.setImageUrl("/api/images/" + fileName);
        return DonationResponse.from(donationRepository.save(donation));
    }

    // PB-19: the charity confirms it received the food -> COMPLETED
    @Transactional
    public DonationResponse confirmReceipt(Long id, String charityEmail) {
        Donation donation = findDonation(id);
        if (donation.getCharity() == null || !donation.getCharity().getEmail().equals(charityEmail)) {
            throw new ForbiddenException("Only the charity receiving this donation can confirm it");
        }
        if (donation.getStatus() != DonationStatus.DELIVERED) {
            throw new BadRequestException("You can confirm receipt only after the volunteer delivers the food");
        }
        changeStatus(donation, DonationStatus.COMPLETED, donation.getCharity());
        return DonationResponse.from(donation);
    }

    // PB-20: status history. Only the people involved in the donation (and the admin) can see it.
    @Transactional(readOnly = true)
    public List<HistoryResponse> getHistory(Long id, String email) {
        Donation donation = findDonation(id);
        User user = findUser(email);
        boolean involved = user.getRole() == Role.ADMIN
                || donation.getDonor().getEmail().equals(email)
                || (donation.getCharity() != null && donation.getCharity().getEmail().equals(email))
                || (donation.getAssignment() != null && donation.getAssignment().getVolunteer().getEmail().equals(email));
        if (!involved) {
            throw new ForbiddenException("You can only see the history of donations you are part of");
        }
        return historyRepository.findByDonationOrderByChangedAtAscHistoryIdAsc(donation)
                .stream().map(HistoryResponse::from).toList();
    }

    // Admin: all donations, optionally only some statuses
    @Transactional(readOnly = true)
    public List<DonationResponse> getAllDonations(Collection<DonationStatus> statuses) {
        List<Donation> list = (statuses == null || statuses.isEmpty())
                ? donationRepository.findAllByOrderByCreatedAtDesc()
                : donationRepository.findByStatusInOrderByCreatedAtDesc(statuses);
        return list.stream().map(DonationResponse::from).toList();
    }

    // Changes the status and saves a history row (used for every status change)
    public void changeStatus(Donation donation, DonationStatus newStatus, User changedBy) {
        DonationStatus oldStatus = donation.getStatus();
        donation.setStatus(newStatus);
        donationRepository.save(donation);
        historyRepository.save(new StatusHistory(donation, oldStatus, newStatus, changedBy));
    }

    private Donation findOwnAvailableDonation(Long id, String donorEmail, String action) {
        Donation donation = findDonation(id);
        if (!donation.getDonor().getEmail().equals(donorEmail)) {
            throw new ForbiddenException("You can only change your own donations");
        }
        if (DonationResponse.displayStatus(donation) != DonationStatus.AVAILABLE) {
            throw new BadRequestException("Only available donations can be " + action);
        }
        return donation;
    }

    // Date rules from the acceptance criteria (Section 4.3)
    private void validateDates(DonationDto dto) {
        if (!dto.expiresAt().isAfter(dto.preparedAt())) {
            throw new BadRequestException("Expiry time must be after preparation time");
        }
        if (!dto.expiresAt().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("This food has already expired");
        }
    }

    private void copyFields(DonationDto dto, Donation donation) {
        donation.setFoodType(dto.foodType().trim());
        donation.setCategory(dto.category());
        donation.setQuantity(dto.quantity());
        donation.setPreparedAt(dto.preparedAt());
        donation.setExpiresAt(dto.expiresAt());
        donation.setPickupLocation(dto.pickupLocation().trim());
        donation.setDescription(dto.description());
    }

    // PB-09 + PB-10: available donations, with optional search and filters.
    // Expired donations are not shown. Closest expiry first, so urgent food is seen first.
    @Transactional(readOnly = true)
    public List<DonationResponse> getAvailableDonations(String search, String category, String location) {
        return donationRepository
                .findByStatusAndExpiresAtAfterOrderByExpiresAtAsc(DonationStatus.AVAILABLE, LocalDateTime.now())
                .stream()
                .filter(d -> isEmpty(category) || d.getCategory().equalsIgnoreCase(category))
                .filter(d -> isEmpty(search) || contains(d.getFoodType(), search) || contains(d.getDescription(), search))
                .filter(d -> isEmpty(location) || contains(d.getPickupLocation(), location))
                .map(DonationResponse::from)
                .toList();
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }

    private static boolean contains(String text, String part) {
        return text != null && text.toLowerCase().contains(part.trim().toLowerCase());
    }

    // PB-13: full details of one donation
    @Transactional(readOnly = true)
    public DonationResponse getDonation(Long id) {
        return DonationResponse.from(findDonation(id));
    }

    public Donation findDonation(Long id) {
        return donationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Donation not found"));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));
    }
}
