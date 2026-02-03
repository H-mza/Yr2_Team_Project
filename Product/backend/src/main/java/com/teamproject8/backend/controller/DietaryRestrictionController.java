package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

/**
 * API endpoint controller for DietaryRestriction.
 */
@RestController
@RequestMapping("/dietary-restriction")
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

  /**
   * API endpoint to add dietary restriction.
   *
   * @param dietaryRestriction DietaryRestriction to save
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<DietaryRestriction> create(
      @RequestBody DietaryRestriction dietaryRestriction) {
    return ResponseEntity.ok(dietaryRestrictionRepository.save(dietaryRestriction));
  }

  /**
   * API endpoint to get all dietary restrictions.
   *
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<DietaryRestriction>> getAll() {
    return ResponseEntity.ok(null);
  }
}
