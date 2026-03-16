package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.DietaryRestriction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * JPA repository for DietaryRestriction.
 */
@Repository
public interface DietaryRestrictionRepository
    extends JpaRepository<DietaryRestriction, Long>, JpaSpecificationExecutor<DietaryRestriction> {
  Optional<DietaryRestriction> findByName(String name);
}
