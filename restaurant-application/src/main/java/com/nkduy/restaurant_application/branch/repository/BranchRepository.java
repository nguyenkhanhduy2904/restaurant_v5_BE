package com.nkduy.restaurant_application.branch.repository;

import com.nkduy.restaurant_application.branch.entity.Branch;
import com.nkduy.restaurant_application.branch.entity.BranchStatus;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface BranchRepository extends JpaRepository<Branch, String> {
//    List<String> findAllByStatus(BranchStatus voucherStatus);
    Page<Branch> findAllByStatus(BranchStatus status, Pageable pageable);

    // name search: part of the name, ignoring case
    Page<Branch> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Branch> findByStatusAndNameContainingIgnoreCase(BranchStatus status, String name, Pageable pageable);

    // BranchRepository
    // The @Param name must match the :status placeholder in the query,
    // otherwise the call fails at runtime with "No argument for named parameter".
    @Query("select b.id from Branch b where b.status = :status")
    List<String> findIdsByStatus(@Param("status") BranchStatus status);

    @Query("""
    SELECT o.branch
    FROM Order o
    WHERE o.status = :status
      AND o.createdAt >= :from
      AND o.createdAt < :to
    GROUP BY o.branch
    ORDER BY SUM(o.finalPrice) DESC
""")
    List<Branch> findBestPerformingBranch(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("status") OrderStatus status,
            Pageable pageable
    );
}

