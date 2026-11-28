package com.fooddonation.service;

import com.fooddonation.dto.DashboardResponse;
import com.fooddonation.dto.DonationResponse;
import com.fooddonation.dto.MonthlyReportRow;
import com.fooddonation.exception.BadRequestException;
import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationRequest;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.RequestStatus;
import com.fooddonation.model.Role;
import com.fooddonation.model.StatusHistory;
import com.fooddonation.model.User;
import com.fooddonation.repository.DonationRepository;
import com.fooddonation.repository.DonationRequestRepository;
import com.fooddonation.repository.StatusHistoryRepository;
import com.fooddonation.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

// Administrator features of Sprint 4: remove listings (PB-23), dashboard (PB-25), monthly report (PB-26)
@Service
public class AdminService {

    private final DonationRepository donationRepository;
    private final DonationRequestRepository requestRepository;
    private final StatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final DonationService donationService;
    private final UserService userService;

    public AdminService(DonationRepository donationRepository, DonationRequestRepository requestRepository,
                        StatusHistoryRepository historyRepository, UserRepository userRepository,
                        DonationService donationService, UserService userService) {
        this.donationRepository = donationRepository;
        this.requestRepository = requestRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.donationService = donationService;
        this.userService = userService;
    }

    // PB-23: remove an invalid or inappropriate listing (only before a request is approved)
    @Transactional
    public DonationResponse removeListing(Long donationId, String reason, String adminEmail) {
        Donation donation = donationService.findDonation(donationId);
        if (donation.getStatus() != DonationStatus.AVAILABLE && donation.getStatus() != DonationStatus.REQUESTED) {
            throw new BadRequestException("Only available or requested listings can be removed");
        }
        // A charity that was waiting for this donation gets its request rejected
        for (DonationRequest request : requestRepository.findByDonationAndStatus(donation, RequestStatus.PENDING)) {
            request.setStatus(RequestStatus.REJECTED);
            requestRepository.save(request);
        }
        donation.setRemovalReason(reason.trim());
        donationService.changeStatus(donation, DonationStatus.CANCELLED, userService.findByEmail(adminEmail));
        return DonationResponse.from(donation);
    }

    // PB-25: dashboard numbers
    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        List<User> users = userRepository.findAll();
        List<Donation> donations = donationRepository.findAll();

        Map<String, Long> usersByRole = new LinkedHashMap<>();
        for (Role role : Role.values()) {
            usersByRole.put(role.name(), users.stream().filter(u -> u.getRole() == role).count());
        }
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (DonationStatus status : DonationStatus.values()) {
            byStatus.put(status.name(), count(donations, d -> DonationResponse.displayStatus(d) == status));
        }

        YearMonth thisMonth = YearMonth.now();
        List<StatusHistory> completions = historyRepository.findByNewStatusIn(List.of(DonationStatus.COMPLETED));
        long completedThisMonth = completions.stream()
                .filter(h -> YearMonth.from(h.getChangedAt()).equals(thisMonth)).count();
        long portionsDelivered = donations.stream()
                .filter(d -> d.getStatus() == DonationStatus.COMPLETED).mapToLong(Donation::getQuantity).sum();
        long activeVolunteers = users.stream()
                .filter(u -> u.getRole() == Role.VOLUNTEER && !u.isDisabled()).count();

        return new DashboardResponse(users.size(), usersByRole, donations.size(), byStatus,
                byStatus.get("AVAILABLE"),
                byStatus.get("APPROVED"),
                byStatus.get("ASSIGNED") + byStatus.get("PICKED_UP") + byStatus.get("DELIVERED"),
                completedThisMonth, portionsDelivered, activeVolunteers);
    }

    // PB-26: for each month of the year: created, completed, cancelled, expired, portions delivered
    @Transactional(readOnly = true)
    public List<MonthlyReportRow> monthlyReport(int year) {
        List<Donation> donations = donationRepository.findAll();
        List<StatusHistory> changes = historyRepository.findByNewStatusIn(
                List.of(DonationStatus.COMPLETED, DonationStatus.CANCELLED));

        List<MonthlyReportRow> rows = new ArrayList<>();
        for (Month month : Month.values()) {
            YearMonth ym = YearMonth.of(year, month);
            long created = count(donations, d -> YearMonth.from(d.getCreatedAt()).equals(ym));
            long expired = count(donations, d -> DonationResponse.displayStatus(d) == DonationStatus.EXPIRED
                    && YearMonth.from(d.getExpiresAt()).equals(ym));
            List<StatusHistory> completedIn = changes.stream()
                    .filter(h -> h.getNewStatus() == DonationStatus.COMPLETED && YearMonth.from(h.getChangedAt()).equals(ym))
                    .toList();
            long cancelled = changes.stream()
                    .filter(h -> h.getNewStatus() == DonationStatus.CANCELLED && YearMonth.from(h.getChangedAt()).equals(ym))
                    .count();
            long portions = completedIn.stream().mapToLong(h -> h.getDonation().getQuantity()).sum();
            rows.add(new MonthlyReportRow(month.getValue(), month.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                    created, completedIn.size(), cancelled, expired, portions));
        }
        return rows;
    }

    private static long count(List<Donation> donations, Predicate<Donation> rule) {
        return donations.stream().filter(rule).count();
    }

}
