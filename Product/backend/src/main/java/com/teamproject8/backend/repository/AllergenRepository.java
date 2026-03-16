package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.Allergen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * JPA repository for Allergen.
 */
@Repository
public interface AllergenRepository
    extends JpaRepository<Allergen, Long>, JpaSpecificationExecutor<Allergen> {
  Optional<Allergen> findByName(String name);
}
