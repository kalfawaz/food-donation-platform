package com.fooddonation.dto;

// PB-26: one row of the monthly report
public record MonthlyReportRow(
        int month,
        String monthName,
        long created,
        long completed,
        long cancelled,
        long expired,
        long portionsDelivered
) {
}
