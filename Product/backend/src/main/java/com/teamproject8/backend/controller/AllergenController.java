package com.teamproject8.backend.controller;

import static java.util.stream.Collectors.toList;

import com.teamproject8.backend.dto.AllergenDto;
import com.teamproject8.backend.mapper.AllergenMapper;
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

  private final AllergenMapper allergenMapper;

  public AllergenController(
      AllergenRepository allergenRepository, AllergenMapper allergenMapper) {
    this.allergenRepository = allergenRepository;
    this.allergenMapper = allergenMapper;
  }

  /**
   * Get all allergens.
   *
   * @return List of all allergens.
   */
  @GetMapping
  public ResponseEntity<List<AllergenDto>> getAll() {
    return ResponseEntity.ok(
        allergenRepository.findAll()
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
    return allergenRepository.findById(id)
        .map(allergenMapper::toDto)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * Create a new Allergen.
   *
   * @param allergen Allergen to create.
   * @return 200 OK with the new allergen.
   */
  @PostMapping
  public ResponseEntity<AllergenDto> create(@RequestBody Allergen allergen) {
    return ResponseEntity.ok(allergenMapper.toDto(allergenRepository.save(allergen)));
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
      @RequestBody Allergen updatedAllergen) {
    Optional<Allergen> existing = allergenRepository.findById(id);
    if (existing.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    Allergen allergen = existing.get();
    allergen.setName(updatedAllergen.getName());
    return ResponseEntity.ok(allergenMapper.toDto(allergenRepository.save(allergen)));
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
