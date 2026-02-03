package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.Allergen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for Allergen.
 */
@Repository
public interface AllergenRepository
    extends JpaRepository<Allergen, Long>, JpaSpecificationExecutor<Allergen> {
}
