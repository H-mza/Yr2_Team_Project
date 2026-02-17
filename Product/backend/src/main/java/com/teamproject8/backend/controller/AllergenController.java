package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.repository.AllergenRepository;
import java.util.List;
import java.util.Optional;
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

  private final AllergenRepository allergenRepository;

  public AllergenController(AllergenRepository allergenRepository) {
    this.allergenRepository = allergenRepository;
  }

  @GetMapping
  public List<Allergen> getAll() {
    return allergenRepository.findAll();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Allergen> getAllergenById(@PathVariable Long id) {
    return allergenRepository.findById(id).map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<Allergen> createAllergen(@RequestBody Allergen allergen) {
    return ResponseEntity.ok(allergenRepository.save(allergen));
  }

  /**
   * Updates an existing allergen.
   *
   * @param id the ID of the allergen to update
   * @param updatedAllergen the updated allergen data
   * @return 200 OK with the updated allergen if found, or 404 Not Found otherwise
   */
  @PutMapping("/{id}")
  public ResponseEntity<Allergen> update(@PathVariable Long id,
      @RequestBody Allergen updatedAllergen) {

    Optional<Allergen> existing = allergenRepository.findById(id);
    if (existing.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    Allergen allergen = existing.get();
    allergen.setName(updatedAllergen.getName());
    return ResponseEntity.ok(allergenRepository.save(allergen));
  }

  /**
   * Deletes an allergen by its ID.
   *
   * @param id the ID of the allergen to delete
   * @return 204 No Content if deleted, or 404 Not Found if it does not exist
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    if (!allergenRepository.existsById(id)) {
      return ResponseEntity.notFound().build();
    }
    allergenRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
