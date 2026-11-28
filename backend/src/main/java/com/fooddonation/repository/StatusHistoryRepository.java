package com.fooddonation.repository;

import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {

    // PB-20: the full history of one donation, oldest first
    List<StatusHistory> findByDonationOrderByChangedAtAscHistoryIdAsc(Donation donation);

    // PB-26: e.g. all COMPLETED and CANCELLED changes, to count them per month
    List<StatusHistory> findByNewStatusIn(Collection<DonationStatus> statuses);
}
