package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.DietaryRestrictionDto;
import com.teamproject8.backend.mapper.DietaryRestrictionMapper;
import com.teamproject8.backend.service.DietaryRestrictionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for managing dietary restrictions.
 */
@RestController
@RequestMapping("/api/dietary-restriction")
@Validated
public class DietaryRestrictionController {

  private final DietaryRestrictionMapper dietaryRestrictionMapper;
  private final DietaryRestrictionService dietaryRestrictionService;

  /**
   * Construct with dependencies.
   *
   * @param dietaryRestrictionMapper DietaryRestrictionMapper dependency.
   * @param dietaryRestrictionService DietaryRestrictionService dependency.
   */
  public DietaryRestrictionController(
      DietaryRestrictionMapper dietaryRestrictionMapper,
      DietaryRestrictionService dietaryRestrictionService
  ) {
    this.dietaryRestrictionMapper = dietaryRestrictionMapper;
    this.dietaryRestrictionService = dietaryRestrictionService;
  }

  /**
   * Get all dietaryRestrictions.
   *
   * @return List of all dietaryRestrictions.
   */
  @GetMapping
  public ResponseEntity<List<DietaryRestrictionDto>> getAll() {
    return ResponseEntity.ok(
        dietaryRestrictionService.getAll()
            .stream()
            .map(dietaryRestrictionMapper::toDto)
            .toList()
    );
  }

  /**
   * Get a specific dietaryRestriction with provided ID.
   *
   * @param id ID of dietaryRestriction.
   * @return 200 OK with the found dietaryRestriction, or 404 Not Found otherwise.
   */
  @GetMapping("/{id}")
  public ResponseEntity<DietaryRestrictionDto> getDietaryRestrictionById(@PathVariable Long id) {
    return ResponseEntity.ok(dietaryRestrictionMapper.toDto(
        dietaryRestrictionService.get(id)));
  }

  /**
   * Create a new DietaryRestriction.
   *
   * @param dietaryRestriction DietaryRestriction to create.
   * @return 200 OK with the new dietaryRestriction.
   */
  @PostMapping
  public ResponseEntity<DietaryRestrictionDto> create(
      @Valid @RequestBody DietaryRestrictionDto dietaryRestriction) {
    return ResponseEntity.ok(dietaryRestrictionMapper.toDto(
        dietaryRestrictionService.add(
            dietaryRestrictionMapper.toDietaryRestriction(dietaryRestriction))));
  }

  /**
   * Updates an existing dietaryRestriction.
   *
   * @param id              the ID of the dietaryRestriction to update.
   * @param updatedDietaryRestriction the updated dietaryRestriction data.
   * @return 200 OK with the updated dietaryRestriction if found, or 404 Not Found otherwise.
   */
  @PutMapping("/{id}")
  public ResponseEntity<DietaryRestrictionDto> update(
      @PathVariable Long id,
      @Valid @RequestBody DietaryRestrictionDto updatedDietaryRestriction) {
    return ResponseEntity.ok(dietaryRestrictionMapper.toDto(
        dietaryRestrictionService.update(id, updatedDietaryRestriction)));
  }

  /**
   * Deletes an dietaryRestriction by its ID.
   *
   * @param id the ID of the dietaryRestriction to delete
   * @return 204 No Content if deleted, or 404 Not Found if it does not exist
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    dietaryRestrictionService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
