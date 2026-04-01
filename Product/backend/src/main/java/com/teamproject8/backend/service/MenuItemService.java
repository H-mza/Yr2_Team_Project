package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.MenuItemDto;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service for querying and performing operations on MenuItem entities.
 */
@Service
public class MenuItemService {

  private final MenuItemRepository menuItemRepository;
  private final DietaryRestrictionRepository dietaryRestrictionRepository;
  private final MenuCategoryRepository menuCategoryRepository;
  private final AllergenRepository allergenRepository;
  private final FileService fileService;

  /**
   * Construct with dependencies.
   *
   * @param menuItemRepository           MenuItemRepository dependency.
   * @param dietaryRestrictionRepository DietaryRestrictionRepository dependency.
   * @param menuCategoryRepository       MenuCategoryRepository dependency.
   * @param allergenRepository           AllergenRepository dependency.
   * @param fileService                  FileService dependency.
   */
  public MenuItemService(
      MenuItemRepository menuItemRepository,
      DietaryRestrictionRepository dietaryRestrictionRepository,
      MenuCategoryRepository menuCategoryRepository,
      AllergenRepository allergenRepository,
      FileService fileService
  ) {
    this.menuItemRepository = menuItemRepository;
    this.dietaryRestrictionRepository = dietaryRestrictionRepository;
    this.menuCategoryRepository = menuCategoryRepository;
    this.allergenRepository = allergenRepository;
    this.fileService = fileService;
  }

  /**
   * Add new MenuItem.
   *
   * @param menuItem MenuItem to add.
   * @return Saved MenuItem.
   */
  public MenuItem add(MenuItem menuItem) {
    if (menuItem.getAllergens() == null) {
      menuItem.setAllergens(new ArrayList<>());
    }
    if (menuItem.getDietaryRestrictions() == null) {
      menuItem.setDietaryRestrictions(new ArrayList<>());
    }
    return menuItemRepository.save(menuItem);
  }

  /**
   * Get all MenuItems.
   *
   * @return List of MenuItems.
   */
  public List<MenuItem> getAll() {
    return menuItemRepository.findAll();
  }

  /**
   * Get a MenuItem by ID.
   *
   * @param id The MenuItem's ID.
   * @return The MenuItem.
   */
  public MenuItem get(Long id) {
    return menuItemRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
  }

  /**
   * Get the recommended price for a MenuItem.
   *
   * @param id The MenuItem's ID.
   * @return Recommended price (in pennies).
   */
  public Long getRecommendedPrice(Long id) {
    MenuItem menuItem = menuItemRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    return menuItem.getRecommendedPrice();
  }

  /**
   * Update a MenuItem's attributes.
   *
   * @param id              The MenuItem's ID.
   * @param updatedMenuItem The MenuItemDto containing the updated attributes.
   * @return The updated MenuItem.
   */
  public MenuItem update(Long id, MenuItemDto updatedMenuItem) {
    MenuItem menuItem = menuItemRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    if (updatedMenuItem.name() != null) {
      menuItem.setName(updatedMenuItem.name());
    }
    if (updatedMenuItem.description() != null) {
      menuItem.setDescription(updatedMenuItem.description());
    }
    if (updatedMenuItem.price() != null) {
      menuItem.setPrice(updatedMenuItem.price());
    }
    if (updatedMenuItem.calories() != null) {
      menuItem.setCalories(updatedMenuItem.calories());
    }
    if (updatedMenuItem.stock() != null) {
      menuItem.setStock(updatedMenuItem.stock());
    }
    if (updatedMenuItem.costToCreate() != null) {
      menuItem.setCostToCreate(updatedMenuItem.costToCreate());
    }
    if (updatedMenuItem.imageUrl() != null) {
      menuItem.setImageUrl(updatedMenuItem.imageUrl());
    }
    return menuItemRepository.save(menuItem);
  }

  /**
   * Update a MenuItem's stock.
   *
   * @param id    The MenuItem's ID.
   * @param stock The new stock.
   * @return The updated MenuItem.
   */
  public MenuItem updateStock(Long id, Long stock) {
    MenuItem menuItem = menuItemRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    menuItem.setStock(stock);
    return menuItemRepository.save(menuItem);
  }

  /**
   * Delete a MenuItem.
   *
   * @param id The MenuItem's ID.
   */
  public void delete(Long id) {
    menuItemRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    menuItemRepository.deleteById(id);
  }

