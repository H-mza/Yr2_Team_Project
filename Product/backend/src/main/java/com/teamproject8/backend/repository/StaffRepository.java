package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for {@link Staff} (all staff subtypes).
 */
@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {
}
