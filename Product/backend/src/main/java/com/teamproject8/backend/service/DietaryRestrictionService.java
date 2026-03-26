package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.DietaryRestrictionDto;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service for querying and performing operations on DietaryRestriction entities.
 */
@Service
public class DietaryRestrictionService {

  private final DietaryRestrictionRepository dietaryRestrictionRepository;

  /**
   * Construct with dependencies.
   *
   * @param dietaryRestrictionRepository DietaryRestrictionRepository dependency.
   */
  public DietaryRestrictionService(
      DietaryRestrictionRepository dietaryRestrictionRepository
  ) {
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
  }

  /**
   * Add new DietaryRestriction.
   *
   * @param dietaryRestriction DietaryRestriction to add.
   * @return Saved DietaryRestriction.
   */
  public DietaryRestriction add(DietaryRestriction dietaryRestriction) {
    if (dietaryRestriction.getMenuItems() == null) {
      dietaryRestriction.setMenuItems(new ArrayList<>());
    }
    return dietaryRestrictionRepository.save(dietaryRestriction);
  }

  /**
   * Get all DietaryRestrictions.
   *
   * @return List of DietaryRestrictions.
   */
  public List<DietaryRestriction> getAll() {
    return dietaryRestrictionRepository
        .findAll();
  }

  /**
   * Get an DietaryRestriction by ID.
   *
   * @param id The DietaryRestriction's ID.
   * @return The DietaryRestriction.
   */
  public DietaryRestriction get(Long id) {
    return dietaryRestrictionRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("DietaryRestriction doesn't exist."));
  }

  /**
   * Update an DietaryRestriction's attributes.
   *
   * @param id The DietaryRestriction's ID.
   * @param updatedDietaryRestriction The DietaryRestrictionDto containing the updated attributes.
   * @return The updated DietaryRestriction.
   */
  public DietaryRestriction update(Long id, DietaryRestrictionDto updatedDietaryRestriction) {
    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("DietaryRestriction doesn't exist."));
    dietaryRestriction.setName(updatedDietaryRestriction.name());
    return dietaryRestrictionRepository.save(dietaryRestriction);
  }

  /**
   * Delete an DietaryRestriction.
   *
   * @param id The DietaryRestriction's ID.
   */
  public void delete(Long id) {
    dietaryRestrictionRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("DietaryRestriction doesn't exist."));
    dietaryRestrictionRepository.deleteById(id);
  }
}
