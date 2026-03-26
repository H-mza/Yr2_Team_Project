package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.AllergenDto;
import com.teamproject8.backend.dto.MenuCategoryDto;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service for querying and performing operations on MenuCategory entities.
 */
@Service
public class MenuCategoryService {

  private final MenuCategoryRepository menuCategoryRepository;

  /**
   * Construct with dependencies.
   *
   * @param menuCategoryRepository MenuCategoryRepository dependency.
   */
  public MenuCategoryService(
      MenuCategoryRepository menuCategoryRepository
  ) {
    this.menuCategoryRepository = menuCategoryRepository;
  }

  /**
   * Add new MenuCategory.
   *
   * @param menuCategory MenuCategory to add.
   * @return Saved MenuCategory.
   */
  public MenuCategory add(MenuCategory menuCategory) {
    if (menuCategory.getMenuItems() == null) {
      menuCategory.setMenuItems(new ArrayList<>());
    }
    return menuCategoryRepository.save(menuCategory);
  }

  /**
   * Get all MenuCategories.
   *
   * @return List of MenuCategories.
   */
  public List<MenuCategory> getAll() {
    return menuCategoryRepository
        .findAll();
  }

  /**
   * Get a MenuCategory by ID.
   *
   * @param id The MenuCategory's ID.
   * @return The MenuCategory.
   */
  public MenuCategory get(Long id) {
    return menuCategoryRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuCategory doesn't exist."));
  }

  /**
   * Update a MenuCategory's attributes.
   *
   * @param id The MenuCategory's ID.
   * @param updatedMenuCategory The MenuCategoryDto containing the updated attributes.
   * @return The updated MenuCategory.
   */
  public MenuCategory update(Long id, MenuCategoryDto updatedMenuCategory) {
    MenuCategory menuCategory = menuCategoryRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuCategory doesn't exist."));
    menuCategory.setName(updatedMenuCategory.name());
    menuCategory.setDisplayOrder(updatedMenuCategory.displayOrder());
    return menuCategoryRepository.save(menuCategory);
  }

  /**
   * Delete a MenuCategory.
   *
   * @param id The MenuCategory's ID.
   */
  public void delete(Long id) {
    menuCategoryRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("MenuCategory doesn't exist."));
    menuCategoryRepository.deleteById(id);
  }
}
