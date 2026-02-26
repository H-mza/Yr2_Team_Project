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

  /**
   * Creates a MenuItemController with required repositories.
   *
   * @param menuItemRepository the repository used to manage MenuItem entities
   * @param dietaryRestrictionRepository the repository used to manage DietaryRestriction entities
   * @param menuCategoryRepository the repository used to manage MenuCategory entities
   * @param allergenRepository the repository used to manage Allergen entities
   */
  public MenuItemController(MenuItemRepository menuItemRepository,
      DietaryRestrictionRepository dietaryRestrictionRepository,
      MenuCategoryRepository menuCategoryRepository, AllergenRepository allergenRepository) {
    this.menuItemRepository = menuItemRepository;
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
    this.menuCategoryRepository = menuCategoryRepository;
    this.allergenRepository = allergenRepository;
  }

  /**
   * API endpoint to add item to menu.
   *
   * @param menuItem MenuItem to save
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<MenuItem> create(@RequestBody MenuItem menuItem) {
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  @GetMapping
  public ResponseEntity<List<MenuItem>> getAll(@RequestParam Map<String, String> params) {
    return ResponseEntity.ok((List<MenuItem>) menuItemRepository.findAll());
  }

  /**
   * Updates an existing MenuItem with new details.
   *
   * @param id the ID of the MenuItem to update
   * @param menuItem the MenuItem containing updated values
   * @return the updated MenuItem
   */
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

  /**
   * Updates the stock quantity of an existing MenuItem.
   *
   * @param id the ID of the MenuItem to update
   * @param params a map containing the new stock value
   * @return the updated MenuItem
   */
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

  /**
   * Assigns a MenuCategory to a MenuItem.
   *
   * @param menuItemId the ID of the MenuItem
   * @param menuCategoryId the ID of the MenuCategory to assign
   * @return the updated MenuItem
   */
  @PostMapping("/{menuItemId}/menu-category/{menuCategoryId}")
  public ResponseEntity<MenuItem> addMenuCategory(@PathVariable Long menuItemId,
      @PathVariable Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    MenuCategory menuCategory = menuCategoryRepository.findById(menuCategoryId).orElseThrow();
    menuItem.setMenuCategory(menuCategory);
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  /**
   * Assigns a MenuCategory to a MenuItem.
   *
   * @param menuItemId the ID of the MenuItem
   * @param menuCategoryId the ID of the MenuCategory to assign
   * @return the updated MenuItem
   */
  @DeleteMapping("/{menuItemId}/menu-category/{menuCategoryId}")
  public ResponseEntity<MenuItem> removeMenuCategory(@PathVariable Long menuItemId,
      @PathVariable Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    menuItem.setMenuCategory(null);
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  /**
   * Adds an Allergen to a MenuItem.
   *
   * @param menuItemId the ID of the MenuItem
   * @param allergenId the ID of the Allergen to add
   * @return the updated MenuItem
   */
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

  /**
   * Removes an Allergen from a MenuItem.
   *
   * @param menuItemId the ID of the MenuItem
   * @param allergenId the ID of the Allergen to remove
   * @return the updated MenuItem
   * @throws RuntimeException if the allergen is not associated with the MenuItem
   */
  @DeleteMapping("/{menuItemId}/allergen/{allergenId}")
  public ResponseEntity<MenuItem> removeAllergen(@PathVariable Long menuItemId,
      @PathVariable Long allergenId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId)
        .orElseThrow(() -> new RuntimeException("MenuItem not found"));

    Allergen allergen = allergenRepository.findById(allergenId)
        .orElseThrow(() -> new RuntimeException("Allergen not found"));

    if (!menuItem.getAllergens().contains(allergen)) {
      throw new RuntimeException("Allergen not found for this menu item");
    }

    menuItem.getAllergens().remove(allergen);
    menuItem = menuItemRepository.save(menuItem);
    return ResponseEntity.ok(menuItem);
  }

  /**
   * Adds a DietaryRestriction to a MenuItem.
   *
   * @param menuItemId the ID of the MenuItem
   * @param dietaryRestrictionId the ID of the DietaryRestriction to add
   * @return the updated MenuItem
   */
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

  /**
   * Removes a DietaryRestriction from a MenuItem.
   *
   * @param menuItemId the ID of the MenuItem
   * @param dietaryRestrictionId the ID of the DietaryRestriction to remove
   * @return the updated MenuItem
   */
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
