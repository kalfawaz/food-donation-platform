package com.fooddonation.dto;

import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.Role;
import com.fooddonation.model.StatusHistory;

import java.time.LocalDateTime;

// PB-20: one step in a donation's history
public record HistoryResponse(DonationStatus oldStatus, DonationStatus newStatus,
                              String changedByName, Role changedByRole, LocalDateTime changedAt) {

    public static HistoryResponse from(StatusHistory h) {
        return new HistoryResponse(h.getOldStatus(), h.getNewStatus(),
                h.getChangedBy().getName(), h.getChangedBy().getRole(), h.getChangedAt());
    }
}
