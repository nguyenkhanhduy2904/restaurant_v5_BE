package com.nkduy.restaurant_application.complaint.repository;

import com.nkduy.restaurant_application.complaint.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, String> {
}
