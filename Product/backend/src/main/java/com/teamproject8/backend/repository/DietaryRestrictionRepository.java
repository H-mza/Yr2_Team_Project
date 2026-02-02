package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.DietaryRestriction;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * CRUD repository for DietaryRestriction.
 */
@Repository
public interface DietaryRestrictionRepository extends CrudRepository<DietaryRestriction, Long> {
}
