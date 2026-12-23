package com.nkduy.restaurant_application.user.repository;

import com.nkduy.restaurant_application.user.entity.StaffBranch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StaffBranchRepository extends JpaRepository<StaffBranch, String> {
    Page<StaffBranch> findByStatus(String status, Pageable pageable);
    Optional<StaffBranch> findByStaffId(String staffId);

    @Query("""
    SELECT s
    FROM StaffBranch s
    WHERE (:status IS NULL OR s.status = :status)
      AND (:branchId IS NULL OR s.branch.id = :branchId)
      AND (:name IS NULL OR LOWER(s.staff.displayName) LIKE LOWER(CONCAT('%', :name, '%')))
""")
    Page<StaffBranch> search(@Param("status") String status,
                             @Param("branchId") String branchId,
                             @Param("name") String name,
                             Pageable pageable);
}
