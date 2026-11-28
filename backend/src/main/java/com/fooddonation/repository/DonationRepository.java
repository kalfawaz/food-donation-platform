package com.fooddonation.repository;

import com.fooddonation.model.Donation;
import com.fooddonation.model.DonationStatus;
import com.fooddonation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByDonorOrderByCreatedAtDesc(User donor);

    // Admin: all donations, or only some statuses (e.g. APPROVED ones waiting for a volunteer)
    List<Donation> findAllByOrderByCreatedAtDesc();
    List<Donation> findByStatusInOrderByCreatedAtDesc(Collection<DonationStatus> statuses);

    // Available donations that have not expired yet, closest expiry first
    List<Donation> findByStatusAndExpiresAtAfterOrderByExpiresAtAsc(DonationStatus status, LocalDateTime now);

    // PB-11: changes AVAILABLE -> REQUESTED in ONE database update, only if it is still available and not expired.
    // Returns 1 if it worked, 0 if another charity was faster (so two charities can never get the same food).
    @Modifying
    @Query("UPDATE Donation d SET d.status = com.fooddonation.model.DonationStatus.REQUESTED " +
           "WHERE d.donationId = :id AND d.status = com.fooddonation.model.DonationStatus.AVAILABLE AND d.expiresAt > :now")
    int markRequestedIfAvailable(@Param("id") Long id, @Param("now") LocalDateTime now);
}
