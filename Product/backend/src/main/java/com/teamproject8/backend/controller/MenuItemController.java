package com.teamproject8.backend.controller;

import com.teamproject8.backend.repository.MenuItemRepository;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for MenuItem.
 */
@RestController
public class MenuItemController {

  private MenuItemRepository menuItemRepository;

  /**
   * Construct controller with injected dependency.
   *
   * @param menuItemRepository MenuItemRepository dependency.
   */
  public MenuItemController(MenuItemRepository menuItemRepository) {
    this.menuItemRepository = menuItemRepository;
  }
}
