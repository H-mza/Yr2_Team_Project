package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/menu-category")
public class MenuCategoryController {

  @Autowired
  private MenuCategoryRepository menuCategoryRepository;
  
  @PostMapping
  public MenuCategory addMenuCategory(@RequestBody MenuCategory category) {
    return menuCategoryRepository.save(category);
  }
  
  @GetMapping
  public Iterable<MenuCategory> getMenuCategories() {
    return menuCategoryRepository.findAll();
  }
  
  @PutMapping("/{id}")
  public MenuCategory updateMenuCategory(
      @PathVariable Long id,
      @RequestBody MenuCategory category) {

    MenuCategory existing =
        menuCategoryRepository.findById(id).orElseThrow();

    existing.setName(category.getName());

    return menuCategoryRepository.save(existing);
  }

  @DeleteMapping("/{id}")
  public void deleteMenuCategory(@PathVariable Long id) {
    menuCategoryRepository.deleteById(id);
  }
}
