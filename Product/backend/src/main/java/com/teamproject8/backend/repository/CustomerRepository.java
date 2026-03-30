package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for Customer entities.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
