package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.AllergenDto;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.repository.AllergenRepository;
import java.util.ArrayList;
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
   * Add new Allergen.
   *
   * @param allergen Allergen to add.
   * @return Saved Allergen.
   */
  public Allergen add(Allergen allergen) {
    if (allergen.getMenuItems() == null) {
      allergen.setMenuItems(new ArrayList<>());
    }
    return allergenRepository.save(allergen);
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

  /**
   * Update an Allergen's attributes.
   *
   * @param id The Allergen's ID.
   * @param updatedAllergen The AllergenDto containing the updated attributes.
   * @return The updated ALlergen.
   */
  public Allergen update(Long id, AllergenDto updatedAllergen) {
    Allergen allergen = allergenRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Allergen doesn't exist."));
    allergen.setName(updatedAllergen.name());
    return allergenRepository.save(allergen);
  }

  /**
   * Delete an Allergen.
   *
   * @param id The Allergen's ID.
   */
  public void delete(Long id) {
    allergenRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Allergen doesn't exist."));
    allergenRepository.deleteById(id);
  }
}
