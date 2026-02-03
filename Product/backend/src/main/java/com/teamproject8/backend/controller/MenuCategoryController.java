package com.teamproject8.backend.controller;

import com.teamproject8.backend.repository.MenuCategoryRepository;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for MenuCategory.
 */
@RestController
public class MenuCategoryController {

  private MenuCategoryRepository menuCategoryRepository;

  /**
   * Construct controller with injected dependency.
   *
   * @param menuCategoryRepository MenuCategoryRepository dependency.
   */
  public MenuCategoryController(MenuCategoryRepository menuCategoryRepository) {
    this.menuCategoryRepository = menuCategoryRepository;
  }
}
