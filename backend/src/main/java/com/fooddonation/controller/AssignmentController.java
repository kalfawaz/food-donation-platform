package com.fooddonation.controller;

import com.fooddonation.dto.AssignmentResponse;
import com.fooddonation.service.AssignmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

// Volunteer deliveries (PB-16, PB-17, PB-18)
@RestController
@RequestMapping("/api/assignments")
@PreAuthorize("hasRole('VOLUNTEER')")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/mine")
    public List<AssignmentResponse> myAssignments(Principal principal) {
        return assignmentService.getMyAssignments(principal.getName());
    }

    @PatchMapping("/{id}/pickup")
    public AssignmentResponse confirmPickup(@PathVariable Long id, Principal principal) {
        return assignmentService.confirmPickup(id, principal.getName());
    }

    @PatchMapping("/{id}/deliver")
    public AssignmentResponse confirmDelivery(@PathVariable Long id, Principal principal) {
        return assignmentService.confirmDelivery(id, principal.getName());
    }
}
