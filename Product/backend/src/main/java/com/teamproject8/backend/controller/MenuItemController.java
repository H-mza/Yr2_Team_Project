package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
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

  private MenuItemRepository menuItemRepository;
  private DietaryRestrictionRepository dietaryRestrictionRepository;
  private MenuCategoryRepository menuCategoryRepository;
  
  /**
   * Construct controller with injected dependencies.
   *
   * @param menuItemRepository MenuItemRepository dependency.
   * @param dietaryRestrictionRepository DietaryRestrictionRepository dependency.
   * @param menuCategoryRepository MenuCategoryRepository dependency.
   */
  public MenuItemController(MenuItemRepository menuItemRepository,
      DietaryRestrictionRepository dietaryRestrictionRepository,
      MenuCategoryRepository menuCategoryRepository) {

    this.menuItemRepository = menuItemRepository;
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
    this.menuCategoryRepository = menuCategoryRepository;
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

  /**
   * API endpoint to get items in menu.
   *
   * @param params Filter options.
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<MenuItem>> getAll(@RequestParam Map<String, String> params) {
    return ResponseEntity.ok((List<MenuItem>) menuItemRepository.findAll());
  }

  /**
   * API endpoint to update item in menu.
   *
   * @param id ID of MenuItem to update.
   * @return Response status.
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
   * API endpoint to update item stock.
   *
   * @param id     ID of MenuItem to update stock for.
   * @param params New menu item stock.
   * @return Response status.
   */
  @PatchMapping("/{id}/stock")
  public ResponseEntity<MenuItem> updateStock(@PathVariable Long id,
      @RequestBody Map<String, Long> params) {
    MenuItem item = menuItemRepository.findById(id).orElseThrow();
    item.setStock(params.get("stock"));
    return ResponseEntity.ok(menuItemRepository.save(item));
  }

  /**
   * API endpoint to assign a menu category to a menu item.
   *
   * @param menuItemId ID of MenuItem.
   * @param menuCategoryId ID of MenuCategory.
   * @return Response status.
   */
  @PostMapping("/{menuItemId}/menu-category/{menuCategoryId}")
  public ResponseEntity<MenuItem> addMenuCategory(
      @PathVariable Long menuItemId,
      @PathVariable Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    MenuCategory menuCategory =
        menuCategoryRepository.findById(menuCategoryId).orElseThrow();
    menuItem.setMenuCategory(menuCategory);
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }

  /**
   * API endpoint to remove a menu category from a menu item.
   *
   * @param menuItemId ID of MenuItem.
   * @param menuCategoryId ID of MenuCategory.
   * @return Response status.
   */
  @DeleteMapping("/{menuItemId}/menu-category/{menuCategoryId}")
  public ResponseEntity<Void> removeMenuCategory(@PathVariable Long menuItemId,
      @PathVariable Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    menuItem.setMenuCategory(null);
    menuItemRepository.save(menuItem);
    return ResponseEntity.noContent().build();
  }

  /**
   * API endpoint to delete item from menu.
   *
   * @param id ID of MenuItem to delete.
   * @return Response status.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    menuItemRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * API endpoint to add dietary restriction to menu item.
   *
   * @param menuItemId           ID of MenuItem.
   * @param dietaryRestrictionId ID of DietaryRestriction.
   * @return Response status.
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
   * API endpoint to delete dietary restriction from menu item.
   *
   * @param menuItemId           ID of MenuItem.
   * @param dietaryRestrictionId ID of DietaryRestriction.
   * @return Response status.
   */
  @DeleteMapping("/{menuItemId}/dietary-restriction/{dietaryRestrictionId}")
  public ResponseEntity<MenuItem> deleteDietaryRestriction(@PathVariable Long menuItemId,
      @PathVariable Long dietaryRestrictionId) {

    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    DietaryRestriction dietaryRestriction =
        dietaryRestrictionRepository.findById(dietaryRestrictionId).orElseThrow();

    menuItem.getDietaryRestrictions().remove(dietaryRestriction);

    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }
}
