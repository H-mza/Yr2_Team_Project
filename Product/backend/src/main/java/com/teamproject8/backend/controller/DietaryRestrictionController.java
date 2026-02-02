package com.teamproject8.backend.controller;

import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for DietaryRestriction.
 */
@RestController
public class DietaryRestrictionController {

  private DietaryRestrictionRepository dietaryRestrictionRepository;

  /**
   * Construct controller with injected dependency.
   *
   * @param dietaryRestrictionRepository DietaryRestrictionRepository dependency.
   */
  public DietaryRestrictionController(DietaryRestrictionRepository dietaryRestrictionRepository) {
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
  }
}
