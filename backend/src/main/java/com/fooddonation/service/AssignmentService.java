package com.fooddonation.service;

import com.fooddonation.dto.AssignmentResponse;
import com.fooddonation.exception.BadRequestException;
import com.fooddonation.exception.ForbiddenException;
import com.fooddonation.exception.NotFoundException;
import com.fooddonation.model.Assignment;
import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.Role;
import com.fooddonation.model.User;
import com.fooddonation.repository.AssignmentRepository;
import com.fooddonation.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Volunteer deliveries: assign (PB-15), view (PB-16), pickup (PB-17), delivery (PB-18)
@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final DonationService donationService;
    private final UserService userService;

    public AssignmentService(AssignmentRepository assignmentRepository, UserRepository userRepository,
                             DonationService donationService, UserService userService) {
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.donationService = donationService;
        this.userService = userService;
    }

    // PB-15: the administrator assigns a volunteer to an APPROVED donation
    @Transactional
    public AssignmentResponse assignVolunteer(Long donationId, Long volunteerId, String adminEmail) {
        Donation donation = donationService.findDonation(donationId);
        if (donation.getStatus() != DonationStatus.APPROVED) {
            throw new BadRequestException("Only approved donations can be assigned to a volunteer");
        }
        User volunteer = userRepository.findById(volunteerId)
                .orElseThrow(() -> new NotFoundException("Volunteer not found"));
        if (volunteer.getRole() != Role.VOLUNTEER || volunteer.isDisabled()) {
            throw new BadRequestException("Please choose an active volunteer");
        }

        Assignment assignment = new Assignment();
        assignment.setDonation(donation);
        assignment.setVolunteer(volunteer);
        assignmentRepository.save(assignment);
        donationService.changeStatus(donation, DonationStatus.ASSIGNED, userService.findByEmail(adminEmail));
        return AssignmentResponse.from(assignment);
    }

    // PB-16: my deliveries (volunteer)
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getMyAssignments(String volunteerEmail) {
        return assignmentRepository.findByVolunteerOrderByAssignedAtDesc(userService.findByEmail(volunteerEmail))
                .stream().map(AssignmentResponse::from).toList();
    }

    // PB-17: the volunteer picked up the food from the donor
    @Transactional
    public AssignmentResponse confirmPickup(Long assignmentId, String volunteerEmail) {
        Assignment assignment = findOwnAssignment(assignmentId, volunteerEmail);
        if (assignment.getDonation().getStatus() != DonationStatus.ASSIGNED) {
            throw new BadRequestException("Pickup can only be confirmed once, after the donation is assigned");
        }
        assignment.setPickedUpAt(LocalDateTime.now());
        donationService.changeStatus(assignment.getDonation(), DonationStatus.PICKED_UP, assignment.getVolunteer());
        return AssignmentResponse.from(assignmentRepository.save(assignment));
    }

    // PB-18: the volunteer delivered the food to the charity
    @Transactional
    public AssignmentResponse confirmDelivery(Long assignmentId, String volunteerEmail) {
        Assignment assignment = findOwnAssignment(assignmentId, volunteerEmail);
        if (assignment.getDonation().getStatus() != DonationStatus.PICKED_UP) {
            throw new BadRequestException("Please confirm the pickup before the delivery");
        }
        assignment.setDeliveredAt(LocalDateTime.now());
        donationService.changeStatus(assignment.getDonation(), DonationStatus.DELIVERED, assignment.getVolunteer());
        return AssignmentResponse.from(assignmentRepository.save(assignment));
    }

    private Assignment findOwnAssignment(Long assignmentId, String volunteerEmail) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Assignment not found"));
        if (!assignment.getVolunteer().getEmail().equals(volunteerEmail)) {
            throw new ForbiddenException("This delivery is assigned to another volunteer");
        }
        return assignment;
    }
}
