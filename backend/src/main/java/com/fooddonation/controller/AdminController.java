package com.fooddonation.controller;

import com.fooddonation.dto.AssignRequest;
import com.fooddonation.dto.AssignmentResponse;
import com.fooddonation.dto.DashboardResponse;
import com.fooddonation.dto.DonationResponse;
import com.fooddonation.dto.MonthlyReportRow;
import com.fooddonation.dto.RemoveListingRequest;
import com.fooddonation.dto.UserSummary;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.Role;
import com.fooddonation.service.AdminService;
import com.fooddonation.service.AssignmentService;
import com.fooddonation.service.DonationService;
import com.fooddonation.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Year;
import java.util.List;

// Administrator only (PB-15, PB-22, PB-23, PB-24, PB-25, PB-26)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final DonationService donationService;
    private final AssignmentService assignmentService;
    private final AdminService adminService;

    public AdminController(UserService userService, DonationService donationService,
                           AssignmentService assignmentService, AdminService adminService) {
        this.userService = userService;
        this.donationService = donationService;
        this.assignmentService = assignmentService;
        this.adminService = adminService;
    }

    // PB-22: list users, e.g. /api/admin/users?role=VOLUNTEER
    @GetMapping("/users")
    public List<UserSummary> users(@RequestParam(required = false) Role role) {
        return userService.listUsers(role);
    }

    @PatchMapping("/users/{id}/disable")
    public UserSummary disable(@PathVariable Long id) {
        return userService.setDisabled(id, true);
    }

    @PatchMapping("/users/{id}/enable")
    public UserSummary enable(@PathVariable Long id) {
        return userService.setDisabled(id, false);
    }

    // PB-24: monitor donations, all or by status, e.g. /api/admin/donations?status=APPROVED,ASSIGNED
    @GetMapping("/donations")
    public List<DonationResponse> donations(@RequestParam(required = false) List<DonationStatus> status) {
        return donationService.getAllDonations(status);
    }

    // PB-15: assign a volunteer to an approved donation
    @PostMapping("/donations/{id}/assign")
    public AssignmentResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request,
                                     Principal principal) {
        return assignmentService.assignVolunteer(id, request.volunteerId(), principal.getName());
    }

    // PB-23: remove a problematic listing, body: { "reason": "..." }
    @PatchMapping("/donations/{id}/remove")
    public DonationResponse remove(@PathVariable Long id, @Valid @RequestBody RemoveListingRequest request,
                                   Principal principal) {
        return adminService.removeListing(id, request.reason(), principal.getName());
    }

    // PB-25: dashboard numbers
    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return adminService.dashboard();
    }

    // PB-26: monthly report, e.g. /api/admin/reports/monthly?year=2026 (default: this year)
    @GetMapping("/reports/monthly")
    public List<MonthlyReportRow> monthlyReport(@RequestParam(required = false) Integer year) {
        return adminService.monthlyReport(year == null ? Year.now().getValue() : year);
    }
}
