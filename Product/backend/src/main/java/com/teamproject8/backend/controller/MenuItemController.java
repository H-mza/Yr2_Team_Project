package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

  /**
   * API endpoint to add item to menu.
   *
   * @param params MenuItem fields.
   * @return Response status.
   */
  @PostMapping(value = "/menu/addMenuItem")
  public ResponseEntity<MenuItem> addMenuItem(@RequestBody Map<String, String> params) {

    MenuItem menuItem = new MenuItem();
    menuItem.setName(params.get("name"));
    menuItem.setDescription(params.get("description"));
    menuItem.setPrice(Double.valueOf(params.get("price")));
    menuItem.setCalories(Long.valueOf(params.get("calories")));
    menuItem.setStock(Long.valueOf(params.get("stock")));

    menuItem = menuItemRepository.save(menuItem);

    return ResponseEntity.ok(menuItem);
  }

  /**
   * API endpoint to get items in menu.
   *
   * @param params Filter options.
   * @return Response status.
   */
  @GetMapping(value = "/menu/getMenuItems")
  public ResponseEntity<List<MenuItem>> getMenuItems(@RequestBody Map<String, String> params) {

    List<MenuItem> menuItems = (List<MenuItem>) menuItemRepository.findAll();

    return ResponseEntity.ok(menuItems);
  }

  /**
   * API endpoint to update item in menu.
   *
   * @param params MenuItem fields.
   * @return Response status.
   */
  @PutMapping(value = "/menu/updateMenuItem")
  public ResponseEntity<MenuItem> updateMenuItem(@RequestBody Map<String, String> params) {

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

  /**
   * API endpoint to update item stock.
   *
   * @param params MenuItem id and stock.
   * @return Response status.
   */
  @PatchMapping(value = "/menu/updateMenuItemStock")
  public ResponseEntity<MenuItem> updateMenuItemStock(@RequestBody Map<String, String> params) {

    Long id = Long.valueOf(params.get("id"));
    Long stock = Long.valueOf(params.get("stock"));

    MenuItem menuItem = menuItemRepository.findById(id).orElseThrow();

    menuItem.setStock(stock);

    menuItem = menuItemRepository.save(menuItem);

    return ResponseEntity.ok(menuItem);
  }

  /**
   * API endpoint to delete item from menu.
   *
   * @param params MenuItem id and stock.
   * @return Response status.
   */
  @DeleteMapping(value = "/menu/deleteMenuItem")
  public ResponseEntity<MenuItem> deleteMenuItem(@RequestBody Map<String, String> params) {

    Long id = Long.valueOf(params.get("id"));
    menuItemRepository.deleteById(id);

    return ResponseEntity.ok(null);
  }
}
