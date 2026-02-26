package com.teamproject8.backend.controller;

import static java.util.stream.Collectors.toList;

import com.teamproject8.backend.dto.DietaryRestrictionDto;
import com.teamproject8.backend.mapper.DietaryRestrictionMapper;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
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
 * API endpoint controller for DietaryRestriction.
 */
@RestController
@RequestMapping("/dietary-restriction")
public class DietaryRestrictionController {

  private final DietaryRestrictionRepository dietaryRestrictionRepository;

  private final DietaryRestrictionMapper dietaryRestrictionMapper;

  /**
   * Construct controller with injected dependency.
   *
   * @param dietaryRestrictionRepository DietaryRestrictionRepository dependency.
   * @param dietaryRestrictionMapper     DietaryRestrictionMapper dependency.
   */
  public DietaryRestrictionController(
      DietaryRestrictionRepository dietaryRestrictionRepository,
      DietaryRestrictionMapper dietaryRestrictionMapper) {
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
    this.dietaryRestrictionMapper = dietaryRestrictionMapper;
  }

  /**
   * API endpoint to add dietary restriction.
   *
   * @param dietaryRestriction DietaryRestriction to save
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<DietaryRestrictionDto> create(
      @RequestBody DietaryRestriction dietaryRestriction) {
    return ResponseEntity.ok(dietaryRestrictionMapper.toDto(
        dietaryRestrictionRepository.save(dietaryRestriction)));
  }

  /**
   * API endpoint to get all dietary restrictions.
   *
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<DietaryRestrictionDto>> getAll() {
    return ResponseEntity.ok(
        dietaryRestrictionRepository.findAll()
            .stream()
            .map(dietaryRestrictionMapper::toDto)
            .collect(toList())
    );
  }

  /**
   * API endpoint to update dietary restriction.
   *
   * @param id ID of DietaryRestriction to update.
   * @return Response status.
   */
  @PutMapping("/{id}")
  public ResponseEntity<DietaryRestrictionDto> update(
      @PathVariable Long id,
      @RequestBody DietaryRestriction dietaryRestriction) {
    DietaryRestriction existing = dietaryRestrictionRepository.findById(id).orElseThrow();
    existing.setName(dietaryRestriction.getName());
    return ResponseEntity.ok(
        dietaryRestrictionMapper.toDto(dietaryRestrictionRepository.save(existing)));
  }

  /**
   * API endpoint to delete dietary restriction.
   *
   * @param id ID of DietaryRestriction to delete.
   * @return Response status.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    dietaryRestrictionRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
