package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.MenuItemDto;
import com.teamproject8.backend.mapper.MenuItemMapper;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
import org.springframework.web.multipart.MultipartFile;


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

  private final MenuItemMapper menuItemMapper;

  /**
   * Creates a MenuItemController with required repositories.
   *
   * @param menuItemRepository           The repository used to manage MenuItem entities.
   * @param dietaryRestrictionRepository The repository used to manage DietaryRestriction entities.
   * @param menuCategoryRepository       The repository used to manage MenuCategory entities.
   * @param allergenRepository           The repository used to manage Allergen entities.
   * @param menuItemMapper               Mapper for MenuItem to MenuItemDto mapping.
   */
  public MenuItemController(
      MenuItemRepository menuItemRepository,
      DietaryRestrictionRepository dietaryRestrictionRepository,
      MenuCategoryRepository menuCategoryRepository,
      AllergenRepository allergenRepository,
      MenuItemMapper menuItemMapper) {
    this.menuItemRepository = menuItemRepository;
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
    this.menuCategoryRepository = menuCategoryRepository;
    this.allergenRepository = allergenRepository;
    this.menuItemMapper = menuItemMapper;
  }

  /**
   * API endpoint to add a menu item.
   *
   * @param menuItem MenuItem to save.
   * @return Response status.
   */
  @PostMapping
  public ResponseEntity<MenuItemDto> create(@RequestBody MenuItem menuItem) {
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(menuItem)));
  }

  /**
   * API endpoint to get menu items.
   *
   * @return Response status.
   */
  @GetMapping
  public ResponseEntity<List<MenuItemDto>> getAll(@RequestParam Map<String, String> params) {
    return ResponseEntity.ok(
        menuItemRepository.findAll()
            .stream()
            .map(menuItemMapper::toDto)
            .toList()
    );
  }

  /**
   * API endpoint to return the guide price for a specified MenuItem.
   *
   * @param id the id of the specified MenuItem.
   * @return a response entity containing the price of the MenuItem.
   */
  @GetMapping("/{id}/recommended-price")
  public ResponseEntity<Long> getRecommendedPrice(@PathVariable Long id) {
    Optional<MenuItem> item = menuItemRepository.findById(id);
    if (item.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    Long rec = item.get().getRecommendedPrice();
    if (rec == null) {
      return ResponseEntity.badRequest().build();
    }
    return ResponseEntity.ok(rec);
  }

  /**
   * Updates an existing MenuItem with new details.
   *
   * @param id       the ID of the MenuItem to update
   * @param menuItem the MenuItem containing updated values
   * @return the updated MenuItem
   */
  @PutMapping("/{id}")
  public ResponseEntity<MenuItemDto> update(
      @PathVariable Long id,
      @RequestBody MenuItem menuItem
  ) {
    MenuItem existing = menuItemRepository.findById(id).orElseThrow();
    existing.setName(menuItem.getName());
    existing.setDescription(menuItem.getDescription());
    existing.setPrice(menuItem.getPrice());
    existing.setCalories(menuItem.getCalories());
    existing.setStock(menuItem.getStock());
    if (menuItem.getCostToCreate() != null) {
      existing.setCostToCreate(menuItem.getCostToCreate());
    }
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(existing)));
  }

  /**
   * Updates the stock quantity of an existing MenuItem.
   *
   * @param id     the ID of the MenuItem to update
   * @param params a map containing the new stock value
   * @return the updated MenuItem
   */
  @PatchMapping("/{id}/stock")
  public ResponseEntity<MenuItemDto> updateStock(
      @PathVariable Long id,
      @RequestBody Map<String, Long> params) {
    MenuItem menuItem = menuItemRepository
        .findById(id)
        .orElseThrow();
    menuItem.setStock(params.get("stock"));
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(menuItem)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    menuItemRepository.deleteById(id);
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
      @PathVariable Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow();
    MenuCategory menuCategory = menuCategoryRepository
        .findById(menuCategoryId)
        .orElseThrow();
    menuItem.setMenuCategory(menuCategory);
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(menuItem)));
  }

  /**
   * Assigns a MenuCategory to a MenuItem.
   *
   * @param menuItemId     the ID of the MenuItem
   * @param menuCategoryId the ID of the MenuCategory to assign
   * @return the updated MenuItem
   */
  @DeleteMapping("/{menuItemId}/menu-category/{menuCategoryId}")
  public ResponseEntity<MenuItemDto> removeMenuCategory(
      @PathVariable Long menuItemId,
      @PathVariable Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow();
    menuItem.setMenuCategory(null);
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(menuItem)));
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
      @PathVariable Long allergenId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow();
    Allergen allergen = allergenRepository
        .findById(allergenId)
        .orElseThrow();
    if (!menuItem.getAllergens().contains(allergen)) {
      menuItem.getAllergens().add(allergen);
    }
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(menuItem)));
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
      @PathVariable Long allergenId) {
    MenuItem menuItem = menuItemRepository.findById(menuItemId)
        .orElseThrow(() -> new RuntimeException("MenuItem not found"));

    Allergen allergen = allergenRepository.findById(allergenId)
        .orElseThrow(() -> new RuntimeException("Allergen not found"));

    if (!menuItem.getAllergens().contains(allergen)) {
      throw new RuntimeException("Allergen not found for this menu item");
    }

    menuItem.getAllergens().remove(allergen);
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(menuItem)));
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
      @PathVariable Long dietaryRestrictionId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow();
    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository
        .findById(dietaryRestrictionId)
        .orElseThrow();
    if (!menuItem.getDietaryRestrictions().contains(dietaryRestriction)) {
      menuItem.getDietaryRestrictions().add(dietaryRestriction);
    }
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(menuItem)));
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
      @PathVariable Long dietaryRestrictionId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow();
    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository
        .findById(dietaryRestrictionId)
        .orElseThrow();
    menuItem.getDietaryRestrictions().remove(dietaryRestriction);
    return ResponseEntity.ok(menuItemMapper.toDto(
        menuItemRepository.save(menuItem)));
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

    try {

      MenuItem menuItem = menuItemRepository.findById(id).orElseThrow();

      String uploadDir = "/images/menu-item/";
      File directory = new File(uploadDir);
      if (!directory.exists()) {
        directory.mkdirs();
      }

      String filePath = file.getOriginalFilename();
      File destination = new File(filePath);
      file.transferTo(destination);

      menuItem.setImageUrl(uploadDir + file.getOriginalFilename());

      return ResponseEntity.ok(
          menuItemMapper.toDto(menuItemRepository.save(menuItem)));

    } catch (IOException e) {
      throw new RuntimeException("Image upload failed");
    }
  }
}
