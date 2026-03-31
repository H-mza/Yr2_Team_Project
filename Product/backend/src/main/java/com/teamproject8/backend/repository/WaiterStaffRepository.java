package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.WaiterStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for WaiterStaff.
 */
@Repository
public interface WaiterStaffRepository extends JpaRepository<WaiterStaff, Long> {
}
