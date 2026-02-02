package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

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

  @PostMapping(value = "/menu/addMenuItem")
  public ResponseEntity<MenuItem> addMenuItem(@RequestBody Map<String, String> params) {

    MenuItem menuItem = new MenuItem();
    menuItem.setId(Long.valueOf(params.get("id")));
    menuItem.setName(params.get("name"));
    menuItem.setDescription(params.get("description"));
    menuItem.setPrice(Double.valueOf(params.get("price")));
    menuItem.setCalories(Long.valueOf(params.get("calories")));
    menuItem.setStock(Long.valueOf(params.get("stock")));

    menuItem = menuItemRepository.save(menuItem);

    return ResponseEntity.ok(menuItem);
  }
}
