package com.nkduy.restaurant_application.user.repository;

import com.nkduy.restaurant_application.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
//    Page<User> findByRole(String role, Pageable pageable);
//
//    Page<User> findByRoleAndStatus(String role, String status, Pageable pageable);


}
