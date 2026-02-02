package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.Allergen;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * CRUD repository for Allergen.
 */
@Repository
public interface AllergenRepository extends CrudRepository<Allergen, Long> {
}
