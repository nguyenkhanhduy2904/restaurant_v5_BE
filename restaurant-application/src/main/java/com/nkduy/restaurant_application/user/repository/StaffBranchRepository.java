package com.nkduy.restaurant_application.user.repository;

import com.nkduy.restaurant_application.user.entity.StaffBranch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StaffBranchRepository extends JpaRepository<StaffBranch, String> {
    Page<StaffBranch> findByStatus(String status, Pageable pageable);
    Optional<StaffBranch> findByStaffId(String staffId);
}
