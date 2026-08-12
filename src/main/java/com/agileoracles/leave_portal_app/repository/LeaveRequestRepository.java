package com.agileoracles.leave_portal_app.repository;

import com.agileoracles.leave_portal_app.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {

    Optional<LeaveRequest> findByOciObjectName(
            String ociObjectName
    );

    Optional<LeaveRequest> findByOciObjectNameAndUserEmail(
            String ociObjectName,
            String userEmail
    );

    List<LeaveRequest> findByUserEmailOrderByCreatedAtDesc(
            String userEmail
    );

    List<LeaveRequest> findByLeaveCategoryIsNull();
}