  /**
   * Assign a MenuCategory to a MenuItem.
   *
   * @param menuItemId     The MenuItem's ID.
   * @param menuCategoryId The MenuCategory's ID.
   * @return The updated MenuItem.
   */
  public MenuItem addMenuCategory(Long menuItemId, Long menuCategoryId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    MenuCategory menuCategory = menuCategoryRepository
        .findById(menuCategoryId)
        .orElseThrow(() -> new ResourceNotFoundException("MenuCategory doesn't exist."));
    menuItem.setMenuCategory(menuCategory);
    return menuItemRepository.save(menuItem);
  }

  /**
   * Remove the MenuCategory from a MenuItem.
   *
   * @param menuItemId The MenuItem's ID.
   * @return The updated MenuItem.
   */
  public MenuItem removeMenuCategory(Long menuItemId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    menuItem.setMenuCategory(null);
    return menuItemRepository.save(menuItem);
  }

  /**
   * Add an Allergen to a MenuItem.
   *
   * @param menuItemId The MenuItem's ID.
   * @param allergenId The Allergen's ID.
   * @return The updated MenuItem.
   */
  public MenuItem addAllergen(Long menuItemId, Long allergenId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    Allergen allergen = allergenRepository
        .findById(allergenId)
        .orElseThrow(() -> new ResourceNotFoundException("Allergen doesn't exist."));
    if (menuItem.getAllergens() == null) {
      menuItem.setAllergens(new ArrayList<>());
    }
    if (!menuItem.getAllergens().contains(allergen)) {
      menuItem.getAllergens().add(allergen);
    }
    return menuItemRepository.save(menuItem);
  }

  /**
   * Remove an Allergen from a MenuItem.
   *
   * @param menuItemId The MenuItem's ID.
   * @param allergenId The Allergen's ID.
   * @return The updated MenuItem.
   */
  public MenuItem removeAllergen(Long menuItemId, Long allergenId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    Allergen allergen = allergenRepository
        .findById(allergenId)
        .orElseThrow(() -> new ResourceNotFoundException("Allergen doesn't exist."));
    if (menuItem.getAllergens() == null) {
      menuItem.setAllergens(new ArrayList<>());
    }
    menuItem.getAllergens().remove(allergen);
    return menuItemRepository.save(menuItem);
  }

  /**
   * Add a DietaryRestriction to a MenuItem.
   *
   * @param menuItemId           The MenuItem's ID.
   * @param dietaryRestrictionId The Allergen's ID.
   * @return The updated MenuItem.
   */
  public MenuItem addDietaryRestriction(Long menuItemId, Long dietaryRestrictionId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository
        .findById(dietaryRestrictionId)
        .orElseThrow(() -> new ResourceNotFoundException("DietaryRestriction doesn't exist."));
    if (menuItem.getDietaryRestrictions() == null) {
      menuItem.setDietaryRestrictions(new ArrayList<>());
    }
    if (!menuItem.getDietaryRestrictions().contains(dietaryRestriction)) {
      menuItem.getDietaryRestrictions().add(dietaryRestriction);
    }
    return menuItemRepository.save(menuItem);
  }

  /**
   * Remove a DietaryRestriction from a MenuItem.
   *
   * @param menuItemId           The MenuItem's ID.
   * @param dietaryRestrictionId The Allergen's ID.
   * @return The updated MenuItem.
   */
  public MenuItem removeDietaryRestriction(Long menuItemId, Long dietaryRestrictionId) {
    MenuItem menuItem = menuItemRepository
        .findById(menuItemId)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository
        .findById(dietaryRestrictionId)
        .orElseThrow(() -> new ResourceNotFoundException("DietaryRestriction doesn't exist."));
    if (menuItem.getDietaryRestrictions() == null) {
      menuItem.setDietaryRestrictions(new ArrayList<>());
    }
    menuItem.getDietaryRestrictions().remove(dietaryRestriction);
    return menuItemRepository.save(menuItem);
  }

  /**
   * Upload and set an image for a MenuItem.
   *
   * @param id   The MenuItem's ID.
   * @param file The image file.
   * @return The updated MenuItem.
   */
  public MenuItem uploadImage(Long id, MultipartFile file) {
    MenuItem menuItem = menuItemRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuItem doesn't exist."));
    try {
      if (menuItem.getImageUrl() != null) {
        fileService.deleteFile(menuItem.getImageUrl());
      }
      menuItem.setImageUrl(
          fileService.uploadImage(file, "menu-item"));
    } catch (IOException e) {
      throw new RuntimeException("Failed to upload image");
    }
    return menuItemRepository.save(menuItem);
  }
}
