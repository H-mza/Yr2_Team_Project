package com.teamproject8.backend.controller;

import com.teamproject8.backend.repository.AllergenRepository;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for Allergen.
 */
@RestController
public class AllergenController {

  private AllergenRepository allergenRepository;

  /**
   * Construct controller with injected dependency.
   *
   * @param allergenRepository AllergenRepository dependency.
   */
  public AllergenController(AllergenRepository allergenRepository) {
    this.allergenRepository = allergenRepository;
  }
}
