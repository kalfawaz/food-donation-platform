package com.fooddonation.controller;

import com.fooddonation.dto.DecisionDto;
import com.fooddonation.dto.RequestDto;
import com.fooddonation.dto.RequestResponse;
import com.fooddonation.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    // PB-11: request a donation (409 if it is no longer available)
    @PostMapping("/donations/{id}/requests")
    @PreAuthorize("hasRole('CHARITY')")
    public ResponseEntity<RequestResponse> request(@PathVariable Long id,
                                                   @Valid @RequestBody(required = false) RequestDto dto,
                                                   Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestService.requestDonation(id, dto, principal.getName()));
    }

    // PB-21: my requests (charity)
    @GetMapping("/requests/mine")
    @PreAuthorize("hasRole('CHARITY')")
    public List<RequestResponse> myRequests(Principal principal) {
        return requestService.getMyRequests(principal.getName());
    }

    // PB-12: requests for my donations (donor)
    @GetMapping("/requests/received")
    @PreAuthorize("hasRole('DONOR')")
    public List<RequestResponse> receivedRequests(Principal principal) {
        return requestService.getReceivedRequests(principal.getName());
    }

    // PB-12: approve or reject, body: { "decision": "APPROVED" } or { "decision": "REJECTED" }
    @PatchMapping("/requests/{id}")
    @PreAuthorize("hasRole('DONOR')")
    public RequestResponse decide(@PathVariable Long id, @Valid @RequestBody DecisionDto dto, Principal principal) {
        return requestService.decide(id, dto, principal.getName());
    }
}
