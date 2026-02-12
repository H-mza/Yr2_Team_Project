package com.teamproject8.backend.controller;

import java.util.List;
import java.util.Optional;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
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
 * API endpoint controller for managing allergens and their relation to menu items.
 * Provides CRUD operations for allergens and endpoints to add/remove allergens from menu items.
 */
@RestController
@RequestMapping
public class AllergenController {

  private final AllergenRepository allergenRepository;
  private final MenuItemRepository menuItemRepository;

  /**
   * Construct the controller with injected dependencies.
   *
   * @param allergenRepository repository for allergens
   * @param menuItemRepository repository for menu items
   */
  public AllergenController(AllergenRepository allergenRepository,
      MenuItemRepository menuItemRepository) {
    this.allergenRepository = allergenRepository;
    this.menuItemRepository = menuItemRepository;
  }

  /**
   * Add a new allergen. ID will be generated automatically.
   *
   * @param allergen the allergen to add
   * @return the saved allergen with generated ID
   */
  @PostMapping("/allergen")
  public ResponseEntity<Allergen> addAllergen(@RequestBody Allergen allergen) {
    allergen.setId(null); // ensure ID is generated
    Allergen saved = allergenRepository.save(allergen);
    return ResponseEntity.ok(saved);
  }

  /**
   * Retrieve all allergens.
   *
   * @return list of all allergens
   */
  @GetMapping("/allergen")
  public ResponseEntity<List<Allergen>> getAllergens() {
    List<Allergen> allergens = (List<Allergen>) allergenRepository.findAll();
    return ResponseEntity.ok(allergens);
  }

  /**
   * Update an existing allergen.
   *
   * @param id the ID of the allergen to update
   * @param allergen the allergen object with updated values
   * @return the updated allergen or 404 if not found
   */
  @PutMapping("/allergen/{id}")
  public ResponseEntity<Allergen> updateAllergen(@PathVariable Long id,
      @RequestBody Allergen allergen) {
    Optional<Allergen> existing = allergenRepository.findById(id);
    if (existing.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    Allergen updated = existing.get();
    updated.setName(allergen.getName());
    allergenRepository.save(updated);
    return ResponseEntity.ok(updated);
  }

  /**
   * Delete an allergen.
   *
   * @param id the ID of the allergen to delete
   * @return 200 OK if deleted, 404 if not found
   */
  @DeleteMapping("/allergen/{id}")
  public ResponseEntity<Void> deleteAllergen(@PathVariable Long id) {
    if (!allergenRepository.existsById(id)) {
      return ResponseEntity.notFound().build();
    }
    allergenRepository.deleteById(id);
    return ResponseEntity.ok().build();
  }

  /**
   * Add an allergen to a menu item.
   *
   * @param menuItemId the ID of the menu item
   * @param allergenId the ID of the allergen
   * @return 200 OK if relation added, 404 if menu item or allergen not found
   */
  @PostMapping("/menu-item/{menuItemId}/allergen/{allergenId}")
  public ResponseEntity<Void> addAllergenToMenuItem(@PathVariable Long menuItemId,
      @PathVariable Long allergenId) {
    Optional<MenuItem> menuItemOpt = menuItemRepository.findById(menuItemId);
    Optional<Allergen> allergenOpt = allergenRepository.findById(allergenId);

    if (menuItemOpt.isEmpty() || allergenOpt.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    MenuItem menuItem = menuItemOpt.get();
    Allergen allergen = allergenOpt.get();

    if (!menuItem.getAllergens().contains(allergen)) {
      menuItem.getAllergens().add(allergen);
      menuItemRepository.save(menuItem);
    }

    return ResponseEntity.ok().build();
  }

  /**
   * Remove an allergen from a menu item.
   *
   * @param menuItemId the ID of the menu item
   * @param allergenId the ID of the allergen
   * @return 200 OK if relation removed, 404 if menu item or allergen not found
   */
  @DeleteMapping("/menu-item/{menuItemId}/allergen/{allergenId}")
  public ResponseEntity<Void> removeAllergenFromMenuItem(@PathVariable Long menuItemId,
      @PathVariable Long allergenId) {
    Optional<MenuItem> menuItemOpt = menuItemRepository.findById(menuItemId);
    Optional<Allergen> allergenOpt = allergenRepository.findById(allergenId);

    if (menuItemOpt.isEmpty() || allergenOpt.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    MenuItem menuItem = menuItemOpt.get();
    Allergen allergen = allergenOpt.get();

    if (menuItem.getAllergens().contains(allergen)) {
      menuItem.getAllergens().remove(allergen);
      menuItemRepository.save(menuItem);
    }

    return ResponseEntity.ok().build();
  }
}
