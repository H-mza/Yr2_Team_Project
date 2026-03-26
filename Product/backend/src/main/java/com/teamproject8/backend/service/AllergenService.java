package com.teamproject8.backend.service;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.repository.AllergenRepository;
import java.util.List;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service for querying and performing operations on Allergen entities.
 */
@Service
public class AllergenService {

  private final AllergenRepository allergenRepository;

  /**
   * Construct with dependencies.
   *
   * @param allergenRepository AllergenRepository dependency.
   */
  public AllergenService(
      AllergenRepository allergenRepository
  ) {
    this.allergenRepository = allergenRepository;
  }

  /**
   * Get all Allergens.
   *
   * @return List of Allergens.
   */
  public List<Allergen> getAll() {
    return allergenRepository
        .findAll();
  }

  /**
   * Get an Allergen by ID.
   *
   * @param id The Allergen's ID.
   * @return The Allergen.
   */
  public Allergen get(Long id) {
    return allergenRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Allergen doesn't exist."));
  }

}
