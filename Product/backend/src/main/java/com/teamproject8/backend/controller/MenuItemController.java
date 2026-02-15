package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.repository.AllergenRepository;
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
  private AllergenRepository allergenRepository;

  /**
   * Construct controller with injected dependencies.
   *
   * @param menuItemRepository MenuItemRepository dependency.
   * @param dietaryRestrictionRepository DietaryRestrictionRepository dependency.
   * @param menuCategoryRepository MenuCategoryRepository dependency.
   * @param allergenRepository AllergenRepository dependency.
   */
  public MenuItemController(MenuItemRepository menuItemRepository,
      DietaryRestrictionRepository dietaryRestrictionRepository,
      MenuCategoryRepository menuCategoryRepository, AllergenRepository allergenRepository) {

    this.menuItemRepository = menuItemRepository;
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
    this.menuCategoryRepository = menuCategoryRepository;
    this.allergenRepository = allergenRepository;
  }

  // --- existing endpoints unchanged ---

  /**
   * API endpoint to add an allergen to a menu item.
   *
   * @param menuItemId ID of MenuItem.
   * @param allergenId ID of Allergen.
   * @return Response status.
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
   * API endpoint to remove an allergen from a menu item.
   *
   * @param menuItemId ID of MenuItem.
   * @param allergenId ID of Allergen.
   * @return Response status.
   */
  @DeleteMapping("/{menuItemId}/allergen/{allergenId}")
  public ResponseEntity<MenuItem> removeAllergen(@PathVariable Long menuItemId,
      @PathVariable Long allergenId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();
    Allergen allergen = allergenRepository.findById(allergenId).orElseThrow();
    menuItem.getAllergens().remove(allergen);
    return ResponseEntity.ok(menuItemRepository.save(menuItem));
  }
}
