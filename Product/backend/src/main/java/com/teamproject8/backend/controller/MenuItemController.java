package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for MenuItem.
 */
@RestController
@RequestMapping("/menu-item")
public class MenuItemController {

  private final MenuItemRepository menuItemRepository;
  private final DietaryRestrictionRepository dietaryRestrictionRepository;
  private final MenuCategoryRepository menuCategoryRepository;
  private final AllergenRepository allergenRepository;

  public MenuItemController(MenuItemRepository menuItemRepository,
      DietaryRestrictionRepository dietaryRestrictionRepository,
      MenuCategoryRepository menuCategoryRepository, AllergenRepository allergenRepository) {
    this.menuItemRepository = menuItemRepository;
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
    this.menuCategoryRepository = menuCategoryRepository;
    this.allergenRepository = allergenRepository;
  }

  // --- CRUD endpoints for MenuItem ---
  @PostMapping
  public ResponseEntity<MenuItem> create(@RequestBody MenuItem menuItem) {
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  @GetMapping
  public ResponseEntity<List<MenuItem>> getAll(@RequestParam Map<String, String> params) {
    return ResponseEntity.ok((List<MenuItem>) menuItemRepository.findAll());
  }

  @PutMapping("/{id}")
  public ResponseEntity<MenuItem> update(@PathVariable Long id, @RequestBody MenuItem menuItem) {
    MenuItem existing = menuItemRepository.findById(id).orElseThrow();
    existing.setName(menuItem.getName());
    existing.setDescription(menuItem.getDescription());
    existing.setPrice(menuItem.getPrice());
    existing.setCalories(menuItem.getCalories());
    existing.setStock(menuItem.getStock());
    return ResponseEntity.ok(menuItemRepository.save(existing));
  }

  @PatchMapping("/{id}/stock")
  public ResponseEntity<MenuItem> updateStock(@PathVariable Long id,
      @RequestBody Map<String, Long> params) {
    MenuItem item = menuItemRepository.findById(id).orElseThrow();
    item.setStock(params.get("stock"));
    return ResponseEntity.ok(menuItemRepository.save(item));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    menuItemRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }

  // --- Menu Category ---
  @PostMapping("/{menuItemId}/menu-category/{menuCategoryId}")
  public ResponseEntity<MenuItem> addMenuCategory(@PathVariable Long menuItemId,
      @PathVariable Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    MenuCategory menuCategory = menuCategoryRepository.findById(menuCategoryId).orElseThrow();
    menuItem.setMenuCategory(menuCategory);
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  @DeleteMapping("/{menuItemId}/menu-category/{menuCategoryId}")
  public ResponseEntity<MenuItem> removeMenuCategory(@PathVariable Long menuItemId,
      @PathVariable Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    menuItem.setMenuCategory(null);
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  // --- Allergens ---
  @PostMapping("/{menuItemId}/allergen/{allergenId}")
  public ResponseEntity<MenuItem> addAllergen(@PathVariable Long menuItemId,
      @PathVariable Long allergenId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    Allergen allergen = allergenRepository.findById(allergenId).orElseThrow();
    if (!menuItem.getAllergens().contains(allergen)) {
      menuItem.getAllergens().add(allergen);
    }
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  @DeleteMapping("/{menuItemId}/allergen/{allergenId}")
  public ResponseEntity<MenuItem> removeAllergen(@PathVariable Long menuItemId,
      @PathVariable Long allergenId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    Allergen allergen = allergenRepository.findById(allergenId).orElseThrow();
    menuItem.getAllergens().remove(allergen);
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  // --- Dietary Restrictions ---
  @PostMapping("/{menuItemId}/dietary-restriction/{dietaryRestrictionId}")
  public ResponseEntity<MenuItem> addDietaryRestriction(@PathVariable Long menuItemId,
      @PathVariable Long dietaryRestrictionId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    DietaryRestriction dietaryRestriction =
        dietaryRestrictionRepository.findById(dietaryRestrictionId).orElseThrow();
    if (!menuItem.getDietaryRestrictions().contains(dietaryRestriction)) {
      menuItem.getDietaryRestrictions().add(dietaryRestriction);
    }
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  @DeleteMapping("/{menuItemId}/dietary-restriction/{dietaryRestrictionId}")
  public ResponseEntity<MenuItem> removeDietaryRestriction(@PathVariable Long menuItemId,
      @PathVariable Long dietaryRestrictionId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    DietaryRestriction dietaryRestriction =
        dietaryRestrictionRepository.findById(dietaryRestrictionId).orElseThrow();
    menuItem.getDietaryRestrictions().remove(dietaryRestriction);
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
    }
}
