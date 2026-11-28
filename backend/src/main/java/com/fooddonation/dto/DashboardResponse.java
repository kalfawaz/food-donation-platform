package com.fooddonation.dto;

import java.util.Map;

// PB-25: key numbers for the administrator dashboard
public record DashboardResponse(
        long totalUsers,
        Map<String, Long> usersByRole,
        long totalDonations,
        Map<String, Long> donationsByStatus,
        long availableNow,
        long waitingForVolunteer,
        long inDelivery,
        long completedThisMonth,
        long portionsDelivered,
        long activeVolunteers
) {
}
