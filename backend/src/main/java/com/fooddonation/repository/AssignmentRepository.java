package com.fooddonation.repository;

import com.fooddonation.model.Assignment;
import com.fooddonation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    // PB-16: deliveries assigned to one volunteer, newest first
    List<Assignment> findByVolunteerOrderByAssignedAtDesc(User volunteer);
}
