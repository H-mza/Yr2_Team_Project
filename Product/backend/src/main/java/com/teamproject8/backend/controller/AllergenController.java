package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.AllergenDto;
import com.teamproject8.backend.mapper.AllergenMapper;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.service.AllergenService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for managing allergens. Provides CRUD operations for allergens.
 */
@RestController
@RequestMapping("/allergen")
public class AllergenController {

  private final AllergenMapper allergenMapper;
  private final AllergenService allergenService;

  /**
   * Construct with dependencies.
   *
   * @param allergenMapper AllergenMapper dependency.
   * @param allergenService AllergenService dependency.
   */
  public AllergenController(
      AllergenMapper allergenMapper,
      AllergenService allergenService
  ) {
    this.allergenMapper = allergenMapper;
    this.allergenService = allergenService;
  }

  /**
   * Get all allergens.
   *
   * @return List of all allergens.
   */
  @GetMapping
  public ResponseEntity<List<AllergenDto>> getAll() {
    return ResponseEntity.ok(
        allergenService.getAll()
            .stream()
            .map(allergenMapper::toDto)
            .toList()
    );
  }

  /**
   * Get a specific allergen with provided ID.
   *
   * @param id ID of allergen.
   * @return 200 OK with the found allergen, or 404 Not Found otherwise.
   */
  @GetMapping("/{id}")
  public ResponseEntity<AllergenDto> getAllergenById(@PathVariable Long id) {
    return ResponseEntity.ok(allergenMapper.toDto(
        allergenService.get(id)));
  }

  /**
   * Create a new Allergen.
   *
   * @param allergen Allergen to create.
   * @return 200 OK with the new allergen.
   */
  @PostMapping
  public ResponseEntity<AllergenDto> create(@RequestBody Allergen allergen) {
    return ResponseEntity.ok(allergenMapper.toDto(
        allergenService.add(allergen)));
  }

  /**
   * Updates an existing allergen.
   *
   * @param id              the ID of the allergen to update.
   * @param updatedAllergen the updated allergen data.
   * @return 200 OK with the updated allergen if found, or 404 Not Found otherwise.
   */
  @PutMapping("/{id}")
  public ResponseEntity<AllergenDto> update(
      @PathVariable Long id,
      @RequestBody AllergenDto updatedAllergen) {
    return ResponseEntity.ok(allergenMapper.toDto(
        allergenService.update(id, updatedAllergen)));
  }

  /**
   * Deletes an allergen by its ID.
   *
   * @param id the ID of the allergen to delete
   * @return 204 No Content if deleted, or 404 Not Found if it does not exist
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    allergenService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
