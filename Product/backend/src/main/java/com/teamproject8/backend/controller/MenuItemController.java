package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.MenuItemDto;
import com.teamproject8.backend.dto.UpdateStockRequest;
import com.teamproject8.backend.mapper.MenuItemMapper;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.service.MenuItemService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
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
import org.springframework.web.multipart.MultipartFile;

/**
 * API endpoint controller for MenuItem.
 */
@RestController
@RequestMapping("/menu-item")
@Validated
public class MenuItemController {

  private final MenuItemMapper menuItemMapper;
  private final MenuItemService menuItemService;

  /**
   * Creates a MenuItemController with required repositories.
   *
   * @param menuItemMapper  Mapper for MenuItem to MenuItemDto mapping.
   * @param menuItemService MenuItemService dependency.
   */
  public MenuItemController(
      MenuItemMapper menuItemMapper,
      MenuItemService menuItemService
  ) {
    this.menuItemMapper = menuItemMapper;
    this.menuItemService = menuItemService;
  }

  /**
   * API endpoint to add a menu item.
   *
   * @param menuItem MenuItem to save.
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<MenuItemDto> create(@RequestBody MenuItemDto menuItem) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.add(menuItemMapper.toMenuItem(menuItem))));
  }

  /**
   * API endpoint to get menu items.
   *
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<MenuItemDto>> getAll() {
    return ResponseEntity.ok(
        menuItemService.getAll()
            .stream()
            .map(menuItemMapper::toDto)
            .toList()
    );
  }

  /**
   * API endpoint to get a specific MenuItem by ID.
   *
   * @param id the ID of the MenuItem.
   * @return a response entity containing the MenuItem.
   */
  @GetMapping("/{id}")
  public ResponseEntity<MenuItemDto> get(@PathVariable Long id) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.get(id)));
  }

  /**
   * API endpoint to return the guide price for a specified MenuItem.
   *
   * @param id the id of the specified MenuItem.
   * @return a response entity containing the price of the MenuItem.
   */
  @GetMapping("/{id}/recommended-price")
  public ResponseEntity<Long> getRecommendedPrice(@PathVariable Long id) {
    return ResponseEntity.ok(menuItemService.getRecommendedPrice(id));
  }

  /**
   * Updates an existing MenuItem with new details.
   *
   * @param id       The ID of the MenuItem to update
   * @param menuItem the MenuItem containing updated values
   * @return the updated MenuItem
   */
  @PutMapping("/{id}")
  public ResponseEntity<MenuItemDto> update(
      @PathVariable Long id,
      @Valid @RequestBody MenuItemDto menuItem
  ) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.update(id, menuItem)));
  }

  /**
   * Updates the stock quantity of an existing MenuItem.
   *
   * @param id      the ID of the MenuItem to update
   * @param request the update stock request
   * @return the updated MenuItem
   */
  @PatchMapping("/{id}/stock")
  public ResponseEntity<MenuItemDto> updateStock(
      @PathVariable Long id,
      @Valid @RequestBody UpdateStockRequest request
  ) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.updateStock(id, request.stock())));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    menuItemService.delete(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Assigns a MenuCategory to a MenuItem.
   *
   * @param menuItemId     the ID of the MenuItem
   * @param menuCategoryId the ID of the MenuCategory to assign
   * @return the updated MenuItem
   */
  @PostMapping("/{menuItemId}/menu-category/{menuCategoryId}")
  public ResponseEntity<MenuItemDto> addMenuCategory(
      @PathVariable Long menuItemId,
      @PathVariable Long menuCategoryId
  ) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.addMenuCategory(menuItemId, menuCategoryId)));
  }

  /**
   * Removes a MenuCategory from a MenuItem.
   *
   * @param id the ID of the MenuItem
   * @return the updated MenuItem
   */
  @DeleteMapping("/{id}/menu-category")
  public ResponseEntity<MenuItemDto> removeMenuCategory(
      @PathVariable Long id
  ) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.removeMenuCategory(id)));
  }

  /**
   * Adds an Allergen to a MenuItem.
   *
   * @param menuItemId the ID of the MenuItem
   * @param allergenId the ID of the Allergen to add
   * @return the updated MenuItem
   */
  @PostMapping("/{menuItemId}/allergen/{allergenId}")
  public ResponseEntity<MenuItemDto> addAllergen(
      @PathVariable Long menuItemId,
      @PathVariable Long allergenId
  ) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.addAllergen(menuItemId, allergenId)));
  }

  /**
   * Removes an Allergen from a MenuItem.
   *
   * @param menuItemId the ID of the MenuItem.
   * @param allergenId the ID of the Allergen to remove.
   * @return the updated MenuItem.
   * @throws RuntimeException if the allergen is not associated with the MenuItem.
   */
  @DeleteMapping("/{menuItemId}/allergen/{allergenId}")
  public ResponseEntity<MenuItemDto> removeAllergen(
      @PathVariable Long menuItemId,
      @PathVariable Long allergenId
  ) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.removeAllergen(menuItemId, allergenId)));
  }

  /**
   * Adds a DietaryRestriction to a MenuItem.
   *
   * @param menuItemId           the ID of the MenuItem.
   * @param dietaryRestrictionId the ID of the DietaryRestriction to add.
   * @return the updated MenuItem.
   */
  @PostMapping("/{menuItemId}/dietary-restriction/{dietaryRestrictionId}")
  public ResponseEntity<MenuItemDto> addDietaryRestriction(
      @PathVariable Long menuItemId,
      @PathVariable Long dietaryRestrictionId
  ) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.addDietaryRestriction(menuItemId, dietaryRestrictionId)));
  }

  /**
   * Removes a DietaryRestriction from a MenuItem.
   *
   * @param menuItemId           the ID of the MenuItem.
   * @param dietaryRestrictionId the ID of the DietaryRestriction to remove.
   * @return the updated MenuItem.
   */
  @DeleteMapping("/{menuItemId}/dietary-restriction/{dietaryRestrictionId}")
  public ResponseEntity<MenuItemDto> removeDietaryRestriction(
      @PathVariable Long menuItemId,
      @PathVariable Long dietaryRestrictionId
  ) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.removeDietaryRestriction(menuItemId, dietaryRestrictionId)));
  }

  /**
   * Uploads an image for a MenuItem and updates its image URL.
   *
   * @param id   the ID of the MenuItem
   * @param file the image file to upload
   * @return the updated MenuItem with the new image URL
   * @throws RuntimeException if the upload fails or MenuItem not found
   */
  @PostMapping("/{id}/image")
  public ResponseEntity<MenuItemDto> uploadImage(
      @PathVariable Long id,
      @RequestParam("image") MultipartFile file) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemService.uploadImage(id, file)));
  }
}
